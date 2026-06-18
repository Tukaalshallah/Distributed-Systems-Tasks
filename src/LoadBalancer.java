

import java.util.SortedMap;
import java.util.TreeMap;

public class LoadBalancer {
    private final TreeMap<Integer, ServerNode> hashRing = new TreeMap<>();

    public void addServer(ServerNode server) {
      
        int angle = switch (server.getName()) {
            case "SRV-A" -> 120;
            case "SRV-B" -> 240;
            default -> 360; // SRV-C
        };
        hashRing.put(angle, server);
        System.out.println("[Hash Ring] Placed " + server.getName() + " at angle: " + angle + "°");
    }

    public ServerNode routeByConsistentHashing(String clientId) {
        if (hashRing.isEmpty()) return null;

  
        int clientAngle = Math.abs(clientId.hashCode() % 360);
        System.out.print("[Hash Ring] Client (" + clientId + ") Mapped to angle: " + clientAngle + "° -> ");

      
        SortedMap<Integer, ServerNode> tailMap = hashRing.tailMap(clientAngle);
        int chosenAngle = tailMap.isEmpty() ? hashRing.firstKey() : tailMap.firstKey();

        ServerNode chosenServer = hashRing.get(chosenAngle);
        System.out.println("Routed to " + chosenServer.getName());
        return chosenServer;
    }
}