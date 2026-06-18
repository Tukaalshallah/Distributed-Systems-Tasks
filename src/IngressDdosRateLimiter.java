import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class IngressDdosRateLimiter {

    private final Map<String, List<Long>> redisClientLogs = new ConcurrentHashMap<>();
    

    private final int maxRequestsPerWindow = 10;
    private final long timeWindowMs = 2000;


    public boolean allowIncomingRequest(String clientIp, String tenantTier) {
        long now = System.currentTimeMillis();
        

        redisClientLogs.putIfAbsent(clientIp, new ArrayList<>());
        List<Long> timestamps = redisClientLogs.get(clientIp);


        synchronized (timestamps) {
            timestamps.removeIf(t -> (now - t) >= timeWindowMs);


            int dynamicLimit = maxRequestsPerWindow;
            if (tenantTier.equalsIgnoreCase("PREMIUM_TENANT")) {
                dynamicLimit = maxRequestsPerWindow * 2; 
            }


            if (timestamps.size() >= dynamicLimit) {
                System.out.println("  [HTTP 429 TOO MANY REQUESTS] DDoS Guard tripped for Client IP: " + clientIp 
                                   + " | Tenant Tier: " + tenantTier + " | Active Window Burst: " + timestamps.size() + " reqs");
                return false;
            }

            timestamps.add(now);
            return true;
        }
    }


    public void simulateGossipClusterSync() {
        System.out.println("\n  [GOSSIP PROTOCOL TRIGGER] Node propagating local rate-limiting counters to neighbors...");
        System.out.println("  [REDIS CLUSTER STATUS] Global cluster metrics synchronized with Eventual Consistency.\n");
    }
}