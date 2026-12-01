package vm;

import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

// day 1: minimal java http backend setup
public class Main {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        HttpServer srv = HttpServer.create(new InetSocketAddress(port), 0);
        srv.createContext("/", ex -> {
            byte[] b = Files.readAllBytes(Path.of("web/index.html"));
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, b.length);
            try (OutputStream out = ex.getResponseBody()) { out.write(b); }
        });
        srv.createContext("/api/state", ex -> {
            byte[] b = "{\"msg\":\"SNACK BOX READY\",\"bal\":0,\"slots\":[\"A1\",\"A2\",\"A3\"]}".getBytes();
            ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            ex.sendResponseHeaders(200, b.length);
            try (OutputStream out = ex.getResponseBody()) { out.write(b); }
        });
        srv.start();
        System.out.println("Day 1 setup running at http://localhost:" + port);
    }
}
