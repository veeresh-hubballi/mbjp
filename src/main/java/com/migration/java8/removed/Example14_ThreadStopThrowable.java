package com.migration.java8.removed;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: Thread.stop(Throwable) method exists (deprecated)
 * JDK 11 BEHAVIOR: Method completely removed
 * 
 * ERROR TYPE: CompilationError
 * ERROR MESSAGE: cannot find symbol: method stop(Throwable)
 * 
 * MIGRATION FIX: Use interrupt() mechanism or cooperative cancellation
 * EFFORT LEVEL: Moderate
 */
public class Example14_ThreadStopThrowable {
    
    public static void main(String[] args) throws InterruptedException {
        Thread workerThread = new Thread(new WorkerTask());
        workerThread.start();
        
        Thread.sleep(1000);
        
        // This method is removed in JDK 11
        workerThread.stop(new RuntimeException("Forced stop"));
        
        workerThread.join();
        System.out.println("Thread stopped");
    }
    
    static class WorkerTask implements Runnable {
        @Override
        public void run() {
            try {
                for (int i = 0; i < 10; i++) {
                    System.out.println("Working... " + i);
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                System.out.println("Thread interrupted");
            }
        }
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    static class MigrationExample {
        public static void demonstrateProperCancellation() throws InterruptedException {
            InterruptibleWorker worker = new InterruptibleWorker();
            Thread workerThread = new Thread(worker);
            workerThread.start();
            
            Thread.sleep(1000);
            
            // Proper way: use interrupt
            workerThread.interrupt();
            
            workerThread.join();
            System.out.println("Thread cancelled properly");
        }
        
        static class InterruptibleWorker implements Runnable {
            private volatile boolean cancelled = false;
            
            public void cancel() {
                cancelled = true;
            }
            
            @Override
            public void run() {
                try {
                    for (int i = 0; i < 10 && !cancelled; i++) {
                        if (Thread.currentThread().isInterrupted()) {
                            System.out.println("Thread interrupted, exiting");
                            return;
                        }
                        System.out.println("Working... " + i);
                        Thread.sleep(500);
                    }
                } catch (InterruptedException e) {
                    System.out.println("Thread interrupted during sleep");
                    Thread.currentThread().interrupt(); // Restore interrupted status
                }
            }
        }
    }
    */
}