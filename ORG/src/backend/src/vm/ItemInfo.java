package vm;

// one snack item in a machine slot
public class ItemInfo {
    private String id, name, icon; // slot code (e.g. A1), display name, and emoji icon
    private int price, qty;        // unit price in Rs. and current stock count

    // constructor sets starting values
    public ItemInfo(String id, String name, int price, int qty, String icon) {
        this.id = id;       // assign slot ID
        this.name = name;   // assign snack name
        this.price = price; // assign unit price
        this.qty = qty;     // assign initial stock quantity
        this.icon = icon;   // assign emoji icon
    }

    // getters to read item details
    public String getId() { return id; }       // return slot ID
    public String getName() { return name; }   // return snack name
    public int getPrice() { return price; }    // return unit price
    public int getQty() { return qty; }        // return remaining quantity
    public String getIcon() { return icon; }   // return emoji icon

    // update item details (keeps old icon if blank)
    public void set(String name, int price, int qty, String icon) {
        this.name = name;                                          // update snack name
        this.price = price;                                        // update unit price
        this.qty = qty;                                            // update stock quantity
        if (icon != null && !icon.isBlank()) this.icon = icon;     // replace icon only if non-blank
    }

    // increase stock when restocking
    public void addQty(int n) {
        if (n > 0) qty = qty + n; // add positive restock amount to qty
    }

    // reduce stock after purchase
    public void take(int n) {
        if (n > 0 && qty >= n) qty = qty - n; // subtract purchased qty if enough stock exists
    }
}
