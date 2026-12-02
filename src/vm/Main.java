package vm;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// day 2: models, exceptions, and coin insert endpoint
public class Main {
    public static void main(String[] args) throws Exception {
        VendMach vm = new VendMach();
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        HttpServer srv = HttpServer.create(new InetSocketAddress(port), 0);

        srv.createContext("/", ex -> {
            byte[] b = Files.readAllBytes(Path.of("web/index.html"));
            send(ex, 200, "text/html; charset=utf-8", b);
        });
        srv.createContext("/api/state", ex -> sendJson(ex, 200, vm, "INSERT COIN"));
        srv.createContext("/api/coin", ex -> {
            String q = ex.getRequestURI().getRawQuery();
            try {
                int no = q != null && q.contains("=") ? Integer.parseInt(q.split("=")[1]) : 0;
                vm.insert(no);
                sendJson(ex, 200, vm, "+Rs." + no + " ADDED");
            } catch (Exception e) {
                sendJson(ex, 400, vm, e.getMessage());
            }
        });
        srv.start();
        System.out.println("Day 2 running at http://localhost:" + port);
    }

    private static void sendJson(HttpExchange ex, int code, VendMach vm, String msg) throws IOException {
        StringBuilder sb = new StringBuilder("{\"msg\":\"").append(msg).append("\",\"bal\":").append(vm.bal()).append(",\"items\":[");
        int i = 0;
        for (Item it : vm.items().values()) {
            if (i++ > 0) sb.append(",");
            sb.append("{\"id\":\"").append(it.id()).append("\",\"name\":\"").append(it.name())
              .append("\",\"price\":").append(it.price()).append(",\"qty\":").append(it.qty()).append("}");
        }
        sb.append("]}");
        send(ex, code, "application/json; charset=utf-8", sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange ex, int code, String type, byte[] b) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(b); }
    }
}
