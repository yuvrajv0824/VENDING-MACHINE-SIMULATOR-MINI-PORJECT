package vm;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// day 2: core stock, coin insert, and basic buy
public class VendMach {
    private final Map<String, Item> inv = new LinkedHashMap<>();
    private int bal = 0;

    public VendMach() {
        add(new Item("A1", "Masala Chips", 20, 5));
        add(new Item("A2", "Choco Bar", 15, 6));
        add(new Item("B1", "Cold Coffee", 30, 4));
        add(new Item("B2", "Lemon Soda", 10, 8));
        add(new Item("C1", "Peanut Pack", 12, 5));
        add(new Item("C2", "Water Bottle", 20, 7));
    }

    public void add(Item it) {
        inv.put(it.id().toUpperCase(), it);
    }

    public Map<String, Item> items() {
        return Collections.unmodifiableMap(inv);
    }

    public int bal() { return bal; }

    public int insert(int no) throws BadCoinEx {
        Coin c = Coin.from(no);
        bal += c.val();
        return bal;
    }

    public int buy(String code) throws BadCodeEx, NoStockEx, LowBalEx {
        String key = code == null ? "" : code.trim().toUpperCase();
        Item it = inv.get(key);
        if (it == null) throw new BadCodeEx("unknown code: " + code);
        if (it.qty() <= 0) throw new NoStockEx("out of stock: " + it.name());
        if (bal < it.price()) throw new LowBalEx("need Rs." + (it.price() - bal) + " more");
        it.takeOne();
        int chg = bal - it.price();
        bal = 0;
        return chg;
    }
}
