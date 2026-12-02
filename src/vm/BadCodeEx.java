package vm;

// thrown for unknown slot code
public class BadCodeEx extends Exception {
    public BadCodeEx(String msg) {
        super(msg);
    }
}
