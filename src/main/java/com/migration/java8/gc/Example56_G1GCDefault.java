package com.migration.java8.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;

/**
 * BREAKING CHANGE TYPE: Default Change
 * 
 * JAVA 8 BEHAVIOR: Parallel GC is the default garbage collector
 * JDK 11 BEHAVIOR: G1GC becomes the default garbage collector for server-class machines
 * 
 * ERROR TYPE: Performance difference
 * ERROR MESSAGE: Different GC behavior and performance characteristics with new default
 * 
 * MIGRATION FIX: Understand G1GC behavior, benchmark performance, adjust if necessary
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example56_G1GCDefault {
    
    public static void main(String[] args) {
        analyzeDefaultGCChange();
        demonstrateG1Characteristics();
        compareWithParallel();
        showG1OptimalUseCases();
    }
    
    private static void analyzeDefaultGCChange() {
        System.out.println("=== Default GC Algorithm Change ===");
        
        System.out.println("Default GC evolution:");
        System.out.println("  Java 8 and earlier: Parallel GC (ParallelGC)");
        System.out.println("  JDK 9-10: G1GC for server-class machines (>2 cores, >2GB RAM)");
        System.out.println("  JDK 11+: G1GC is the universal server default");
        
        System.out.println("\nServer-class machine criteria:");
        System.out.println("  • 2 or more physical processors");
        System.out.println("  • 2GB or more physical memory");
        System.out.println("  • Not running in a container with limited resources");
        
        // Analyze current system
        analyzeCurrentSystem();
        
        // Detect current GC
        detectAndAnalyzeCurrentGC();
    }
    
    private static void analyzeCurrentSystem() {
        System.out.println("\n=== Current System Analysis ===");
        
        Runtime runtime = Runtime.getRuntime();
        int processors = runtime.availableProcessors();
        long maxMemory = runtime.maxMemory();
        
        System.out.println("Available processors: " + processors);
        System.out.println("Max memory: " + formatBytes(maxMemory));
        
        boolean isServerClass = processors >= 2 && maxMemory >= 2L * 1024 * 1024 * 1024; // 2GB
        System.out.println("Server-class machine: " + isServerClass);
        
        if (isServerClass) {
            System.out.println("  → Expected default GC in JDK 11+: G1GC");
        } else {
            System.out.println("  → Expected default GC in JDK 11+: Serial GC");
        }
        
        // Check JVM info
        String javaVersion = System.getProperty("java.version");
        String vmName = System.getProperty("java.vm.name");
        String vmVersion = System.getProperty("java.vm.version");
        
        System.out.println("\nJVM Information:");
        System.out.println("  Java version: " + javaVersion);
        System.out.println("  VM name: " + vmName);
        System.out.println("  VM version: " + vmVersion);
    }
    
    private static void detectAndAnalyzeCurrentGC() {
        System.out.println("\n=== Current GC Detection ===");
        
        boolean g1Detected = false;
        boolean parallelDetected = false;
        boolean serialDetected = false;
        
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            String gcName = gcBean.getName();
            System.out.println("Active GC: " + gcName);
            
            String gcNameLower = gcName.toLowerCase();
            
            if (gcNameLower.contains("g1")) {
                g1Detected = true;
                System.out.println("  ✓ G1 Garbage Collector detected");
                analyzeG1Configuration(gcBean);
            } else if (gcNameLower.contains("parallel")) {
                parallelDetected = true;
                System.out.println("  ○ Parallel GC detected");
                analyzeParallelConfiguration(gcBean);
            } else if (gcNameLower.contains("serial")) {
                serialDetected = true;
                System.out.println("  ○ Serial GC detected");
            }
            
            System.out.println("    Collection count: " + gcBean.getCollectionCount());
            System.out.println("    Collection time: " + gcBean.getCollectionTime() + " ms");
            System.out.println("    Memory pools: " + java.util.Arrays.toString(gcBean.getMemoryPoolNames()));
        }
        
        // Provide analysis based on detected GC
        provideGCAnalysis(g1Detected, parallelDetected, serialDetected);
    }
    
    private static void analyzeG1Configuration(GarbageCollectorMXBean gcBean) {
        System.out.println("    G1GC Analysis:");
        
        // Try to get G1-specific information from memory pools
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            String poolName = pool.getName();
            if (poolName.contains("G1")) {
                System.out.println("    Memory pool: " + poolName);
                if (pool.getUsage() != null) {
                    System.out.println("      Used: " + formatBytes(pool.getUsage().getUsed()));
                    System.out.println("      Committed: " + formatBytes(pool.getUsage().getCommitted()));
                }
            }
        }
        
        System.out.println("    Benefits:");
        System.out.println("      • Predictable pause times");
        System.out.println("      • Good for large heaps (>6GB)");
        System.out.println("      • Adaptive and self-tuning");
    }
    
    private static void analyzeParallelConfiguration(GarbageCollectorMXBean gcBean) {
        System.out.println("    Parallel GC Analysis:");
        System.out.println("    Benefits:");
        System.out.println("      • High throughput");
        System.out.println("      • Low overhead");
        System.out.println("      • Simple and reliable");
        System.out.println("    Considerations:");
        System.out.println("      • Stop-the-world pauses");
        System.out.println("      • Less predictable pause times");
    }
    
    private static void provideGCAnalysis(boolean g1Detected, boolean parallelDetected, boolean serialDetected) {
        System.out.println("\n=== GC Configuration Analysis ===");
        
        if (g1Detected) {
            System.out.println("✅ Your application is using G1GC (JDK 11+ default)");
            System.out.println("   This is optimal for most server applications");
            System.out.println("   No action needed unless performance issues are observed");
        } else if (parallelDetected) {
            System.out.println("⚠️  Your application is using Parallel GC (Java 8 default)");
            System.out.println("   Consider if G1GC would benefit your application:");
            System.out.println("   • If heap size > 6GB: G1GC likely better");
            System.out.println("   • If pause times matter: G1GC provides predictability");
            System.out.println("   • If throughput is critical: Parallel GC might be better");
        } else if (serialDetected) {
            System.out.println("ℹ️  Your application is using Serial GC");
            System.out.println("   This is appropriate for small applications or containers");
            System.out.println("   Consider G1GC if scaling up resources");
        } else {
            System.out.println("🔍 Unknown or specialized GC detected");
            System.out.println("   Review GC configuration for optimal performance");
        }
    }
    
    private static void demonstrateG1Characteristics() {
        System.out.println("\n=== G1GC Characteristics ===");
        
        System.out.println("G1 (Garbage First) Key Features:");
        
        System.out.println("\n1. Region-based Heap Layout:");
        System.out.println("   • Heap divided into regions (1MB-32MB each)");
        System.out.println("   • Regions classified as Eden, Survivor, Old, or Humongous");
        System.out.println("   • Dynamic region assignment based on allocation patterns");
        
        System.out.println("\n2. Generational Collection:");
        System.out.println("   • Young generation collections (pause time bounded)");
        System.out.println("   • Mixed collections (young + some old regions)");
        System.out.println("   • Concurrent marking to identify old region candidates");
        
        System.out.println("\n3. Pause Time Prediction:");
        System.out.println("   • Target pause time configurable (-XX:MaxGCPauseMillis)");
        System.out.println("   • Adaptive collection set sizing");
        System.out.println("   • Predictive model for pause time estimation");
        
        System.out.println("\n4. Concurrent Operations:");
        System.out.println("   • Concurrent marking of reachable objects");
        System.out.println("   • Concurrent refinement of remembered sets");
        System.out.println("   • Concurrent cleanup of empty regions");
        
        // Demonstrate G1 behavior with memory allocation
        demonstrateG1Behavior();
    }
    
    private static void demonstrateG1Behavior() {
        System.out.println("\n=== G1GC Behavior Demonstration ===");
        
        // Get initial GC statistics
        long initialCollections = getTotalCollections();
        long initialCollectionTime = getTotalCollectionTime();
        
        System.out.println("Before allocation test:");
        System.out.println("  Total collections: " + initialCollections);
        System.out.println("  Total collection time: " + initialCollectionTime + " ms");
        
        // Perform allocation test that might trigger G1 collection
        System.out.println("\nPerforming G1-specific allocation patterns...");
        
        // Test 1: Young generation allocation
        allocateYoungGenObjects();
        
        // Test 2: Long-lived objects
        allocateLongLivedObjects();
        
        // Test 3: Large objects (potentially humongous)
        allocateLargeObjects();
        
        // Get final statistics
        long finalCollections = getTotalCollections();
        long finalCollectionTime = getTotalCollectionTime();
        
        System.out.println("\nAfter allocation test:");
        System.out.println("  Total collections: " + finalCollections);
        System.out.println("  Total collection time: " + finalCollectionTime + " ms");
        System.out.println("  New collections: " + (finalCollections - initialCollections));
        System.out.println("  Additional time: " + (finalCollectionTime - initialCollectionTime) + " ms");
        
        if (finalCollections > initialCollections) {
            System.out.println("  ✓ GC events observed during test");
        } else {
            System.out.println("  ○ No GC events triggered (heap may be large enough)");
        }
    }
    
    private static void allocateYoungGenObjects() {
        // Allocate many short-lived objects
        for (int i = 0; i < 10000; i++) {
            java.util.List<String> temp = new java.util.ArrayList<>();
            for (int j = 0; j < 100; j++) {
                temp.add("young_gen_object_" + i + "_" + j);
            }
            // Objects become eligible for GC at end of loop iteration
        }
    }
    
    private static void allocateLongLivedObjects() {
        // Create some longer-lived objects
        java.util.List<Object> longLived = new java.util.ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < 100; j++) {
                sb.append("long_lived_data_").append(i).append("_").append(j).append(" ");
            }
            longLived.add(sb.toString());
        }
        
        // Keep reference to prevent immediate GC
        if (longLived.size() > 0) {
            // Some processing...
            longLived.clear(); // Allow GC
        }
    }
    
    private static void allocateLargeObjects() {
        // Allocate objects that might be considered "humongous" by G1
        // (Humongous objects are >= 50% of region size)
        try {
            for (int i = 0; i < 10; i++) {
                // Large arrays that might trigger humongous object handling
                int[] largeArray = new int[100000]; // ~400KB array
                for (int j = 0; j < largeArray.length; j += 1000) {
                    largeArray[j] = j;
                }
                
                // Use the array briefly
                if (largeArray[0] == 0) {
                    // Processing...
                }
            }
        } catch (OutOfMemoryError e) {
            System.out.println("  OutOfMemoryError during large object allocation: " + e.getMessage());
        }
    }
    
    private static void compareWithParallel() {
        System.out.println("\n=== G1GC vs Parallel GC Comparison ===");
        
        System.out.println("Performance Characteristics:");
        
        System.out.printf("%-25s %-20s %-20s%n", "Aspect", "Parallel GC", "G1GC");
        System.out.println("─".repeat(65));
        System.out.printf("%-25s %-20s %-20s%n", "Throughput", "Excellent", "Good");
        System.out.printf("%-25s %-20s %-20s%n", "Pause Times", "Variable", "Predictable");
        System.out.printf("%-25s %-20s %-20s%n", "Memory Overhead", "Low (~2%)", "Higher (~5-8%)");
        System.out.printf("%-25s %-20s %-20s%n", "Large Heap Support", "Good", "Excellent");
        System.out.printf("%-25s %-20s %-20s%n", "Tuning Complexity", "Simple", "Moderate");
        System.out.printf("%-25s %-20s %-20s%n", "Best For", "Batch jobs", "Server apps");
        
        System.out.println("\nWhen to stick with Parallel GC:");
        System.out.println("  • Batch processing applications");
        System.out.println("  • Throughput is more important than latency");
        System.out.println("  • Small to medium heap sizes (<6GB)");
        System.out.println("  • Simple deployment and tuning requirements");
        System.out.println("  • Applications with predictable allocation patterns");
        
        System.out.println("\nWhen G1GC is preferred:");
        System.out.println("  • Interactive applications requiring consistent response times");
        System.out.println("  • Large heap sizes (>6GB)");
        System.out.println("  • Applications with mixed allocation patterns");
        System.out.println("  • Service-oriented architectures");
        System.out.println("  • Applications that benefit from pause time predictability");
        
        // Override suggestion
        System.out.println("\nOverride Default GC Selection:");
        System.out.println("  Force Parallel GC: -XX:+UseParallelGC");
        System.out.println("  Force G1GC: -XX:+UseG1GC");
        System.out.println("  Force Serial GC: -XX:+UseSerialGC");
    }
    
    private static void showG1OptimalUseCases() {
        System.out.println("\n=== G1GC Optimal Use Cases ===");
        
        System.out.println("Scenarios where G1GC excels:");
        
        System.out.println("\n1. Web Applications:");
        System.out.println("   • Consistent response times required");
        System.out.println("   • Mixed allocation patterns (short and long-lived objects)");
        System.out.println("   • Heap sizes typically 4GB+");
        System.out.println("   • SLA requirements for 99th percentile response times");
        
        System.out.println("\n2. Microservices:");
        System.out.println("   • Multiple services in containers");
        System.out.println("   • Variable load patterns");
        System.out.println("   • Need for predictable pause times");
        System.out.println("   • Automatic adaptation to changing workloads");
        
        System.out.println("\n3. Data Processing:");
        System.out.println("   • Large datasets in memory");
        System.out.println("   • Mix of streaming and batch processing");
        System.out.println("   • Need to handle allocation spikes");
        System.out.println("   • Long-running processes");
        
        System.out.println("\n4. Enterprise Applications:");
        System.out.println("   • Complex object graphs");
        System.out.println("   • Caching layers with varying lifespans");
        System.out.println("   • User-interactive components");
        System.out.println("   • Large heap requirements");
        
        System.out.println("\nG1GC Configuration Recommendations:");
        System.out.println("  Basic setup: -XX:+UseG1GC -XX:MaxGCPauseMillis=100");
        System.out.println("  For latency: -XX:MaxGCPauseMillis=50");
        System.out.println("  For throughput: -XX:MaxGCPauseMillis=200");
        System.out.println("  Large heaps: -XX:G1HeapRegionSize=32m");
        System.out.println("  Monitoring: -Xlog:gc*:gc.log:time");
        
        System.out.println("\nMigration Testing Strategy:");
        System.out.println("  1. Baseline current performance with existing GC");
        System.out.println("  2. Test with default G1GC settings");
        System.out.println("  3. Adjust MaxGCPauseMillis based on requirements");
        System.out.println("  4. Monitor for 24-48 hours under normal load");
        System.out.println("  5. Fine-tune based on GC log analysis");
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
    
    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}