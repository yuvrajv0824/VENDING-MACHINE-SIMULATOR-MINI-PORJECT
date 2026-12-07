package vm;

// handles coins, cart checkout, change calculation, and delegates stock to Restock
public class VendMach {
    // custom exception for vending errors (bad slot, low cash, no stock)
    public static class VmEx extends Exception {
        public VmEx(String msg) { super(msg); }
    }

    // purchase receipt returned after buy()
    public static class Res {
        public int total, chgAmt;
        public int[] chg;
        public String msg;
        public Res(int total, int chgAmt, int[] chg, String msg) {
            this.total = total; this.chgAmt = chgAmt; this.chg = chg; this.msg = msg;
        }
    }

    public static final int[] COINS = { 1, 2, 5, 10, 20 };

    private Restock stock = new Restock();
    private int[] cash = { 10, 10, 10, 10, 10 };
    private int[] inserted = new int[5];
    private int bal = 0, sales = 0, sold = 0;

    public ItemInfo[] getItems() { return stock.getItems(); }
    public int getItemCount() { return stock.getCount(); }
    public int getTotalStock() { return stock.getTotalStock(); }
    public int[] getCash() { return cash.clone(); }
    public int getBal() { return bal; }
    public int getSales() { return sales; }
    public int getSold() { return sold; }

    // accept a valid coin (1, 2, 5, 10, 20) and add to balance
    public int insertCoin(int coin) throws VmEx {
        for (int i = 0; i < COINS.length; i++) {
            if (COINS[i] == coin) {
                inserted[i]++;
                bal += coin;
                return bal;
            }
        }
        throw new VmEx("Invalid coin: Rs." + coin);
    }

    // parse "A1:2,B4:1" cart string into arrays and buy
    public Res buyCart(String rawCart, Payment pay) throws VmEx {
        if (rawCart == null || rawCart.isBlank()) throw new VmEx("Pick an item first");
        String[] parts = rawCart.split(",");
        String[] codes = new String[parts.length];
        int[] qtys = new int[parts.length];
        int n = 0;
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.isEmpty()) continue;
            String[] kv = p.split(":");
            codes[n] = kv[0].trim();
            qtys[n] = (kv.length == 2) ? Integer.parseInt(kv[1].trim()) : 1;
            n++;
        }
        String[] c2 = new String[n];
        int[] q2 = new int[n];
        for (int i = 0; i < n; i++) { c2[i] = codes[i]; q2[i] = qtys[i]; }
        return buy(c2, q2, pay);
    }

    // validate cart, check payment, deduct stock, and return receipt
    public Res buy(String[] codes, int[] qtys, Payment pay) throws VmEx {
        if (codes == null || codes.length == 0) throw new VmEx("Pick an item first");
        if (pay == null) pay = new Payment("CASH");

        int[] idx = new int[codes.length];
        int total = 0, qtySum = 0;
        for (int i = 0; i < codes.length; i++) {
            idx[i] = stock.findSlot(codes[i]);
            if (idx[i] < 0 || qtys[i] <= 0) throw new VmEx("Invalid slot: " + codes[i]);

            int need = qtys[i];
            for (int j = 0; j < i; j++) {
                if (idx[j] == idx[i]) need += qtys[j];
            }
            ItemInfo it = stock.getAt(idx[i]);
            if (it.getQty() < need) throw new VmEx("Only " + it.getQty() + " left: " + it.getName());
            total += it.getPrice() * qtys[i];
            qtySum += qtys[i];
        }

        if (!pay.canPay(total, bal)) throw new VmEx("Low cash: need Rs." + (total - bal) + " more");

        int chgAmt = 0;
        int[] chg = new int[5];
        if (pay.isCash()) {
            chgAmt = bal - total;
            chg = calcChg(chgAmt);
            if (chg == null) throw new VmEx("Cannot make Rs." + chgAmt + " exact change");
        }

        for (int i = 0; i < idx.length; i++) stock.getAt(idx[i]).take(qtys[i]);
        if (pay.isCash()) {
            for (int i = 0; i < 5; i++) {
                cash[i] = cash[i] + inserted[i] - chg[i];
                inserted[i] = 0;
            }
            bal = 0;
        }
        sales += total;
        sold += qtySum;

        String msg = "Paid Rs." + total + " via " + pay.getLabel();
        if (chgAmt > 0) msg += " | Change Rs." + chgAmt;
        return new Res(total, chgAmt, chg, msg);
    }

    // return all inserted coins and reset balance
    public int[] refund() {
        int[] ret = inserted.clone();
        for (int i = 0; i < 5; i++) inserted[i] = 0;
        bal = 0;
        return ret;
    }

    // stock management methods forwarded to Restock
    public void restock(String code, int n) throws VmEx { stock.restock(code, n); }
    public void editItem(String code, String name, int price, int qty, String icon) throws VmEx { stock.editItem(code, name, price, qty, icon); }
    public String moveItem(String code, int dir) throws VmEx { return stock.moveItem(code, dir); }
    public void addItem(String code, String name, int price, int qty, String icon) throws VmEx { stock.addItem(code, name, price, qty, icon); }
    public void sortByName() { stock.sortByName(); }

    // greedy coin change (20, 10, 5, 2, 1)
    private int[] calcChg(int amt) {
        int[] out = new int[5];
        if (amt == 0) return out;
        int[] pool = new int[5];
        for (int i = 0; i < 5; i++) pool[i] = cash[i] + inserted[i];
        int rem = amt;
        for (int i = 4; i >= 0; i--) {
            int need = rem / COINS[i];
            int use = (pool[i] < need) ? pool[i] : need;
            out[i] = use;
            rem -= use * COINS[i];
        }
        return (rem == 0) ? out : null;
    }
}
