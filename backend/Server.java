import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Server {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        RegistrationStore store = new RegistrationStore("d:\\ctf web\\data\\registrations.json");

        server.createContext("/api/events", cors(new EventsHandler()));
        server.createContext("/api/register", cors(new RegisterHandler(store)));
        server.createContext("/", cors(new NotFoundHandler()));

        server.setExecutor(null);
        System.out.println("CYBER L@NE backend running on http://localhost:" + port);
        server.start();
    }

    static HttpHandler cors(HttpHandler next) {
        return exchange -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            next.handle(exchange);
        };
    }

    static class EventsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, Json.obj("error", "Method Not Allowed"));
                return;
            }
            String json = "["
                    + Json.obj(
                    "name", "Workshops",
                    "desc", "Hands-on sessions on security tools and secure coding")
                    + ","
                    + Json.obj("name", "CTF", "desc", "Challenges across web, crypto, forensics, reversing")
                    + ","
                    + Json.obj("name", "PPT", "desc", "Technical paper presentations and research")
                    + ","
                    + Json.obj("name", "Fun Games", "desc", "Cyber-themed ice-breakers and team games")
                    + "]";
            send(exchange, 200, json);
        }
    }

    static class RegisterHandler implements HttpHandler {
        private final RegistrationStore store;
        RegisterHandler(RegistrationStore store) { this.store = store; }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, Json.obj("error", "Method Not Allowed"));
                return;
            }
            String body = readBody(exchange);
            Map<String, String> data = Json.parseSimple(body);
            String name = data.getOrDefault("name", "").trim();
            String college = data.getOrDefault("college", "").trim();
            String event = data.getOrDefault("event", "").trim();
            String contact = data.getOrDefault("contact", "").trim();
            if (name.isEmpty() || event.isEmpty()) {
                send(exchange, 400, Json.obj("error", "Missing required fields"));
                return;
            }
            store.append(Json.obj(
                    "name", name,
                    "college", college,
                    "event", event,
                    "contact", contact,
                    "ts", Long.toString(System.currentTimeMillis())
            ));
            send(exchange, 200, Json.obj("ok", "registered"));
        }
    }

    static class NotFoundHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            send(exchange, 404, Json.obj("error", "Not Found"));
        }
    }

    static void send(HttpExchange exchange, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
        exchange.close();
    }

    static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            byte[] buf = is.readAllBytes();
            return new String(buf, StandardCharsets.UTF_8);
        }
    }
}
