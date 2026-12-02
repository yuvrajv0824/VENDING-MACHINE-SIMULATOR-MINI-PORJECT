package vm;

// product slot item
public class Item {
    private final String id;
    private final String name;
    private final int price;
    private int qty;

    public Item(String id, String name, int price, int qty) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.qty = qty;
    }

    public String id() { return id; }
    public String name() { return name; }
    public int price() { return price; }
    public int qty() { return qty; }

    public void addQty(int n) {
        if (n > 0) qty += n;
    }

    public void takeOne() throws NoStockEx {
        if (qty <= 0) throw new NoStockEx("out of stock: " + name);
        qty--;
    }
}
