package vm;

// payment method: CASH, UPI, or CARD
public class Payment {
    private String mode, label; // normalized mode code and display label

    // convert input string into CASH, UPI, or CARD
    public Payment(String payMode) {
        String m = (payMode == null) ? "CASH" : payMode.trim().toUpperCase(); // default to CASH if null, else normalize
        if (m.equals("UPI")) {
            mode = "UPI"; label = "UPI";   // set UPI mode
        } else if (m.equals("CARD")) {
            mode = "CARD"; label = "Card"; // set Card mode
        } else {
            mode = "CASH"; label = "Cash"; // fallback to Cash mode
        }
    }

    public String getLabel() { return label; }            // return display label (Cash/UPI/Card)
    public boolean isCash() { return mode.equals("CASH"); } // true only when paying with cash coins

    // digital modes do not need coin balance
    public boolean canPay(int total, int bal) {
        if (!isCash()) return true; // UPI/Card always succeed without coin balance
        return bal >= total;        // Cash requires inserted balance >= total
    }
}
