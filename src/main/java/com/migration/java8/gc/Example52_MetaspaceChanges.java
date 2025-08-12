package com.migration.java8.gc;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryUsage;

/**
 * BREAKING CHANGE TYPE: Architectural
 * 
 * JAVA 8 BEHAVIOR: PermGen replaced with Metaspace, unlimited by default
 * JDK 11 BEHAVIOR: Continued Metaspace usage with different tuning characteristics
 * 
 * ERROR TYPE: OutOfMemoryError
 * ERROR MESSAGE: java.lang.OutOfMemoryError: Metaspace
 * 
 * MIGRATION FIX: Review Metaspace sizing, monitor class loading patterns, adjust -XX:MaxMetaspaceSize
 * EFFORT LEVEL: Moderate
 */
public class Example52_MetaspaceChanges {
    
    public static void main(String[] args) {
        analyzeMetaspace();
        demonstrateClassLoading();
        testMetaspaceUsage();
        showMetaspaceTuning();
    }
    
    private static void analyzeMetaspace() {
        System.out.println("=== Metaspace Analysis ===");
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        
        // Find Metaspace memory pool
        MemoryPoolMXBean metaspacePool = null;
        MemoryPoolMXBean compressedClassSpacePool = null;
        
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            String poolName = pool.getName();
            System.out.println("Memory Pool: " + poolName);
            System.out.println("  Type: " + pool.getType());
            System.out.println("  Usage: " + formatMemoryUsage(pool.getUsage()));
            System.out.println("  Peak Usage: " + formatMemoryUsage(pool.getPeakUsage()));
            System.out.println("  Collection Usage: " + formatMemoryUsage(pool.getCollectionUsage()));
            System.out.println();
            
            if (poolName.contains("Metaspace")) {
                metaspacePool = pool;
            } else if (poolName.contains("Compressed Class Space")) {
                compressedClassSpacePool = pool;
            }
        }
        
        // Detailed Metaspace information
        if (metaspacePool != null) {
            System.out.println("=== Metaspace Details ===");
            MemoryUsage usage = metaspacePool.getUsage();
            System.out.println("Current Metaspace Usage:");
            System.out.println("  Used: " + formatBytes(usage.getUsed()));
            System.out.println("  Committed: " + formatBytes(usage.getCommitted()));
            System.out.println("  Max: " + (usage.getMax() == -1 ? "Unlimited" : formatBytes(usage.getMax())));
            System.out.println("  Utilization: " + 
                (usage.getMax() == -1 ? "N/A" : 
                 String.format("%.2f%%", (usage.getUsed() * 100.0) / usage.getMax())));
        }
        
        if (compressedClassSpacePool != null) {
            System.out.println("\nCompressed Class Space:");
            MemoryUsage usage = compressedClassSpacePool.getUsage();
            System.out.println("  Used: " + formatBytes(usage.getUsed()));
            System.out.println("  Committed: " + formatBytes(usage.getCommitted()));
            System.out.println("  Max: " + formatBytes(usage.getMax()));
        }
    }
    
    private static String formatMemoryUsage(MemoryUsage usage) {
        if (usage == null) return "N/A";
        
        return String.format("Used: %s, Committed: %s, Max: %s",
            formatBytes(usage.getUsed()),
            formatBytes(usage.getCommitted()),
            usage.getMax() == -1 ? "Unlimited" : formatBytes(usage.getMax()));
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
    
    private static void demonstrateClassLoading() {
        System.out.println("\n=== Class Loading Impact on Metaspace ===");
        
        // Get initial class loading stats
        long initialClassCount = ManagementFactory.getClassLoadingMXBean().getLoadedClassCount();
        long initialTotalLoaded = ManagementFactory.getClassLoadingMXBean().getTotalLoadedClassCount();
        long initialUnloaded = ManagementFactory.getClassLoadingMXBean().getUnloadedClassCount();
        
        MemoryPoolMXBean metaspacePool = findMetaspacePool();
        long initialMetaspaceUsed = metaspacePool != null ? metaspacePool.getUsage().getUsed() : 0;
        
        System.out.println("Initial state:");
        System.out.println("  Loaded classes: " + initialClassCount);
        System.out.println("  Total loaded: " + initialTotalLoaded);
        System.out.println("  Unloaded: " + initialUnloaded);
        System.out.println("  Metaspace used: " + formatBytes(initialMetaspaceUsed));
        
        // Simulate class loading (reflection-based)
        System.out.println("\nLoading classes via reflection...");
        loadClassesViaReflection();
        
        // Check stats after class loading
        long afterClassCount = ManagementFactory.getClassLoadingMXBean().getLoadedClassCount();
        long afterTotalLoaded = ManagementFactory.getClassLoadingMXBean().getTotalLoadedClassCount();
        long afterUnloaded = ManagementFactory.getClassLoadingMXBean().getUnloadedClassCount();
        long afterMetaspaceUsed = metaspacePool != null ? metaspacePool.getUsage().getUsed() : 0;
        
        System.out.println("\nAfter class loading:");
        System.out.println("  Loaded classes: " + afterClassCount + " (+" + (afterClassCount - initialClassCount) + ")");
        System.out.println("  Total loaded: " + afterTotalLoaded + " (+" + (afterTotalLoaded - initialTotalLoaded) + ")");
        System.out.println("  Unloaded: " + afterUnloaded + " (+" + (afterUnloaded - initialUnloaded) + ")");
        System.out.println("  Metaspace used: " + formatBytes(afterMetaspaceUsed) + 
                          " (+" + formatBytes(afterMetaspaceUsed - initialMetaspaceUsed) + ")");
    }
    
    private static void loadClassesViaReflection() {
        String[] classesToLoad = {
            "java.util.concurrent.ConcurrentHashMap",
            "java.util.concurrent.ThreadPoolExecutor",
            "java.util.concurrent.CompletableFuture",
            "java.time.LocalDateTime",
            "java.time.ZonedDateTime",
            "java.nio.file.Files",
            "java.nio.file.Paths",
            "java.util.stream.Collectors",
            "java.util.function.Predicate",
            "java.util.Optional"
        };
        
        for (String className : classesToLoad) {
            try {
                Class<?> clazz = Class.forName(className);
                // Access some methods to potentially trigger more class loading
                clazz.getMethods();
                clazz.getDeclaredFields();
                
            } catch (ClassNotFoundException e) {
                System.out.println("Could not load class: " + className);
            }
        }
    }
    
    private static MemoryPoolMXBean findMetaspacePool() {
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            if (pool.getName().contains("Metaspace")) {
                return pool;
            }
        }
        return null;
    }
    
    private static void testMetaspaceUsage() {
        System.out.println("\n=== Metaspace Usage Patterns ===");
        
        MemoryPoolMXBean metaspacePool = findMetaspacePool();
        if (metaspacePool == null) {
            System.out.println("Metaspace pool not found - this may indicate an older JVM");
            return;
        }
        
        // Monitor metaspace during different operations
        testMetaspaceOperation("Baseline", () -> {
            // Do nothing - baseline measurement
        });
        
        testMetaspaceOperation("String interning", () -> {
            for (int i = 0; i < 1000; i++) {
                ("dynamic_string_" + i + "_" + System.nanoTime()).intern();
            }
        });
        
        testMetaspaceOperation("Lambda expressions", () -> {
            java.util.List<String> items = java.util.Arrays.asList("a", "b", "c", "d", "e");
            for (int i = 0; i < 100; i++) {
                items.stream()
                     .filter(s -> s.length() > 0)
                     .map(s -> s.toUpperCase())
                     .collect(java.util.stream.Collectors.toList());
            }
        });
        
        testMetaspaceOperation("Proxy classes", () -> {
            for (int i = 0; i < 10; i++) {
                createProxyClass();
            }
        });
    }
    
    private static void testMetaspaceOperation(String operationName, Runnable operation) {
        MemoryPoolMXBean metaspacePool = findMetaspacePool();
        if (metaspacePool == null) return;
        
        long beforeUsed = metaspacePool.getUsage().getUsed();
        long beforeCommitted = metaspacePool.getUsage().getCommitted();
        
        System.out.println("\nTesting: " + operationName);
        operation.run();
        
        // Force GC to see if Metaspace usage changes
        System.gc();
        try {
            Thread.sleep(100); // Give GC time to run
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long afterUsed = metaspacePool.getUsage().getUsed();
        long afterCommitted = metaspacePool.getUsage().getCommitted();
        
        System.out.println("  Used change: " + formatBytes(afterUsed - beforeUsed));
        System.out.println("  Committed change: " + formatBytes(afterCommitted - beforeCommitted));
        System.out.println("  Current used: " + formatBytes(afterUsed));
        System.out.println("  Current committed: " + formatBytes(afterCommitted));
    }
    
    private static void createProxyClass() {
        try {
            java.lang.reflect.InvocationHandler handler = (proxy, method, args) -> {
                return "proxy_result";
            };
            
            Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                Thread.currentThread().getContextClassLoader(),
                new Class<?>[]{Runnable.class},
                handler
            );
            
            // Use the proxy briefly
            proxy.toString();
            
        } catch (Exception e) {
            System.out.println("Proxy creation failed: " + e.getMessage());
        }
    }
    
    private static void showMetaspaceTuning() {
        System.out.println("\n=== Metaspace Tuning Guide ===");
        
        System.out.println("1. Key Differences from PermGen:");
        System.out.println("   - Metaspace is allocated in native memory, not heap");
        System.out.println("   - No fixed size limit by default (limited by available native memory)");
        System.out.println("   - Automatic expansion and garbage collection");
        System.out.println("   - Better handling of class metadata");
        
        System.out.println("\n2. Metaspace JVM Options:");
        System.out.println("   -XX:MetaspaceSize=<size>           Initial size of metaspace");
        System.out.println("   -XX:MaxMetaspaceSize=<size>        Maximum metaspace size");
        System.out.println("   -XX:MinMetaspaceFreeRatio=<percent> Minimum free space ratio");
        System.out.println("   -XX:MaxMetaspaceFreeRatio=<percent> Maximum free space ratio");
        System.out.println("   -XX:CompressedClassSpaceSize=<size> Size of compressed class space");
        
        System.out.println("\n3. Monitoring Options:");
        System.out.println("   -XX:+PrintGCDetails                Print detailed GC information");
        System.out.println("   -XX:+TraceClassLoading              Trace class loading");
        System.out.println("   -XX:+TraceClassUnloading            Trace class unloading");
        System.out.println("   -Xlog:gc*,class*:gc.log             JDK 11 logging");
        
        System.out.println("\n4. Common Issues and Solutions:");
        System.out.println("   Issue: OutOfMemoryError: Metaspace");
        System.out.println("   Solutions:");
        System.out.println("   - Set -XX:MaxMetaspaceSize to prevent unlimited growth");
        System.out.println("   - Review class loading patterns and dynamic class generation");
        System.out.println("   - Enable class unloading: -XX:+CMSClassUnloadingEnabled (for CMS)");
        System.out.println("   - Monitor with JVisualVM or similar tools");
        
        System.out.println("\n5. Migration from PermGen:");
        System.out.println("   - Remove -XX:PermSize and -XX:MaxPermSize options");
        System.out.println("   - Replace with -XX:MetaspaceSize and -XX:MaxMetaspaceSize");
        System.out.println("   - Monitor native memory usage, not just heap");
        System.out.println("   - Test applications with heavy class loading");
        
        System.out.println("\n6. Best Practices:");
        System.out.println("   - Set MaxMetaspaceSize in production to prevent runaway growth");
        System.out.println("   - Monitor metaspace usage patterns during load testing");
        System.out.println("   - Be aware that metaspace is limited by available native memory");
        System.out.println("   - Consider the impact of frameworks that generate classes dynamically");
    }
}