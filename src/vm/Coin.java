package vm;

// valid INR coin values
public enum Coin {
    RS1(1), RS2(2), RS5(5), RS10(10), RS20(20);

    private final int val;

    Coin(int val) {
        this.val = val;
    }

    public int val() {
        return val;
    }

    // match int to coin enum
    public static Coin from(int n) throws BadCoinEx {
        for (Coin c : values()) {
            if (c.val == n) return c;
        }
        throw new BadCoinEx("invalid coin: " + n);
    }
}
