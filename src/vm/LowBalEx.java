package vm;

// thrown when balance < item price
public class LowBalEx extends Exception {
    public LowBalEx(String msg) {
        super(msg);
    }
}
