package com.migration.java8.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;

/**
 * BREAKING CHANGE TYPE: Performance
 * 
 * JAVA 8 BEHAVIOR: Different default GC algorithms and tuning
 * JDK 11 BEHAVIOR: G1GC as default, different GC behavior and performance characteristics
 * 
 * ERROR TYPE: Performance difference
 * ERROR MESSAGE: Application performance may vary due to different GC algorithms
 * 
 * MIGRATION FIX: Review GC settings, benchmark performance, adjust GC tuning parameters
 * EFFORT LEVEL: Moderate
 */
public class Example51_GCAlgorithmChanges {
    
    public static void main(String[] args) {
        analyzeCurrentGC();
        testGCBehavior();
        demonstrateMemoryPatterns();
        showGCTuningOptions();
    }
    
    private static void analyzeCurrentGC() {
        System.out.println("=== Current GC Configuration ===");
        
        // Get all garbage collectors
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println("GC Name: " + gcBean.getName());
            System.out.println("  Collection Count: " + gcBean.getCollectionCount());
            System.out.println("  Collection Time: " + gcBean.getCollectionTime() + " ms");
            System.out.println("  Memory Pool Names: " + java.util.Arrays.toString(gcBean.getMemoryPoolNames()));
            System.out.println("  Valid: " + gcBean.isValid());
            System.out.println();
        }
        
        // Detect GC algorithm
        String gcAlgorithm = detectGCAlgorithm();
        System.out.println("Detected GC Algorithm: " + gcAlgorithm);
        
        // Show memory information
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        
        System.out.println("\nMemory Usage:");
        System.out.println("Heap Memory:");
        printMemoryUsage(heapUsage);
        System.out.println("Non-Heap Memory:");
        printMemoryUsage(nonHeapUsage);
    }
    
    private static String detectGCAlgorithm() {
        java.util.List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            String name = gcBean.getName().toLowerCase();
            
            if (name.contains("g1")) {
                return "G1 Garbage Collector";
            } else if (name.contains("parallel")) {
                return "Parallel GC";
            } else if (name.contains("cms") || name.contains("concurrent mark sweep")) {
                return "CMS (Concurrent Mark Sweep)";
            } else if (name.contains("serial")) {
                return "Serial GC";
            } else if (name.contains("shenandoah")) {
                return "Shenandoah GC";
            } else if (name.contains("zgc") || name.contains("z garbage collector")) {
                return "ZGC (Z Garbage Collector)";
            }
        }
        
        return "Unknown/Default GC";
    }
    
    private static void printMemoryUsage(MemoryUsage usage) {
        System.out.println("  Used: " + formatBytes(usage.getUsed()));
        System.out.println("  Committed: " + formatBytes(usage.getCommitted()));
        System.out.println("  Max: " + formatBytes(usage.getMax()));
        System.out.println("  Init: " + formatBytes(usage.getInit()));
    }
    
    private static String formatBytes(long bytes) {
        if (bytes < 0) return "N/A";
        
        String[] units = {"B", "KB", "MB", "GB"};
        int unitIndex = 0;
        double size = bytes;
        
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        
        return String.format("%.2f %s", size, units[unitIndex]);
    }
    
    private static void testGCBehavior() {
        System.out.println("\n=== GC Behavior Test ===");
        
        long initialCollections = getTotalCollections();
        long initialCollectionTime = getTotalCollectionTime();
        
        System.out.println("Initial GC stats:");
        System.out.println("  Collections: " + initialCollections);
        System.out.println("  Collection time: " + initialCollectionTime + " ms");
        
        // Allocate objects to trigger GC
        System.out.println("\nAllocating objects to trigger GC...");
        allocateObjects(1000, 10000);
        
        long afterCollections = getTotalCollections();
        long afterCollectionTime = getTotalCollectionTime();
        
        System.out.println("\nAfter allocation:");
        System.out.println("  Collections: " + afterCollections);
        System.out.println("  Collection time: " + afterCollectionTime + " ms");
        System.out.println("  Additional collections: " + (afterCollections - initialCollections));
        System.out.println("  Additional time: " + (afterCollectionTime - initialCollectionTime) + " ms");
        
        // Force GC and measure
        System.out.println("\nForcing garbage collection...");
        long beforeForced = System.currentTimeMillis();
        System.gc();
        long afterForced = System.currentTimeMillis();
        
        System.out.println("System.gc() took: " + (afterForced - beforeForced) + " ms");
        System.out.println("Note: System.gc() is a hint and may be ignored by the JVM");
    }
    
    private static long getTotalCollections() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long count = gcBean.getCollectionCount();
            if (count > 0) {
                total += count;
            }
        }
        return total;
    }
    
    private static long getTotalCollectionTime() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long time = gcBean.getCollectionTime();
            if (time > 0) {
                total += time;
            }
        }
        return total;
    }
    
    private static void allocateObjects(int iterations, int objectsPerIteration) {
        for (int i = 0; i < iterations; i++) {
            java.util.List<String> objects = new java.util.ArrayList<>();
            
            for (int j = 0; j < objectsPerIteration; j++) {
                objects.add("Object_" + i + "_" + j + "_" + System.nanoTime());
            }
            
            // Let some objects become eligible for GC
            if (i % 100 == 0) {
                objects.clear();
            }
        }
    }
    
    private static void demonstrateMemoryPatterns() {
        System.out.println("\n=== Memory Allocation Patterns ===");
        
        // Test different allocation patterns
        testAllocationPattern("Short-lived objects", () -> {
            for (int i = 0; i < 10000; i++) {
                String temp = "temporary_" + i;
                temp.length(); // Use the object briefly
            }
        });
        
        testAllocationPattern("Medium-lived objects", () -> {
            java.util.List<String> mediumLived = new java.util.ArrayList<>();
            for (int i = 0; i < 5000; i++) {
                mediumLived.add("medium_" + i);
            }
            // Objects live until end of method
        });
        
        testAllocationPattern("Large array allocation", () -> {
            int[] largeArray = new int[1000000];
            for (int i = 0; i < largeArray.length; i += 1000) {
                largeArray[i] = i;
            }
        });
    }
    
    private static void testAllocationPattern(String patternName, Runnable allocationTask) {
        System.out.println("\nTesting: " + patternName);
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long beforeUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long beforeCollections = getTotalCollections();
        
        long startTime = System.nanoTime();
        allocationTask.run();
        long endTime = System.nanoTime();
        
        long afterUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long afterCollections = getTotalCollections();
        
        System.out.println("  Execution time: " + ((endTime - startTime) / 1_000_000) + " ms");
        System.out.println("  Memory change: " + formatBytes(afterUsed - beforeUsed));
        System.out.println("  GC events: " + (afterCollections - beforeCollections));
    }
    
    private static void showGCTuningOptions() {
        System.out.println("\n=== GC Tuning Options ===");
        
        System.out.println("Java 8 vs JDK 11 GC Changes:");
        System.out.println("\n1. Default GC Algorithm:");
        System.out.println("   Java 8: Parallel GC (ParallelGC)");
        System.out.println("   JDK 11: G1 GC (Garbage First)");
        
        System.out.println("\n2. Common GC Options:");
        System.out.println("   -XX:+UseG1GC              (Enable G1GC)");
        System.out.println("   -XX:+UseParallelGC         (Enable Parallel GC)");
        System.out.println("   -XX:+UseSerialGC           (Enable Serial GC)");
        System.out.println("   -XX:+UseConcMarkSweepGC    (Enable CMS - deprecated)");
        
        System.out.println("\n3. G1GC Specific Options:");
        System.out.println("   -XX:MaxGCPauseMillis=200   (Target pause time)");
        System.out.println("   -XX:G1HeapRegionSize=16m   (G1 region size)");
        System.out.println("   -XX:G1NewSizePercent=20    (Min young gen size)");
        System.out.println("   -XX:G1MaxNewSizePercent=80 (Max young gen size)");
        
        System.out.println("\n4. Memory Options:");
        System.out.println("   -Xms<size>                 (Initial heap size)");
        System.out.println("   -Xmx<size>                 (Maximum heap size)");
        System.out.println("   -XX:NewRatio=3             (Old/Young generation ratio)");
        
        System.out.println("\n5. GC Logging (JDK 11):");
        System.out.println("   -Xlog:gc*:gc.log           (Basic GC logging)");
        System.out.println("   -Xlog:gc*:gc.log:time      (GC log with timestamps)");
        
        System.out.println("\n6. Migration Recommendations:");
        System.out.println("   - Benchmark application with different GC algorithms");
        System.out.println("   - Monitor GC logs for pause times and throughput");
        System.out.println("   - Test with production-like workloads");
        System.out.println("   - Consider G1GC for low-latency requirements");
        System.out.println("   - Update GC logging flags for JDK 11 format");
    }
}