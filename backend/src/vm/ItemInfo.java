package vm;

// one snack item in a machine slot
public class ItemInfo {
    // private fields for one slot
    private String id, name, icon;
    private int price, qty;

    // constructor sets starting values
    public ItemInfo(String id, String name, int price, int qty, String icon) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.icon = icon;
    }

    // getters to read item details
    public String getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getQty() { return qty; }
    public String getIcon() { return icon; }

    // update item details (keeps old icon if blank)
    public void set(String name, int price, int qty, String icon) {
        this.name = name;
        this.price = price;
        this.qty = qty;
        if (icon != null && !icon.isBlank()) this.icon = icon;
    }

    // increase stock when restocking
    public void addQty(int n) {
        if (n > 0) qty = qty + n;
    }

    // reduce stock after purchase
    public void take(int n) {
        if (n > 0 && qty >= n) qty = qty - n;
    }
}
