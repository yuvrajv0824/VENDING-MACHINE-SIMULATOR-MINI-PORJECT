package connection;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import vm.ItemInfo;
import vm.Payment;
import vm.VendMach;
import vm.VendMach.Res;

// handles HTTP web server, API routes, and JSON responses for frontend
public class WebServer {
    // start HTTP server on first available port (8080..8090)
    public static HttpServer start(VendMach vm, int startPort) {
        Path html = findHtml(); // locate frontend/index.html
        String[] routes = { "/api/state", "/api/coin", "/api/buy", "/api/refund", "/api/restock", "/api/edit", "/api/move", "/api/add", "/api/sort" }; // API endpoints
        for (int port = startPort; port <= startPort + 10; port++) {
            try {
                HttpServer srv = HttpServer.create(new InetSocketAddress(port), 0); // bind socket to port
                srv.createContext("/", new PageHandler(html)); // serve HTML UI at root
                for (int i = 0; i < routes.length; i++) {
                    srv.createContext(routes[i], new ApiHandler(vm, routes[i].substring(5))); // register each /api/<action> handler
                }
                srv.start(); // start background HTTP server threads
                System.out.println("Web UI: http://localhost:" + port);
                return srv;
            } catch (IOException ignored) {} // try next port if already in use
        }
        return null;
    }

    // find frontend/index.html from project root or subfolder
    private static Path findHtml() {
        String[] paths = { "exp/frontend/index.html", "org/frontend/index.html", "frontend/index.html", "../frontend/index.html" }; // candidate relative paths
        for (int i = 0; i < paths.length; i++) {
            Path p = Path.of(paths[i]); // build Path for candidate
            if (Files.exists(p)) return p; // return first existing HTML file
        }
        return Path.of("frontend/index.html"); // default fallback path
    }

    // serves the HTML page at "/"
    static class PageHandler implements HttpHandler {
        private Path html; // path to frontend/index.html
        PageHandler(Path html) { this.html = html; }

        public void handle(HttpExchange ex) throws IOException {
            send(ex, 200, "text/html; charset=utf-8", Files.readAllBytes(html)); // read HTML file and send 200 OK
        }
    }

    // routes /api/* requests to VendMach methods
    static class ApiHandler implements HttpHandler {
        private VendMach vm; // shared vending machine instance
        private String act;  // action name after "/api/"
        ApiHandler(VendMach vm, String act) { this.vm = vm; this.act = act; }

        public void handle(HttpExchange ex) throws IOException {
            String query = ex.getRequestURI().getRawQuery(); // read URL query parameters
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8); // read POST body
            try {
                switch (act) {
                    case "state": // return current machine state
                        sendJson(ex, 200, true, "Pick snacks to start", vm, null);
                        break;
                    case "coin": // insert coin into balance
                        int coin = getInt(query, body, "no", 0);
                        int bal = vm.insertCoin(coin);
                        sendJson(ex, 200, true, "+Rs." + coin + " added (Bal Rs." + bal + ")", vm, null);
                        break;
                    case "buy": // checkout cart with chosen payment method
                        String cart = getParam(query, body, "cart");
                        if (cart.isEmpty()) cart = getParam(query, body, "code");
                        Res r = vm.buyCart(cart, new Payment(getParam(query, body, "pay")));
                        sendJson(ex, 200, true, r.msg, vm, r.chg);
                        break;
                    case "refund": // return inserted coins
                        int[] ret = vm.refund();
                        String txt = formatCoins(ret);
                        sendJson(ex, 200, true, txt.isEmpty() ? "No coins" : "Returned: " + txt, vm, ret);
                        break;
                    case "edit": // edit slot name, price, qty, icon
                        String eCode = getParam(query, body, "code");
                        vm.editItem(eCode, getParam(query, body, "name"), getInt(query, body, "price", 0), getInt(query, body, "qty", 0), getParam(query, body, "icon"));
                        sendJson(ex, 200, true, "Saved " + eCode.toUpperCase(), vm, null);
                        break;
                    case "move": // swap slot left (-1) or right (+1)
                        sendJson(ex, 200, true, vm.moveItem(getParam(query, body, "code"), getInt(query, body, "dir", 0)), vm, null);
                        break;
                    case "add": // add new slot or overwrite existing
                        vm.addItem(getParam(query, body, "code"), getParam(query, body, "name"), getInt(query, body, "price", 0), getInt(query, body, "qty", 5), getParam(query, body, "icon"));
                        sendJson(ex, 200, true, "Added " + getParam(query, body, "name"), vm, null);
                        break;
                    case "sort": // sort items A-Z
                        vm.sortByName();
                        sendJson(ex, 200, true, "Sorted " + vm.getItemCount() + " items A-Z", vm, null);
                        break;
                    default: // restock existing slot
                        String rCode = getParam(query, body, "code");
                        vm.restock(rCode, getInt(query, body, "qty", 3));
                        sendJson(ex, 200, true, "Restocked " + rCode.toUpperCase(), vm, null);
                        break;
                }
            } catch (Exception e) {
                sendJson(ex, 400, false, e.getMessage(), vm, null); // return 400 JSON error on validation failure
            }
        }
    }

    // format coin counts as "2x Rs.10, 1x Rs.5"
    public static String formatCoins(int[] counts) {
        StringBuilder sb = new StringBuilder(); // output buffer
        for (int i = 0; i < VendMach.COINS.length; i++) {
            if (counts[i] > 0) { // include only non-zero coin counts
                if (sb.length() > 0) sb.append(", "); // add comma separator
                sb.append(counts[i]).append("x Rs.").append(VendMach.COINS[i]); // append count and denomination
            }
        }
        return sb.toString();
    }

    // read a parameter from URL query string or POST body (no HashMap)
    private static String getParam(String query, String body, String key) {
        String[] srcs = { query, body }; // search query string first, then POST body
        for (int s = 0; s < srcs.length; s++) {
            if (srcs[s] == null || srcs[s].isBlank()) continue; // skip empty source
            String[] parts = srcs[s].split("&"); // split key=value pairs
            for (int i = 0; i < parts.length; i++) {
                int eq = parts[i].indexOf('='); // find '=' separator
                if (eq > 0) {
                    String k = URLDecoder.decode(parts[i].substring(0, eq), StandardCharsets.UTF_8); // decode key
                    if (k.equals(key)) return URLDecoder.decode(parts[i].substring(eq + 1), StandardCharsets.UTF_8); // return decoded value
                }
            }
        }
        return ""; // return empty string if parameter not found
    }

    // parse integer parameter with fallback default
    private static int getInt(String query, String body, String key, int def) {
        String val = getParam(query, body, key);
        return val.isEmpty() ? def : Integer.parseInt(val);
    }

    // build JSON state response for the frontend
    private static void sendJson(HttpExchange ex, int code, boolean ok, String msg, VendMach vm, int[] chg) throws IOException {
        // Build top-level status and machine totals
        StringBuilder sb = new StringBuilder();
        sb.append("{\"ok\":").append(ok)
          .append(",\"msg\":\"").append(esc(msg)).append("\"")
          .append(",\"bal\":").append(vm.getBal())
          .append(",\"sales\":").append(vm.getSales())
          .append(",\"sold\":").append(vm.getSold())
          .append(",\"itemCount\":").append(vm.getItemCount())
          .append(",\"totalStock\":").append(vm.getTotalStock())
          .append(",\"items\":[");

        // Serialize each snack slot into the items JSON array
        ItemInfo[] list = vm.getItems();
        for (int i = 0; i < list.length; i++) {
            ItemInfo it = list[i];
            if (i > 0) sb.append(",");
            sb.append("{\"id\":\"").append(esc(it.getId())).append("\"")
              .append(",\"name\":\"").append(esc(it.getName())).append("\"")
              .append(",\"icon\":\"").append(esc(it.getIcon())).append("\"")
              .append(",\"price\":").append(it.getPrice())
              .append(",\"qty\":").append(it.getQty()).append("}");
        }
        sb.append("]");
        // Append drawer cash and change breakdown, then send response
        appendCoinJson(sb, "cash", vm.getCash(), false);
        appendCoinJson(sb, "chg", chg, true);
        sb.append("}");
        send(ex, code, "application/json; charset=utf-8", sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    // format cash or change coin counts as a JSON object
    private static void appendCoinJson(StringBuilder sb, String key, int[] counts, boolean skipZero) {
        sb.append(",\"").append(key).append("\":{"); // open JSON object for coin map
        if (counts != null) {
            boolean first = true; // track first entry for comma placement
            for (int i = 0; i < VendMach.COINS.length; i++) {
                if (skipZero && counts[i] <= 0) continue; // omit zero-count coins for change
                if (!first) sb.append(",");               // separate entries with comma
                sb.append("\"Rs.").append(VendMach.COINS[i]).append("\":").append(counts[i]); // write "Rs.X":count
                first = false;
            }
        }
        sb.append("}"); // close JSON object
    }

    // write HTTP status, headers, and response bytes
    private static void send(HttpExchange ex, int code, String type, byte[] data) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);   // set Content-Type header
        ex.sendResponseHeaders(code, data.length);         // send HTTP status and byte length
        try (OutputStream out = ex.getResponseBody()) { out.write(data); } // write body and close stream
    }

    // escape special characters for safe JSON string output
    private static String esc(String s) {
        if (s == null) return ""; // guard against null strings
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "").replace("\n", " "); // escape backslashes, quotes, newlines
    }
}
