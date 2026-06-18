public class ServerNode {
    private String name;
    
  
    private ICUThreadPool executor = new ICUThreadPool(3, 5);

    public ServerNode(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }


    public void processVitalSignTask(String clientId) {
        try {
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
     
                        Thread.sleep(1500); 
                        System.out.println("  [Success] " + name + " finished processing ICU telemetry for: " + clientId);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        } catch (Exception e) {
         
            System.err.println("  [ALERT/DLQ] " + name + " REJECTED packet from " + clientId + " -> " + e.getMessage());
        }
    }
}