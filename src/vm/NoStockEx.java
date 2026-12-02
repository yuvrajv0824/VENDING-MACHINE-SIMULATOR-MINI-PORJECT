package vm;

// thrown when item qty is zero
public class NoStockEx extends Exception {
    public NoStockEx(String msg) {
        super(msg);
    }
}
