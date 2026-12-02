package vm;

// thrown for unsupported coin
public class BadCoinEx extends Exception {
    public BadCoinEx(String msg) {
        super(msg);
    }
}
