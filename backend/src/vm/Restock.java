package vm;

import vm.VendMach.VmEx;

// manages snack inventory: default items, search, restock, edit, move, add, and A-Z sort
public class Restock {
    // fixed array holds up to 50 snack slots
    private ItemInfo[] items = new ItemInfo[50];
    private int count = 0;

    // load default 20 snacks and sort A-Z
    public Restock() {
        String[][] rows = {
            {"A1","Cola","20","5","🥤"},         {"A2","Mango Juice","25","5","🧃"},
            {"A3","Boba Tea","35","4","🧋"},     {"A4","Chips","20","6","🥔"},
            {"A5","Cheese Puff","20","5","🧀"},  {"B1","Peanuts","12","5","🥜"},
            {"B2","Donut","30","4","🍩"},        {"B3","Cupcake","35","4","🧁"},
            {"B4","Choco Bar","15","6","🍫"},    {"B5","Cold Coffee","30","4","☕"},
            {"C1","Lemon Soda","10","8","🍋"},   {"C2","Water Bottle","20","7","💧"},
            {"C3","Burger","40","3","🍔"},       {"C4","Fries","30","4","🍟"},
            {"C5","Candy","5","9","🍬"},         {"D1","Cookie","15","6","🍪"},
            {"D2","Popcorn","25","5","🍿"},      {"D3","Pretzel","20","5","🥨"},
            {"D4","Sandwich","45","3","🥪"},     {"D5","Ice Cream","35","4","🍨"}
        };
        for (int i = 0; i < rows.length; i++) {
            String[] r = rows[i];
            items[count++] = new ItemInfo(r[0], r[1], Integer.parseInt(r[2]), Integer.parseInt(r[3]), r[4]);
        }
        sortByName();
    }

    public ItemInfo[] getItems() {
        ItemInfo[] copy = new ItemInfo[count];
        for (int i = 0; i < count; i++) copy[i] = items[i];
        return copy;
    }

    public ItemInfo getAt(int index) { return items[index]; }
    public int getCount() { return count; }

    public int getTotalStock() {
        int sum = 0;
        for (int i = 0; i < count; i++) sum += items[i].getQty();
        return sum;
    }

    // linear search for slot id (case-insensitive)
    public int findSlot(String code) {
        if (code == null) return -1;
        String key = code.trim().toUpperCase();
        for (int i = 0; i < count; i++) {
            if (items[i].getId().equals(key)) return i;
        }
        return -1;
    }

    // add stock to an existing slot
    public void restock(String code, int n) throws VmEx {
        int i = findSlot(code);
        if (i < 0) throw new VmEx("Unknown slot: " + code);
        if (n > 0) items[i].addQty(n);
    }

    // edit name, price, qty, and icon of a slot
    public void editItem(String code, String name, int price, int qty, String icon) throws VmEx {
        int i = findSlot(code);
        if (i < 0) throw new VmEx("Unknown slot: " + code);
        if (name == null || name.isBlank() || price <= 0 || qty < 0) throw new VmEx("Invalid edit values");
        items[i].set(name.trim(), price, qty, (icon == null) ? "" : icon.trim());
    }

    // swap a slot left (-1) or right (+1)
    public String moveItem(String code, int dir) throws VmEx {
        int i = findSlot(code), j = i + dir;
        if (i < 0) throw new VmEx("Unknown slot: " + code);
        if (j < 0 || j >= count) throw new VmEx("Cannot move further");
        ItemInfo a = items[i], b = items[j];
        String n = a.getName(), ic = a.getIcon();
        int p = a.getPrice(), q = a.getQty();
        a.set(b.getName(), b.getPrice(), b.getQty(), b.getIcon());
        b.set(n, p, q, ic);
        return "Swapped " + a.getId() + " with " + b.getId();
    }

    // add a new slot or overwrite an existing one
    public void addItem(String code, String name, int price, int qty, String icon) throws VmEx {
        if (code == null || name == null) throw new VmEx("Invalid item details");
        String id = code.trim().toUpperCase(), nm = name.trim();
        if (id.isEmpty() || nm.isEmpty() || price <= 0 || qty < 0) throw new VmEx("Invalid item details");
        String ic = (icon != null && !icon.isBlank()) ? icon.trim() : "🍿";
        int i = findSlot(id);
        if (i >= 0) items[i].set(nm, price, qty, ic);
        else if (count < items.length) items[count++] = new ItemInfo(id, nm, price, qty, ic);
        else throw new VmEx("Machine is full");
    }

    // simple bubble sort A-Z by item name
    public void sortByName() {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                if (items[j].getName().compareToIgnoreCase(items[j + 1].getName()) > 0) {
                    ItemInfo temp = items[j];
                    items[j] = items[j + 1];
                    items[j + 1] = temp;
                }
            }
        }
    }
}
