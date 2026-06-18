public class RemoteReference {
    private String objId;
    private String host;
    private int port;
    private long leaseExpireTime;

    public RemoteReference(String objId, String host, int port, long leaseDurationMs) {
        this.objId = objId;
        this.host = host;
        this.port = port;

        this.leaseExpireTime = System.currentTimeMillis() + leaseDurationMs;
    }

    public String getObjId() { return objId; }
    public String getHost() { return host; }
    public int getPort() { return port; }
    
    public boolean isLeaseExpired() {
        return System.currentTimeMillis() > leaseExpireTime;
    }

    public void renewLease(long leaseDurationMs) {
        this.leaseExpireTime = System.currentTimeMillis() + leaseDurationMs;
    }

    public long getRemainingLeaseSeconds() {
        long remaining = leaseExpireTime - System.currentTimeMillis();
        return remaining > 0 ? remaining / 1000 : 0;
    }
}