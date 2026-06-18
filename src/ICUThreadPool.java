import java.util.LinkedList;
import java.util.Queue;


class ThreadPoolRejectedExecutionException extends Exception {
    public ThreadPoolRejectedExecutionException(String message) {
        super(message);
    }
}

public class ICUThreadPool {
    private final int maxWorkers;
    private final int queueCapacity;
    private int activeWorkers = 0;
    private final Queue<Runnable> taskQueue = new LinkedList<>();

    public ICUThreadPool(int maxWorkers, int queueCapacity) {
        this.maxWorkers = maxWorkers;
        this.queueCapacity = queueCapacity;
    }

    public synchronized boolean execute(Runnable task) throws ThreadPoolRejectedExecutionException {
        if (activeWorkers < maxWorkers) {
            activeWorkers++;
            runWorker(task);
            return true;
        }
        
        if (taskQueue.size() < queueCapacity) {
            taskQueue.add(task);
            System.out.println("[Thread Pool] ICU Task queued. Current Queue Depth: " + taskQueue.size());
            return true;
        }

        throw new ThreadPoolRejectedExecutionException("ThreadPoolRejectedExecutionException: Queue capacity exceeded.");
    }

    private void runWorker(Runnable initialTask) {
        new Thread(() -> {
            try {
                initialTask.run();
            } catch (Exception e) {
                System.err.println("Thread Pool task runtime failure: " + e.getMessage());
            }

            while (true) {
                Runnable nextTask;
                synchronized (this) {
                    if (taskQueue.isEmpty()) {
                        activeWorkers--;
                        return;
                    }
                    nextTask = taskQueue.poll();
                }
                try {
                    nextTask.run();
                } catch (Exception e) {
                    System.err.println("Thread Pool task runtime failure: " + e.getMessage());
                }
            }
        }).start();
    }
}