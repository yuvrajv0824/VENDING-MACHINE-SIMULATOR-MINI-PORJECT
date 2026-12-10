package vm;

// handles coins, cart checkout, change calculation, and delegates stock to Restock
public class VendMach {
    // custom exception for vending errors (bad slot, low cash, no stock)
    public static class VmEx extends Exception {
        public VmEx(String msg) { super(msg); } // store error message
    }

    // purchase receipt returned after buy()
    public static class Res {
        public int total, chgAmt; // total paid and change amount
        public int[] chg;         // coin counts returned as change
        public String msg;        // human-readable receipt message
        public Res(int total, int chgAmt, int[] chg, String msg) {
            this.total = total; this.chgAmt = chgAmt; this.chg = chg; this.msg = msg; // store receipt fields
        }
    }

    public static final int[] COINS = { 1, 2, 5, 10, 20 }; // supported coin values

    private Restock stock = new Restock();        // inventory manager
    private int[] cash = { 10, 10, 10, 10, 10 };  // drawer coin counts (10 of each)
    private int[] inserted = new int[5];          // coins inserted in current session
    private int bal = 0, sales = 0, sold = 0;     // current balance, total sales Rs., total units sold

    public ItemInfo[] getItems() { return stock.getItems(); }     // return active snack list
    public int getItemCount() { return stock.getCount(); }        // return number of active slots
    public int getTotalStock() { return stock.getTotalStock(); }  // return total units across all slots
    public int[] getCash() { return cash.clone(); }               // return copy of drawer coin counts
    public int getBal() { return bal; }                           // return current inserted balance
    public int getSales() { return sales; }                       // return total revenue in Rs.
    public int getSold() { return sold; }                         // return total units sold

    // accept a valid coin (1, 2, 5, 10, 20) and add to balance
    public int insertCoin(int coin) throws VmEx {
        for (int i = 0; i < COINS.length; i++) {
            if (COINS[i] == coin) { // match supported coin denomination
                inserted[i]++;      // record coin in current session tray
                bal += coin;        // add coin value to customer balance
                return bal;         // return updated balance
            }
        }
        throw new VmEx("Invalid coin: Rs." + coin); // reject unsupported coins
    }

    // parse "A1:2,B4:1" cart string into arrays and buy
    public Res buyCart(String rawCart, Payment pay) throws VmEx {
        if (rawCart == null || rawCart.isBlank()) throw new VmEx("Pick an item first"); // reject empty cart
        String[] parts = rawCart.split(","); // split comma-separated cart entries
        String[] codes = new String[parts.length]; // temp array for slot IDs
        int[] qtys = new int[parts.length];        // temp array for quantities
        int n = 0; // valid entry counter
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim(); // trim whitespace around entry
            if (p.isEmpty()) continue;  // skip blank entries
            String[] kv = p.split(":"); // split "SLOT:QTY"
            codes[n] = kv[0].trim();    // store slot ID
            qtys[n] = (kv.length == 2) ? Integer.parseInt(kv[1].trim()) : 1; // parse qty or default to 1
            n++;
        }
        String[] c2 = new String[n]; // exact-size slot ID array
        int[] q2 = new int[n];       // exact-size quantity array
        for (int i = 0; i < n; i++) { c2[i] = codes[i]; q2[i] = qtys[i]; } // copy valid entries
        return buy(c2, q2, pay); // delegate checkout to buy()
    }

    // validate cart, check payment, deduct stock, and return receipt
    public Res buy(String[] codes, int[] qtys, Payment pay) throws VmEx {
        if (codes == null || codes.length == 0) throw new VmEx("Pick an item first"); // reject empty order
        if (pay == null) pay = new Payment("CASH"); // default payment mode to CASH

        // 1. Validate cart and compute total price across all items
        int[] idx = new int[codes.length]; // resolved slot indices
        int total = 0, qtySum = 0;         // total cost and total units
        for (int i = 0; i < codes.length; i++) {
            idx[i] = stock.findSlot(codes[i]); // look up slot index
            if (idx[i] < 0 || qtys[i] <= 0) throw new VmEx("Invalid slot: " + codes[i]); // validate slot and qty

            // Sum duplicate slot quantities so stock check accounts for all of them
            int need = qtys[i];
            for (int j = 0; j < i; j++) {
                if (idx[j] == idx[i]) need += qtys[j]; // add earlier qty for same slot
            }
            ItemInfo it = stock.getAt(idx[i]); // fetch item details
            if (it.getQty() < need) throw new VmEx("Only " + it.getQty() + " left: " + it.getName()); // check stock
            total += it.getPrice() * qtys[i]; // add line price to total
            qtySum += qtys[i];                // add line qty to unit count
        }

        // 2. Verify payment balance (cash must cover total; digital modes always pass)
        if (!pay.canPay(total, bal)) throw new VmEx("Low cash: need Rs." + (total - bal) + " more");

        // 3. Calculate exact coin change when paying with cash
        int chgAmt = 0;             // change due in Rs.
        int[] chg = new int[5];     // coin counts for change
        if (pay.isCash()) {
            chgAmt = bal - total;   // compute excess cash
            chg = calcChg(chgAmt);  // compute greedy coin breakdown
            if (chg == null) throw new VmEx("Cannot make Rs." + chgAmt + " exact change"); // fail if drawer lacks coins
        }

        // 4. Deduct item stock and update cash drawer / sales totals
        for (int i = 0; i < idx.length; i++) stock.getAt(idx[i]).take(qtys[i]); // reduce each slot's stock
        if (pay.isCash()) {
            for (int i = 0; i < 5; i++) {
                cash[i] = cash[i] + inserted[i] - chg[i]; // add inserted coins and subtract change
                inserted[i] = 0;                          // clear session coin tray
            }
            bal = 0; // reset customer balance
        }
        sales += total; // add order total to revenue
        sold += qtySum; // add units to sold counter

        // 5. Build and return receipt message
        String msg = "Paid Rs." + total + " via " + pay.getLabel(); // base confirmation text
        if (chgAmt > 0) msg += " | Change Rs." + chgAmt;            // append change if any
        return new Res(total, chgAmt, chg, msg);
    }

    // return all inserted coins and reset balance
    public int[] refund() {
        int[] ret = inserted.clone(); // copy inserted coin counts to return
        for (int i = 0; i < 5; i++) inserted[i] = 0; // clear session coin tray
        bal = 0; // reset customer balance to 0
        return ret;
    }

    // stock management methods forwarded to Restock
    public void restock(String code, int n) throws VmEx { stock.restock(code, n); }                                 // add stock to slot
    public void editItem(String code, String name, int price, int qty, String icon) throws VmEx { stock.editItem(code, name, price, qty, icon); } // update slot details
    public String moveItem(String code, int dir) throws VmEx { return stock.moveItem(code, dir); }                 // swap slot left/right
    public void addItem(String code, String name, int price, int qty, String icon) throws VmEx { stock.addItem(code, name, price, qty, icon); }   // add/overwrite slot
    public void sortByName() { stock.sortByName(); }                                                                // sort items A-Z

    // greedy coin change (20, 10, 5, 2, 1)
    private int[] calcChg(int amt) {
        int[] out = new int[5]; // output coin counts per denomination
        if (amt == 0) return out; // no change needed
        // Combine drawer cash and inserted coins into available pool
        int[] pool = new int[5];
        for (int i = 0; i < 5; i++) pool[i] = cash[i] + inserted[i];
        // Pick largest coin denominations first down to Rs.1
        int rem = amt;
        for (int i = 4; i >= 0; i--) {
            int need = rem / COINS[i]; // max coins of this value that fit in rem
            int use = (pool[i] < need) ? pool[i] : need; // cap by available coins
            out[i] = use; // record coins used
            rem -= use * COINS[i]; // subtract value from remaining change
        }
        return (rem == 0) ? out : null; // null if exact change cannot be formed
    }
}
