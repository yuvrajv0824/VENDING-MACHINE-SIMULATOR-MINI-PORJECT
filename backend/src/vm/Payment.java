package vm;

// payment method: CASH, UPI, or CARD
public class Payment {
    private String mode, label;

    // convert input string into CASH, UPI, or CARD
    public Payment(String payMode) {
        String m = (payMode == null) ? "CASH" : payMode.trim().toUpperCase();
        if (m.equals("UPI")) {
            mode = "UPI"; label = "UPI";
        } else if (m.equals("CARD")) {
            mode = "CARD"; label = "Card";
        } else {
            mode = "CASH"; label = "Cash";
        }
    }

    public String getLabel() { return label; }
    public boolean isCash() { return mode.equals("CASH"); }

    // digital modes do not need coin balance
    public boolean canPay(int total, int bal) {
        if (!isCash()) return true;
        return bal >= total;
    }
}
