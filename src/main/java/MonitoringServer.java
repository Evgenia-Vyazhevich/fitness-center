import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import model.Client;
import service.FitnessService;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

final class MonitoringServer {
    private MonitoringServer() {
    }

    static void start(FitnessService service, PrometheusMeterRegistry registry) throws IOException {
        int port = Integer.getInteger("fitness.port", 8081);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        AtomicInteger nextClientId = new AtomicInteger();

        server.createContext("/metrics", exchange -> {
            if (accepts(exchange, "/metrics", "GET")) {
                respond(exchange, 200, "text/plain; version=0.0.4; charset=utf-8",
                        registry.scrape("text/plain"));
            }
        });
        server.createContext("/enroll", exchange -> {
            if (accepts(exchange, "/enroll", "POST")) {
                enroll(exchange, service, nextClientId.incrementAndGet());
            }
        });
        server.start();
    }

    private static void enroll(HttpExchange exchange, FitnessService service, int clientId)
            throws IOException {
        boolean enrolled;
        try {
            enrolled = service.enrollClient(1, new Client(clientId, "Client " + clientId));
        } catch (RuntimeException exception) {
            respond(exchange, 500, "text/plain; charset=utf-8", "Enrollment failed\n");
            return;
        }
        respond(exchange, enrolled ? 201 : 409, "text/plain; charset=utf-8",
                enrolled ? "Enrolled\n" : "No free places\n");
    }

    private static boolean accepts(HttpExchange exchange, String path, String method)
            throws IOException {
        if (!path.equals(exchange.getRequestURI().getPath())) {
            respond(exchange, 404, "text/plain; charset=utf-8", "Not found\n");
            return false;
        }
        if (!method.equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", method);
            respond(exchange, 405, "text/plain; charset=utf-8", "Method not allowed\n");
            return false;
        }
        return true;
    }

    private static void respond(HttpExchange exchange, int status, String type, String body)
            throws IOException {
        try {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", type);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
        } finally {
            exchange.close();
        }
    }
}
