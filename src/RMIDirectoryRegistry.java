import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class RMIDirectoryRegistry {

    private final Map<String, RemoteReference> lookupMap = new ConcurrentHashMap<>();


    public void bind(String name, RemoteReference ref) {
        lookupMap.put(name, ref);
        System.out.println("[RMI Registry] Bound object \"" + name + "\" -> rmi://" + ref.getHost() + ":" + ref.getPort() + "/" + ref.getObjId());
    }

    public RemoteReference lookup(String name) {
    
        evictDeadLeases();
        
        RemoteReference ref = lookupMap.get(name);
        if (ref == null) {
            System.out.println("[RMI Registry] Warning: Binding \"" + name + "\" not found or lease expired");
            return null;
        }
        return ref;
    }


    public void evictDeadLeases() {
        lookupMap.entrySet().removeIf(entry -> {
            if (entry.getValue().isLeaseExpired()) {
                System.out.println("[RMI Registry Cache Sweeper] Evicted dead remote object lease: \"" + entry.getKey() + "\" (Lease Expired)");
                return true;
            }
            return false;
        });
    }

    public void printRegistryStatus() {
        System.out.println("\n--- [Active Registry Bindings] ---");
        if (lookupMap.isEmpty()) {
            System.out.println("  No active remote references found.");
        }
        for (var entry : lookupMap.entrySet()) {
            System.out.println("  * " + entry.getKey() + " | Remaining Lease: " + entry.getValue().getRemainingLeaseSeconds() + "s");
        }
        System.out.println("----------------------------------\n");
    }
}