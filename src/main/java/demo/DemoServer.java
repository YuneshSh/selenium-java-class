package demo;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * The demo app every lesson tests: a tiny shop plus practice pages.
 *
 * It uses only the JDK's built-in HTTP server, so there is nothing to install.
 * Static pages live in src/main/resources/demo-app/. A few JSON endpoints give
 * the pages real network traffic (login, session cookie, products, download).
 *
 *   mvn compile exec:java          -> http://localhost:3200
 *
 * The tests start it themselves (see framework.BaseTest), so you only run it by
 * hand when you want to click around in a real browser.
 */
public final class DemoServer {

    public static final int DEFAULT_PORT = 3200;

    /** username -> {password, display name}. "locked_user" exists but cannot log in. */
    private static final Map<String, String[]> USERS = Map.of(
            "standard_user", new String[]{"secret123", "Standard User"},
            "admin", new String[]{"admin123", "Admin"},
            "locked_user", new String[]{"secret123", "Locked User"});

    /** session id -> username. Lives in memory, so a restart logs everybody out. */
    private static final Map<String, String> SESSIONS = new ConcurrentHashMap<>();

    static final String PRODUCTS_JSON = """
            [
              {"id": 1, "name": "Backpack",        "price": 29.99, "category": "Bags",        "stock": 5},
              {"id": 2, "name": "Bike Light",      "price":  9.99, "category": "Accessories", "stock": 12},
              {"id": 3, "name": "Bolt T-Shirt",    "price": 15.99, "category": "Clothing",    "stock": 0},
              {"id": 4, "name": "Fleece Jacket",   "price": 49.99, "category": "Clothing",    "stock": 3},
              {"id": 5, "name": "Onesie",          "price":  7.99, "category": "Clothing",    "stock": 8},
              {"id": 6, "name": "Water Bottle",    "price": 12.50, "category": "Accessories", "stock": 0}
            ]
            """;

    private static final String ORDERS_CSV = """
            order_id,customer,total,status
            1001,Ava,39.98,PAID
            1002,Ben,49.99,SHIPPED
            1003,Chloe,7.99,CANCELLED
            """;

    private HttpServer server;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0])
                : Integer.parseInt(System.getProperty("port", String.valueOf(DEFAULT_PORT)));
        DemoServer app = new DemoServer();
        app.start(port);
        System.out.println("Demo app running on http://localhost:" + app.port() + "  (Ctrl+C to stop)");
    }

    public synchronized void start(int port) throws IOException {
        if (server != null) return;
        // 0.0.0.0 so a browser inside Docker (Selenium Grid, lesson 12) can reach it too.
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.setExecutor(Executors.newFixedThreadPool(16));
        server.createContext("/api/products", ex -> send(ex, 200, "application/json", PRODUCTS_JSON));
        server.createContext("/api/login", DemoServer::login);
        server.createContext("/api/logout", DemoServer::logout);
        server.createContext("/api/me", DemoServer::me);
        server.createContext("/api/slow", DemoServer::slow);
        server.createContext("/download/orders.csv", ex -> {
            ex.getResponseHeaders().add("Content-Disposition", "attachment; filename=\"orders.csv\"");
            send(ex, 200, "text/csv", ORDERS_CSV);
        });
        server.createContext("/", DemoServer::staticFile);
        server.start();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    // ---------------------------------------------------------------- handlers

    private static void login(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            send(ex, 405, "application/json", "{\"error\":\"Use POST\"}");
            return;
        }
        Map<String, String> form = parseForm(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        String username = form.getOrDefault("username", "");
        String password = form.getOrDefault("password", "");
        String[] user = USERS.get(username);

        if (username.isBlank() || password.isBlank()) {
            send(ex, 400, "application/json", "{\"error\":\"Username and password are required\"}");
        } else if (user == null || !user[0].equals(password)) {
            send(ex, 401, "application/json", "{\"error\":\"Invalid username or password\"}");
        } else if ("locked_user".equals(username)) {
            send(ex, 403, "application/json", "{\"error\":\"This account is locked\"}");
        } else {
            String sessionId = UUID.randomUUID().toString();
            SESSIONS.put(sessionId, username);
            ex.getResponseHeaders().add("Set-Cookie", "session=" + sessionId + "; Path=/; HttpOnly; SameSite=Lax");
            send(ex, 200, "application/json", "{\"name\":\"" + user[1] + "\"}");
        }
    }

    private static void logout(HttpExchange ex) throws IOException {
        String sessionId = cookie(ex, "session");
        if (sessionId != null) SESSIONS.remove(sessionId);
        ex.getResponseHeaders().add("Set-Cookie", "session=; Path=/; Max-Age=0");
        send(ex, 200, "application/json", "{\"ok\":true}");
    }

    private static void me(HttpExchange ex) throws IOException {
        String sessionId = cookie(ex, "session");
        String username = sessionId == null ? null : SESSIONS.get(sessionId);
        if (username == null) {
            send(ex, 401, "application/json", "{\"error\":\"Not logged in\"}");
        } else {
            send(ex, 200, "application/json",
                    "{\"username\":\"" + username + "\",\"name\":\"" + USERS.get(username)[1] + "\"}");
        }
    }

    /** /api/slow?ms=1500 answers after a delay: handy for wait and timeout demos. */
    private static void slow(HttpExchange ex) throws IOException {
        Map<String, String> q = parseForm(ex.getRequestURI().getRawQuery());
        long ms = Math.min(10_000, Long.parseLong(q.getOrDefault("ms", "1000")));
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        send(ex, 200, "application/json", "{\"waitedMs\":" + ms + "}");
    }

    private static void staticFile(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        if (path.contains("..")) {
            send(ex, 400, "text/plain", "Bad path");
            return;
        }
        try (InputStream in = DemoServer.class.getResourceAsStream("/demo-app" + path)) {
            if (in == null) {
                send(ex, 404, "text/html", "<h1>404</h1><p>Page not found: " + path + "</p>");
                return;
            }
            send(ex, 200, contentType(path), in.readAllBytes());
        }
    }

    // ---------------------------------------------------------------- helpers

    private static String contentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        if (path.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }

    private static String cookie(HttpExchange ex, String name) {
        String header = ex.getRequestHeaders().getFirst("Cookie");
        if (header == null) return null;
        for (String part : header.split(";")) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length == 2 && kv[0].equals(name)) return kv[1];
        }
        return null;
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isBlank()) return map;
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return map;
    }

    private static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        send(ex, status, type.contains("charset") ? type : type + "; charset=utf-8",
                body.getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(body);
        }
    }
}
