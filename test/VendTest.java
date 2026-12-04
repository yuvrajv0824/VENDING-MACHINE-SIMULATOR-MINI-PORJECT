import vm.*;
import java.util.Map;

// zero-dependency unit tests for VendMach
public class VendTest {
    private static int pass = 0;
    private static int fail = 0;

    public static void main(String[] args) {
        testInsertCoin();
        testBadCoin();
        testBuyExact();
        testBuyWithChange();
        testLowBal();
        testBadCode();
        testNoStock();
        testRefund();
        testRestock();

        System.out.println("\nResult: " + pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }

    private static void testInsertCoin() {
        try {
            VendMach vm = new VendMach();
            vm.insert(1);
            vm.insert(5);
            vm.insert(10);
            eq(16, vm.bal(), "insert coins sum");
        } catch (Exception e) {
            err("insert coins sum", e);
        }
    }

    private static void testBadCoin() {
        VendMach vm = new VendMach();
        try {
            vm.insert(7);
            no("bad coin throws");
        } catch (BadCoinEx e) {
            ok("bad coin throws");
        }
    }

    private static void testBuyExact() {
        try {
            VendMach vm = new VendMach();
            int before = vm.items().get("A2").qty();
            vm.insert(10);
            vm.insert(5);
            BuyRes res = vm.buy("A2");
            eq(0, res.chgAmt(), "exact buy change");
            eq(0, vm.bal(), "exact buy balance reset");
            eq(before - 1, vm.items().get("A2").qty(), "exact buy stock drop");
        } catch (Exception e) {
            err("buy exact", e);
        }
    }

    private static void testBuyWithChange() {
        try {
            VendMach vm = new VendMach();
            vm.insert(20);
            BuyRes res = vm.buy("C1"); // price 12 -> change 8 (5+2+1)
            eq(8, res.chgAmt(), "change amt 8");
            eq(1, res.chg().getOrDefault(Coin.RS5, 0), "change 1x Rs.5");
            eq(1, res.chg().getOrDefault(Coin.RS2, 0), "change 1x Rs.2");
            eq(1, res.chg().getOrDefault(Coin.RS1, 0), "change 1x Rs.1");
        } catch (Exception e) {
            err("buy with change", e);
        }
    }

    private static void testLowBal() {
        VendMach vm = new VendMach();
        int before = vm.items().get("B1").qty();
        try {
            vm.insert(10);
            vm.buy("B1");
            no("low bal throws");
        } catch (LowBalEx e) {
            eq(before, vm.items().get("B1").qty(), "low bal keeps stock");
        } catch (Exception e) {
            err("low bal throws", e);
        }
    }

    private static void testBadCode() {
        VendMach vm = new VendMach();
        try {
            vm.buy("Z9");
            no("bad code throws");
        } catch (BadCodeEx e) {
            ok("bad code throws");
        } catch (Exception e) {
            err("bad code throws", e);
        }
    }

    private static void testNoStock() {
        try {
            VendMach vm = new VendMach();
            int qty = vm.items().get("B1").qty();
            for (int i = 0; i < qty; i++) {
                vm.insert(20);
                vm.insert(10);
                vm.buy("B1");
            }
            vm.insert(20);
            vm.insert(10);
            try {
                vm.buy("B1");
                no("out of stock throws");
            } catch (NoStockEx e) {
                ok("out of stock throws");
            }
        } catch (Exception e) {
            err("out of stock", e);
        }
    }

    private static void testRefund() {
        try {
            VendMach vm = new VendMach();
            vm.insert(10);
            vm.insert(2);
            Map<Coin, Integer> ret = vm.refund();
            eq(0, vm.bal(), "refund clears bal");
            eq(1, ret.getOrDefault(Coin.RS10, 0), "refund returns Rs.10");
            eq(1, ret.getOrDefault(Coin.RS2, 0), "refund returns Rs.2");
        } catch (Exception e) {
            err("refund", e);
        }
    }

    private static void testRestock() {
        try {
            VendMach vm = new VendMach();
            int before = vm.items().get("A1").qty();
            vm.restock("A1", 4);
            eq(before + 4, vm.items().get("A1").qty(), "restock adds qty");
        } catch (Exception e) {
            err("restock", e);
        }
    }

    private static void eq(int exp, int act, String name) {
        if (exp == act) ok(name);
        else {
            fail++;
            System.out.println("[FAIL] " + name + " -> expected " + exp + ", got " + act);
        }
    }

    private static void ok(String name) {
        pass++;
        System.out.println("[PASS] " + name);
    }

    private static void no(String name) {
        fail++;
        System.out.println("[FAIL] " + name);
    }

    private static void err(String name, Exception e) {
        fail++;
        System.out.println("[FAIL] " + name + " -> " + e.getMessage());
    }
}
