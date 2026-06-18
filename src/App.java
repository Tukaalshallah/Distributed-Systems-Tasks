

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class App {
    private static final RMIDirectoryRegistry registry = new RMIDirectoryRegistry();
    private static RMIStubInvoker rmiInvoker;
    private static final IngressDdosRateLimiter securityGate = new IngressDdosRateLimiter();

    public static RMIStubInvoker getRmiInvoker() {
        return rmiInvoker;
    }

    public static void main(String[] args) {
        System.out.println("=========================================================");
        System.out.println("   Distributed System Cloud Backend Server Starting...   ");
        System.out.println("=========================================================\n");

        try {
            RemoteReference ledgerRef = new RemoteReference("obj_ledger_993", "10.254.0.1", 1099, 3600000);
            registry.bind("LedgerService", ledgerRef);
            rmiInvoker = new RMIStubInvoker(registry);

            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            server.createContext("/api/traffic", new WebTrafficHandler());
            
            server.setExecutor(null); 
            server.start();
            
            System.out.println("\n[SUCCESS] Cloud Backend is live and listening on: http://localhost:8080/");
            System.out.println("👉 Ready to accept Frontend website connections...\n");

        } catch (Exception e) {
            System.err.println("[Initialization Fault] " + e.getMessage());
        }
    }
}


class WebTrafficHandler implements HttpHandler {
    private static final IngressDdosRateLimiter gate = new IngressDdosRateLimiter();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String query = exchange.getRequestURI().getQuery();
        String clientIp = "127.0.0.1";
        String tenantTier = "STANDARD_TENANT";

        if (query != null) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length > 1) {
                    if (pair[0].equals("ip")) clientIp = pair[1];
                    if (pair[0].equals("tier")) tenantTier = pair[1];
                }
            }
        }

        String responseMessage;
        int statusCode;

        boolean allowed = gate.allowIncomingRequest(clientIp, tenantTier);

        if (allowed) {
            try {
                String txId = "TX_" + (int)(Math.random() * 90000 + 10000);
                App.getRmiInvoker().invokeRemoteMethod("LedgerService", "credit", txId, new Object[]{"web_client", 100.0});
                
                statusCode = 200;
                responseMessage = "{\"status\":\"ALLOWED\", \"message\":\"Passed Security & RMI Transfer Executed Successfully!\"}";
            } catch (Exception e) {
                statusCode = 500;
                responseMessage = "{\"status\":\"ERROR\", \"message\":\"" + e.getMessage() + "\"}";
            }
        } else {
            statusCode = 429;
            responseMessage = "{\"status\":\"BLOCKED\", \"message\":\"HTTP 429 Too Many Requests. DDoS Shield Activated for IP: " + clientIp + "\"}";
        }

        byte[] responseBytes = responseMessage.getBytes();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(responseBytes);
        os.close();
    }
}