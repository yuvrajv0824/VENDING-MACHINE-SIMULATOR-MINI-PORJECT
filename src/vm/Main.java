package vm;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

// day 3: change logic, refund, console cli (--cli), and web api
public class Main {
    public static void main(String[] args) throws Exception {
        VendMach vm = new VendMach();
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            runCli(vm);
            return;
        }
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        HttpServer srv = HttpServer.create(new InetSocketAddress(port), 0);
        srv.createContext("/", ex -> send(ex, 200, "text/html; charset=utf-8",
            Files.readAllBytes(Path.of("web/index.html"))));
        srv.createContext("/api/state", ex -> sendJson(ex, 200, true, vm, "INSERT COIN", null));
        srv.createContext("/api/coin", ex -> {
            String v = qVal(ex);
            try {
                int no = Integer.parseInt(v);
                vm.insert(no);
                sendJson(ex, 200, true, vm, "+Rs." + no + " ADDED", null);
            } catch (Exception e) {
                sendJson(ex, 400, false, vm, e.getMessage(), null);
            }
        });
        srv.createContext("/api/buy", ex -> {
            try {
                BuyRes r = vm.buy(qVal(ex));
                sendJson(ex, 200, true, vm, "DISPENSED " + r.item().name(), r.chg());
            } catch (Exception e) {
                sendJson(ex, 400, false, vm, e.getMessage(), null);
            }
        });
        srv.createContext("/api/refund", ex -> {
            Map<Coin, Integer> ch = vm.refund();
            sendJson(ex, 200, true, vm, ch.isEmpty() ? "NO BALANCE" : "REFUNDED", ch);
        });
        srv.start();
        System.out.println("Day 3 running at http://localhost:" + port);
    }

    private static void runCli(VendMach vm) {
        Scanner sc = new Scanner(System.in);
        boolean run = true;
        while (run) {
            System.out.println("\nBal: Rs." + vm.bal() + " | 1.Items 2.Coin 3.Buy 4.Refund 5.Restock 0.Exit");
            String ch = sc.nextLine().trim();
            try {
                if ("1".equals(ch)) {
                    for (Item it : vm.items().values()) {
                        System.out.printf("%s %-14s Rs.%-2d (x%d)%n", it.id(), it.name(), it.price(), it.qty());
                    }
                } else if ("2".equals(ch)) {
                    System.out.print("Coin (1/2/5/10/20): ");
                    System.out.println("Bal: Rs." + vm.insert(Integer.parseInt(sc.nextLine().trim())));
                } else if ("3".equals(ch)) {
                    System.out.print("Slot code: ");
                    BuyRes r = vm.buy(sc.nextLine().trim());
                    System.out.println("Dispensed " + r.item().name() + ", change Rs." + r.chgAmt() + " " + r.chg());
                } else if ("4".equals(ch)) {
                    System.out.println("Refunded: " + vm.refund());
                } else if ("5".equals(ch)) {
                    System.out.print("Code & qty: ");
                    vm.restock(sc.next(), Integer.parseInt(sc.next()));
                    sc.nextLine();
                } else if ("0".equals(ch)) {
                    run = false;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static String qVal(HttpExchange ex) {
        String q = ex.getRequestURI().getRawQuery();
        return q != null && q.contains("=") ? q.split("=", 2)[1] : "";
    }

    private static void sendJson(HttpExchange ex, int code, boolean ok, VendMach vm,
        String msg, Map<Coin, Integer> ch) throws IOException {
        StringBuilder sb = new StringBuilder("{\"ok\":").append(ok)
            .append(",\"msg\":\"").append(msg).append("\",\"bal\":").append(vm.bal())
            .append(",\"items\":[");
        int i = 0;
        for (Item it : vm.items().values()) {
            if (i++ > 0) sb.append(",");
            sb.append("{\"id\":\"").append(it.id()).append("\",\"name\":\"")
              .append(it.name()).append("\",\"price\":").append(it.price())
              .append(",\"qty\":").append(it.qty()).append("}");
        }
        sb.append("],\"chg\":{");
        if (ch != null) {
            i = 0;
            for (Map.Entry<Coin, Integer> e : ch.entrySet()) {
                if (i++ > 0) sb.append(",");
                sb.append("\"Rs.").append(e.getKey().val()).append("\":").append(e.getValue());
            }
        }
        sb.append("}}");
        send(ex, code, "application/json; charset=utf-8", sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange ex, int code, String type, byte[] b) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(b); }
    }
}
