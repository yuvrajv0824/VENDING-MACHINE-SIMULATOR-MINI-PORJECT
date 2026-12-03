package vm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// core vending machine logic
public class VendMach {
    private final Map<String, Item> inv = new LinkedHashMap<>();
    private final Map<Coin, Integer> cash = new EnumMap<>(Coin.class);
    private final List<Coin> in = new ArrayList<>();
    private final List<String> logs = new ArrayList<>();
    private int bal = 0;
    private int sales = 0;
    private int soldCnt = 0;

    public VendMach() {
        seedItems();
        seedCash();
    }

    // default products
    private void seedItems() {
        add(new Item("A1", "Masala Chips", 20, 5));
        add(new Item("A2", "Choco Bar", 15, 6));
        add(new Item("B1", "Cold Coffee", 30, 4));
        add(new Item("B2", "Lemon Soda", 10, 8));
        add(new Item("C1", "Peanut Pack", 12, 5));
        add(new Item("C2", "Water Bottle", 20, 7));
    }

    // initial coins for change
    private void seedCash() {
        for (Coin c : Coin.values()) {
            cash.put(c, 10);
        }
    }

    public synchronized void add(Item it) {
        inv.put(it.id().toUpperCase(), it);
    }

    public synchronized Map<String, Item> items() {
        return Collections.unmodifiableMap(inv);
    }

    public synchronized int bal() { return bal; }
    public synchronized int sales() { return sales; }
    public synchronized int soldCnt() { return soldCnt; }

    public synchronized Map<Coin, Integer> cashBox() {
        return Collections.unmodifiableMap(new EnumMap<>(cash));
    }

    public synchronized List<String> logs() {
        return new ArrayList<>(logs);
    }

    // add log capped to latest 8 entries
    private void log(String msg) {
        logs.add(0, msg);
        if (logs.size() > 8) logs.remove(logs.size() - 1);
    }

    // insert single coin by value
    public synchronized int insert(int no) throws BadCoinEx {
        Coin c = Coin.from(no);
        in.add(c);
        bal += c.val();
        log("Inserted Rs." + c.val() + " (bal: Rs." + bal + ")");
        return bal;
    }

    // buy item by slot code
    public synchronized BuyRes buy(String code) throws BadCodeEx, NoStockEx, LowBalEx {
        String key = code == null ? "" : code.trim().toUpperCase();
        Item it = inv.get(key);
        if (it == null) throw new BadCodeEx("unknown code: " + code);
        if (it.qty() <= 0) throw new NoStockEx("out of stock: " + it.name());
        if (bal < it.price()) {
            throw new LowBalEx("need Rs." + (it.price() - bal) + " more for " + it.name());
        }

        it.takeOne();
        for (Coin c : in) {
            cash.put(c, cash.getOrDefault(c, 0) + 1);
        }
        in.clear();

        int chgAmt = bal - it.price();
        Map<Coin, Integer> chg = calcChg(chgAmt);
        bal = 0;
        sales += it.price();
        soldCnt++;
        log("Sold " + it.name() + " (Rs." + it.price() + "), change Rs." + chgAmt);
        return new BuyRes(it, chgAmt, chg);
    }

    // return inserted coins and reset balance
    public synchronized Map<Coin, Integer> refund() {
        Map<Coin, Integer> ret = new EnumMap<>(Coin.class);
        for (Coin c : in) {
            ret.put(c, ret.getOrDefault(c, 0) + 1);
        }
        int amt = bal;
        in.clear();
        bal = 0;
        if (amt > 0) log("Refunded Rs." + amt);
        return ret;
    }

    // restock existing slot
    public synchronized void restock(String code, int n) throws BadCodeEx {
        String key = code == null ? "" : code.trim().toUpperCase();
        Item it = inv.get(key);
        if (it == null) throw new BadCodeEx("unknown code: " + code);
        if (n <= 0) return;
        it.addQty(n);
        log("Restocked " + key + " +" + n);
    }

    // greedy change breakdown from largest coin to smallest
    private Map<Coin, Integer> calcChg(int amt) {
        Map<Coin, Integer> res = new EnumMap<>(Coin.class);
        int rem = amt;
        Coin[] desc = { Coin.RS20, Coin.RS10, Coin.RS5, Coin.RS2, Coin.RS1 };
        for (Coin c : desc) {
            int have = cash.getOrDefault(c, 0);
            int need = rem / c.val();
            int use = Math.min(have, need);
            if (use > 0) {
                res.put(c, use);
                cash.put(c, have - use);
                rem -= use * c.val();
            }
        }
        return res;
    }
}
