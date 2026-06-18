import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class RMIStubInvoker {
    private final RMIDirectoryRegistry registry;
    
   
    private final Set<String> processedTransactionIds = new HashSet<>();
    

    private double mainServerBalance = 1000.00;
    private double replicaServerBalance = 1000.00;

    public RMIStubInvoker(RMIDirectoryRegistry registry) {
        this.registry = registry;
    }


    public void invokeRemoteMethod(String remoteName, String method, String txId, Object[] args) throws Exception {
        RemoteReference ref = registry.lookup(remoteName);
        if (ref == null) {
            throw new Exception("RMI Access Error: Name \"" + remoteName + "\" is not registered or lease expired.");
        }

        System.out.println("[RMI Stub] Marshaling remote call to " + remoteName + "." + method + "() | TxID: " + txId);

        if (processedTransactionIds.contains(txId)) {
            System.out.println("  [IDEMPOTENCY TRIGGER] Warning: Transaction " + txId + " was ALREADY processed!");
            System.out.println("  [Result] Returning previously cached success state. No double-deduction made.\n");
            return;
        }


        processedTransactionIds.add(txId);

  
        if (method.equals("credit")) {
            double amount = (double) args[1];
            mainServerBalance += amount; 
            System.out.println("[RMI Skeleton] Executed '" + method + "'. Main Server Balance Updated: $" + mainServerBalance);
           
            System.out.println("[Data Consistency] Notice: Replica Server Balance is currently out-of-sync: $" + replicaServerBalance);
            
     
            new Thread(() -> {
                try {
                    Thread.sleep(2000); 
                    replicaServerBalance += amount;
                    System.out.println("\n  [EVENTUAL CONSISTENCY SYNC] Replicas updated globally! Balanced achieved everywhere.");
                    System.out.println("  [Global Cluster Sync Status] Replica Server Balance: $" + replicaServerBalance + "\n");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }

        int rtt = (int) (Math.random() * 15) + 3;
        Thread.sleep(rtt);
        System.out.println("               [RMI Executor Result] SUCCESS for TxID: " + txId + " | Network RTT: " + rtt + "ms\n");
    }
}