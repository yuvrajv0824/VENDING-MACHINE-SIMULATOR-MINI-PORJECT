package vm;

import vm.VendMach.VmEx;

// manages snack inventory: default items, search, restock, edit, move, add, and A-Z sort
public class Restock {
    // fixed array holds up to 50 snack slots
    private ItemInfo[] items = new ItemInfo[50];
    private int count = 0;

    // load default 20 snacks and sort A-Z
    public Restock() {
        // 20 default snacks: {slotId, name, price, qty, emoji}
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
            String[] r = rows[i]; // current snack row
            items[count++] = new ItemInfo(r[0], r[1], Integer.parseInt(r[2]), Integer.parseInt(r[3]), r[4]); // create ItemInfo and increment count
        }
        sortByName(); // sort initial items alphabetically A-Z
    }

    // return a trimmed copy of active snack slots
    public ItemInfo[] getItems() {
        ItemInfo[] copy = new ItemInfo[count]; // allocate exact-size array
        for (int i = 0; i < count; i++) copy[i] = items[i]; // copy each active slot
        return copy;
    }

    public ItemInfo getAt(int index) { return items[index]; } // return slot at index
    public int getCount() { return count; }                   // return active slot count

    // sum quantities across all active slots
    public int getTotalStock() {
        int sum = 0; // accumulator for total units
        for (int i = 0; i < count; i++) sum += items[i].getQty(); // add slot quantity
        return sum;
    }

    // linear search for slot id (case-insensitive)
    public int findSlot(String code) {
        if (code == null) return -1; // null cannot match any slot
        String key = code.trim().toUpperCase(); // normalize slot code
        for (int i = 0; i < count; i++) {
            if (items[i].getId().equals(key)) return i; // return matching index
        }
        return -1; // not found
    }

    // add stock to an existing slot
    public void restock(String code, int n) throws VmEx {
        int i = findSlot(code); // locate slot index
        if (i < 0) throw new VmEx("Unknown slot: " + code); // fail if slot missing
        if (n > 0) items[i].addQty(n); // add positive restock amount
    }

    // edit name, price, qty, and icon of a slot
    public void editItem(String code, String name, int price, int qty, String icon) throws VmEx {
        int i = findSlot(code); // locate slot index
        if (i < 0) throw new VmEx("Unknown slot: " + code); // fail if slot missing
        if (name == null || name.isBlank() || price <= 0 || qty < 0) throw new VmEx("Invalid edit values"); // validate inputs
        items[i].set(name.trim(), price, qty, (icon == null) ? "" : icon.trim()); // apply trimmed updates
    }

    // swap a slot left (-1) or right (+1)
    public String moveItem(String code, int dir) throws VmEx {
        int i = findSlot(code), j = i + dir; // compute source index i and target index j
        if (i < 0) throw new VmEx("Unknown slot: " + code); // fail if slot missing
        if (j < 0 || j >= count) throw new VmEx("Cannot move further"); // fail if target out of bounds
        // Swap contents of slots i and j while keeping slot IDs fixed
        ItemInfo a = items[i], b = items[j]; // references to both slots
        String n = a.getName(), ic = a.getIcon(); // save slot a's name and icon
        int p = a.getPrice(), q = a.getQty(); // save slot a's price and qty
        a.set(b.getName(), b.getPrice(), b.getQty(), b.getIcon()); // copy b's details into a
        b.set(n, p, q, ic); // copy saved a's details into b
        return "Swapped " + a.getId() + " with " + b.getId();
    }

    // add a new slot or overwrite an existing one
    public void addItem(String code, String name, int price, int qty, String icon) throws VmEx {
        if (code == null || name == null) throw new VmEx("Invalid item details"); // reject null inputs
        String id = code.trim().toUpperCase(), nm = name.trim(); // normalize ID and name
        if (id.isEmpty() || nm.isEmpty() || price <= 0 || qty < 0) throw new VmEx("Invalid item details"); // validate values
        String ic = (icon != null && !icon.isBlank()) ? icon.trim() : "🍿"; // fallback to default emoji if blank
        int i = findSlot(id); // check if slot already exists
        if (i >= 0) items[i].set(nm, price, qty, ic); // overwrite existing slot
        else if (count < items.length) items[count++] = new ItemInfo(id, nm, price, qty, ic); // append new slot
        else throw new VmEx("Machine is full"); // fail when 50-slot array is full
    }

    // simple bubble sort A-Z by item name
    public void sortByName() {
        for (int i = 0; i < count - 1; i++) { // outer pass
            for (int j = 0; j < count - 1 - i; j++) { // compare adjacent pairs
                if (items[j].getName().compareToIgnoreCase(items[j + 1].getName()) > 0) {
                    ItemInfo temp = items[j]; // temporarily hold left item
                    items[j] = items[j + 1];  // move smaller item left
                    items[j + 1] = temp;      // place larger item right
                }
            }
        }
    }
}
