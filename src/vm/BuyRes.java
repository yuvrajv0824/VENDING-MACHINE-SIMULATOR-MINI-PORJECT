package vm;

import java.util.Map;

// result returned after a successful buy
public class BuyRes {
    private final Item item;
    private final int chgAmt;
    private final Map<Coin, Integer> chg;

    public BuyRes(Item item, int chgAmt, Map<Coin, Integer> chg) {
        this.item = item;
        this.chgAmt = chgAmt;
        this.chg = chg;
    }

    public Item item() { return item; }
    public int chgAmt() { return chgAmt; }
    public Map<Coin, Integer> chg() { return chg; }
}
