package com.migration.java8.gc;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryNotificationInfo;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.util.ArrayList;
import java.util.List;
import javax.management.Notification;
import javax.management.NotificationEmitter;
import javax.management.NotificationListener;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Different memory pressure detection and response mechanisms
 * JDK 11 BEHAVIOR: Enhanced memory pressure handling, improved GC triggers
 * 
 * ERROR TYPE: OutOfMemoryError
 * ERROR MESSAGE: GC overhead limit exceeded, Java heap space
 * 
 * MIGRATION FIX: Update memory monitoring, adjust GC thresholds, review memory pressure handling
 * EFFORT LEVEL: Moderate
 */
public class Example60_MemoryPressureHandling {
    
    private static volatile boolean memoryPressureDetected = false;
    private static final List<Object> memoryConsumer = new ArrayList<>();
    
    public static void main(String[] args) {
        demonstrateMemoryPressureDetection();
        setupMemoryNotifications();
        testMemoryPressureResponse();
        showGCImprovements();
    }
    
    private static void demonstrateMemoryPressureDetection() {
        System.out.println("=== Memory Pressure Detection ===");
        
        System.out.println("Memory pressure handling changes from Java 8 to JDK 11:");
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        
        // Show current memory usage
        long heapUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long heapMax = memoryBean.getHeapMemoryUsage().getMax();
        double heapUsagePercent = (double) heapUsed / heapMax * 100;
        
        System.out.println("Current heap usage: " + heapUsed + " / " + heapMax + 
                          " (" + String.format("%.2f", heapUsagePercent) + "%)");
        
        System.out.println("\nKey improvements in JDK 11:");
        System.out.println("1. Better memory pressure detection algorithms");
        System.out.println("2. More responsive GC triggering");
        System.out.println("3. Improved memory notification mechanisms");
        System.out.println("4. Enhanced out-of-memory prediction");
    }
    
    private static void setupMemoryNotifications() {
        System.out.println("\n=== Memory Notifications Setup ===");
        
        // Set up memory threshold notifications
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            if (pool.getType() == MemoryType.HEAP && pool.isUsageThresholdSupported()) {
                // Set threshold at 80% of max memory
                long maxMemory = pool.getUsage().getMax();
                if (maxMemory > 0) {
                    long threshold = (long) (maxMemory * 0.8);
                    pool.setUsageThreshold(threshold);
                    
                    System.out.println("Set usage threshold for " + pool.getName() + 
                                     ": " + threshold + " bytes");
                }
            }
        }
        
        // Register notification listener
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        NotificationEmitter emitter = (NotificationEmitter) memoryBean;
        
        NotificationListener listener = new NotificationListener() {
            @Override
            public void handleNotification(Notification notification, Object handback) {
                if (notification.getType().equals(MemoryNotificationInfo.MEMORY_THRESHOLD_EXCEEDED)) {
                    System.out.println("Memory threshold exceeded: " + notification.getMessage());
                    memoryPressureDetected = true;
                    handleMemoryPressure();
                }
            }
        };
        
        emitter.addNotificationListener(listener, null, null);
        System.out.println("Memory notification listener registered");
    }
    
    private static void testMemoryPressureResponse() {
        System.out.println("\n=== Memory Pressure Response Testing ===");
        
        System.out.println("Testing memory pressure scenarios...");
        
        try {
            // Gradually consume memory to trigger pressure detection
            for (int i = 0; i < 100 && !memoryPressureDetected; i++) {
                // Allocate 1MB chunks
                byte[] chunk = new byte[1024 * 1024];
                memoryConsumer.add(chunk);
                
                if (i % 10 == 0) {
                    Runtime runtime = Runtime.getRuntime();
                    long used = runtime.totalMemory() - runtime.freeMemory();
                    long max = runtime.maxMemory();
                    double usage = (double) used / max * 100;
                    
                    System.out.println("Memory usage: " + String.format("%.2f", usage) + "%");
                    
                    if (usage > 70) {
                        System.out.println("Approaching memory pressure threshold");
                    }
                }
                
                // Small delay to allow GC
                Thread.sleep(10);
            }
            
        } catch (OutOfMemoryError e) {
            System.out.println("OutOfMemoryError caught: " + e.getMessage());
            handleOutOfMemory();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static void handleMemoryPressure() {
        System.out.println("\n=== Handling Memory Pressure ===");
        
        System.out.println("Memory pressure detected - implementing response:");
        
        // Clear some memory
        int initialSize = memoryConsumer.size();
        if (initialSize > 0) {
            // Remove half of the allocated memory
            int toRemove = initialSize / 2;
            for (int i = 0; i < toRemove; i++) {
                if (!memoryConsumer.isEmpty()) {
                    memoryConsumer.remove(memoryConsumer.size() - 1);
                }
            }
            System.out.println("Freed " + toRemove + " memory chunks");
        }
        
        // Force garbage collection
        System.gc();
        System.out.println("Garbage collection triggered");
        
        // Check memory after cleanup
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = runtime.maxMemory();
        double usage = (double) used / max * 100;
        
        System.out.println("Memory usage after cleanup: " + String.format("%.2f", usage) + "%");
    }
    
    private static void handleOutOfMemory() {
        System.out.println("\n=== Out of Memory Recovery ===");
        
        System.out.println("Implementing OOM recovery strategy:");
        
        // Clear all allocated memory
        memoryConsumer.clear();
        System.out.println("Cleared all allocated memory");
        
        // Force garbage collection
        System.gc();
        System.runFinalization();
        System.gc();
        
        System.out.println("Emergency garbage collection completed");
        
        // Report memory status
        Runtime runtime = Runtime.getRuntime();
        long free = runtime.freeMemory();
        long total = runtime.totalMemory();
        long max = runtime.maxMemory();
        
        System.out.println("Memory status after recovery:");
        System.out.println("  Free: " + free + " bytes");
        System.out.println("  Total: " + total + " bytes");
        System.out.println("  Max: " + max + " bytes");
    }
    
    private static void showGCImprovements() {
        System.out.println("\n=== GC Improvements in JDK 11 ===");
        
        System.out.println("Garbage collection improvements:");
        System.out.println("1. G1GC as default collector (better low-latency)");
        System.out.println("2. Improved concurrent collection algorithms");
        System.out.println("3. Better memory pressure prediction");
        System.out.println("4. Enhanced parallel GC performance");
        
        System.out.println("\nMemory pressure handling improvements:");
        System.out.println("1. More accurate memory usage tracking");
        System.out.println("2. Better threshold-based notifications");
        System.out.println("3. Improved adaptive heap sizing");
        System.out.println("4. Enhanced emergency collection triggers");
        
        System.out.println("\nMigration recommendations:");
        System.out.println("1. Review GC tuning parameters");
        System.out.println("2. Update memory monitoring tools");
        System.out.println("3. Test with realistic memory pressure scenarios");
        System.out.println("4. Consider G1GC-specific optimizations");
    }
    
    // Migration fix example
    private static void migrationFix() {
        System.out.println("\n=== Migration Fix ===");
        
        System.out.println("Best practices for memory pressure handling migration:");
        
        // Use proper memory monitoring
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        
        // Set up thresholds properly
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            if (pool.isUsageThresholdSupported()) {
                long maxMemory = pool.getUsage().getMax();
                if (maxMemory > 0) {
                    // Set threshold at 85% for early warning
                    pool.setUsageThreshold((long) (maxMemory * 0.85));
                }
            }
        }
        
        System.out.println("Proper memory monitoring configured");
        
        // Implement graceful degradation
        System.out.println("Implement graceful degradation strategies:");
        System.out.println("- Cache eviction policies");
        System.out.println("- Resource cleanup on pressure");
        System.out.println("- Circuit breaker patterns");
        System.out.println("- Backpressure mechanisms");
    }
}