package com.migration.java8.gc;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryUsage;

/**
 * BREAKING CHANGE TYPE: Architectural
 * 
 * JAVA 8 BEHAVIOR: Different memory layout with PermGen, different object header sizes
 * JDK 11 BEHAVIOR: Metaspace, compressed OOPs by default, different memory alignment
 * 
 * ERROR TYPE: Performance difference
 * ERROR MESSAGE: Different memory usage patterns and object layout
 * 
 * MIGRATION FIX: Review memory sizing, monitor memory usage patterns, adjust heap settings
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example58_MemoryLayoutChanges {
    
    public static void main(String[] args) {
        analyzeMemoryLayout();
        demonstrateObjectSizes();
        testArrayAlignment();
        showMemoryOptimizations();
    }
    
    private static void analyzeMemoryLayout() {
        System.out.println("=== Memory Layout Analysis ===");
        
        System.out.println("Key memory layout changes from Java 8 to JDK 11:");
        
        System.out.println("\n1. Heap Structure Changes:");
        System.out.println("   Java 8: Young Gen (Eden + 2 Survivors) + Old Gen + PermGen");
        System.out.println("   JDK 11: Young Gen (Eden + 2 Survivors) + Old Gen + Metaspace (native)");
        
        System.out.println("\n2. Compressed OOPs:");
        System.out.println("   Java 8: Enabled by default for heaps < 32GB");
        System.out.println("   JDK 11: Improved compressed OOPs implementation");
        
        System.out.println("\n3. Object Headers:");
        System.out.println("   Changes in object header layout and size");
        System.out.println("   Improved space efficiency in some cases");
        
        // Analyze current memory configuration
        analyzeCurrentMemoryConfig();
    }
    
    private static void analyzeCurrentMemoryConfig() {
        System.out.println("\n=== Current Memory Configuration ===");
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        
        // Heap memory analysis
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        System.out.println("Heap Memory:");
        System.out.println("  Used: " + formatBytes(heapUsage.getUsed()));
        System.out.println("  Committed: " + formatBytes(heapUsage.getCommitted()));
        System.out.println("  Max: " + formatBytes(heapUsage.getMax()));
        System.out.println("  Initial: " + formatBytes(heapUsage.getInit()));
        
        // Non-heap memory analysis (includes Metaspace)
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        System.out.println("\nNon-Heap Memory (includes Metaspace):");
        System.out.println("  Used: " + formatBytes(nonHeapUsage.getUsed()));
        System.out.println("  Committed: " + formatBytes(nonHeapUsage.getCommitted()));
        System.out.println("  Max: " + (nonHeapUsage.getMax() == -1 ? "Unlimited" : formatBytes(nonHeapUsage.getMax())));
        
        // Memory pool details
        System.out.println("\nMemory Pool Details:");
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            MemoryUsage usage = pool.getUsage();
            if (usage != null) {
                System.out.println("  " + pool.getName() + ":");
                System.out.println("    Type: " + pool.getType());
                System.out.println("    Used: " + formatBytes(usage.getUsed()));
                System.out.println("    Committed: " + formatBytes(usage.getCommitted()));
                System.out.println("    Max: " + (usage.getMax() == -1 ? "Unlimited" : formatBytes(usage.getMax())));
            }
        }
        
        // Try to detect compressed OOPs
        detectCompressedOOPs();
    }
    
    private static void detectCompressedOOPs() {
        System.out.println("\n=== Compressed OOPs Detection ===");
        
        // Check system properties for OOPs information
        String[] oopsProperties = {
            "java.vm.info",
            "java.vm.name",
            "java.vm.version"
        };
        
        System.out.println("JVM Information:");
        for (String prop : oopsProperties) {
            String value = System.getProperty(prop);
            System.out.println("  " + prop + ": " + value);
        }
        
        // Estimate if compressed OOPs are likely enabled
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long maxHeap = memoryBean.getHeapMemoryUsage().getMax();
        
        System.out.println("\nCompressed OOPs Analysis:");
        System.out.println("  Max heap size: " + formatBytes(maxHeap));
        
        if (maxHeap > 0 && maxHeap < 32L * 1024 * 1024 * 1024) { // 32GB
            System.out.println("  Compressed OOPs: Likely ENABLED (heap < 32GB)");
            System.out.println("  Object references: 4 bytes (compressed)");
        } else if (maxHeap >= 32L * 1024 * 1024 * 1024) {
            System.out.println("  Compressed OOPs: Likely DISABLED (heap >= 32GB)");
            System.out.println("  Object references: 8 bytes (uncompressed)");
        } else {
            System.out.println("  Compressed OOPs: Status unclear");
        }
        
        // Platform architecture impact
        String osArch = System.getProperty("os.arch");
        System.out.println("  Platform: " + osArch);
        if (osArch.contains("64")) {
            System.out.println("  64-bit platform: Compressed OOPs beneficial");
        }
    }
    
    private static void demonstrateObjectSizes() {
        System.out.println("\n=== Object Size Demonstration ===");
        
        System.out.println("Theoretical object sizes (may vary by JVM):");
        
        // Object header sizes
        System.out.println("\nObject Headers:");
        System.out.println("  64-bit JVM with compressed OOPs:");
        System.out.println("    - Object header: 12 bytes");
        System.out.println("    - Array header: 16 bytes");
        System.out.println("  64-bit JVM without compressed OOPs:");
        System.out.println("    - Object header: 16 bytes");
        System.out.println("    - Array header: 24 bytes");
        
        // Reference sizes
        System.out.println("\nReference Sizes:");
        System.out.println("  Compressed OOPs: 4 bytes per reference");
        System.out.println("  Uncompressed OOPs: 8 bytes per reference");
        
        // Demonstrate with actual objects
        demonstrateObjectMemoryUsage();
    }
    
    private static void demonstrateObjectMemoryUsage() {
        System.out.println("\n=== Object Memory Usage Test ===");
        
        Runtime runtime = Runtime.getRuntime();
        
        // Test 1: Empty objects
        System.gc();
        long before1 = runtime.totalMemory() - runtime.freeMemory();
        
        Object[] emptyObjects = new Object[10000];
        for (int i = 0; i < emptyObjects.length; i++) {
            emptyObjects[i] = new Object();
        }
        
        long after1 = runtime.totalMemory() - runtime.freeMemory();
        long emptyObjectMemory = after1 - before1;
        
        System.out.println("Empty objects (10,000):");
        System.out.println("  Total memory: " + formatBytes(emptyObjectMemory));
        System.out.println("  Per object: " + formatBytes(emptyObjectMemory / emptyObjects.length));
        
        // Test 2: Objects with fields
        System.gc();
        long before2 = runtime.totalMemory() - runtime.freeMemory();
        
        SimpleObject[] simpleObjects = new SimpleObject[10000];
        for (int i = 0; i < simpleObjects.length; i++) {
            simpleObjects[i] = new SimpleObject(i, "string_" + i);
        }
        
        long after2 = runtime.totalMemory() - runtime.freeMemory();
        long simpleObjectMemory = after2 - before2;
        
        System.out.println("\nSimple objects with fields (10,000):");
        System.out.println("  Total memory: " + formatBytes(simpleObjectMemory));
        System.out.println("  Per object: " + formatBytes(simpleObjectMemory / simpleObjects.length));
        
        // Test 3: Arrays
        testArrayMemoryUsage();
        
        // Keep references to prevent GC
        if (emptyObjects.length > 0 && simpleObjects.length > 0) {
            System.out.println("\nObject creation completed successfully");
        }
    }
    
    private static class SimpleObject {
        private final int id;
        private final String name;
        
        public SimpleObject(int id, String name) {
            this.id = id;
            this.name = name;
        }
        
        public int getId() { return id; }
        public String getName() { return name; }
    }
    
    private static void testArrayMemoryUsage() {
        System.out.println("\n=== Array Memory Usage ===");
        
        Runtime runtime = Runtime.getRuntime();
        
        // Test different array types
        testArrayType("int[]", () -> new int[1000]);
        testArrayType("long[]", () -> new long[1000]);
        testArrayType("Object[]", () -> new Object[1000]);
        testArrayType("String[]", () -> new String[1000]);
    }
    
    private static void testArrayType(String typeName, java.util.function.Supplier<Object> arraySupplier) {
        Runtime runtime = Runtime.getRuntime();
        System.gc();
        
        long before = runtime.totalMemory() - runtime.freeMemory();
        
        Object[] arrays = new Object[100];
        for (int i = 0; i < arrays.length; i++) {
            arrays[i] = arraySupplier.get();
        }
        
        long after = runtime.totalMemory() - runtime.freeMemory();
        long arrayMemory = after - before;
        
        System.out.println(typeName + " (100 arrays of 1000 elements):");
        System.out.println("  Total memory: " + formatBytes(arrayMemory));
        System.out.println("  Per array: " + formatBytes(arrayMemory / arrays.length));
        
        // Keep reference
        if (arrays.length > 0) {
            // Processing completed
        }
    }
    
    private static void testArrayAlignment() {
        System.out.println("\n=== Array Alignment and Padding ===");
        
        System.out.println("Array alignment considerations:");
        System.out.println("  • Arrays are aligned to 8-byte boundaries");
        System.out.println("  • Object fields may have padding for alignment");
        System.out.println("  • Field reordering may occur for optimal layout");
        
        // Demonstrate potential padding issues
        demonstratePaddingEffects();
    }
    
    private static void demonstratePaddingEffects() {
        System.out.println("\nField ordering and padding effects:");
        
        System.out.println("\nClass with mixed field types:");
        System.out.println("  class MixedFields {");
        System.out.println("    byte b1;     // 1 byte");
        System.out.println("    long l1;     // 8 bytes (may cause padding after b1)");
        System.out.println("    byte b2;     // 1 byte");
        System.out.println("    int i1;      // 4 bytes (may cause padding after b2)");
        System.out.println("  }");
        
        System.out.println("\nOptimized field ordering:");
        System.out.println("  class OptimizedFields {");
        System.out.println("    long l1;     // 8 bytes");
        System.out.println("    int i1;      // 4 bytes");
        System.out.println("    byte b1;     // 1 byte");
        System.out.println("    byte b2;     // 1 byte");
        System.out.println("    // 2 bytes padding to align to 8-byte boundary");
        System.out.println("  }");
        
        // Test actual memory usage
        Runtime runtime = Runtime.getRuntime();
        
        System.gc();
        long before = runtime.totalMemory() - runtime.freeMemory();
        
        MixedFieldsObject[] objects = new MixedFieldsObject[10000];
        for (int i = 0; i < objects.length; i++) {
            objects[i] = new MixedFieldsObject();
        }
        
        long after = runtime.totalMemory() - runtime.freeMemory();
        long totalMemory = after - before;
        
        System.out.println("\nMixed fields object memory usage:");
        System.out.println("  10,000 objects: " + formatBytes(totalMemory));
        System.out.println("  Per object: " + formatBytes(totalMemory / objects.length));
        
        // Keep reference
        if (objects.length > 0) {
            System.out.println("Memory test completed");
        }
    }
    
    private static class MixedFieldsObject {
        byte b1 = 1;
        long l1 = 123456789L;
        byte b2 = 2;
        int i1 = 42;
    }
    
    private static void showMemoryOptimizations() {
        System.out.println("\n=== Memory Optimization Strategies ===");
        
        System.out.println("JDK 11 Memory Optimizations:");
        
        System.out.println("\n1. Compact Strings:");
        System.out.println("   • Strings use byte[] instead of char[] for Latin-1 content");
        System.out.println("   • ~50% memory savings for ASCII/Latin-1 strings");
        System.out.println("   • Controlled by -XX:+CompactStrings (default: enabled)");
        
        System.out.println("\n2. Compressed OOPs Improvements:");
        System.out.println("   • Better compressed OOP implementation");
        System.out.println("   • Wider heap size support with compressed OOPs");
        System.out.println("   • Improved performance with compression");
        
        System.out.println("\n3. Metaspace vs PermGen:");
        System.out.println("   • Metaspace allocated in native memory");
        System.out.println("   • No fixed size limit (limited by available native memory)");
        System.out.println("   • Better memory utilization for class metadata");
        
        System.out.println("\n4. G1GC Memory Layout:");
        System.out.println("   • Region-based heap layout");
        System.out.println("   • Better handling of large objects");
        System.out.println("   • Improved memory utilization");
        
        System.out.println("\nMemory Tuning Recommendations:");
        System.out.println("  • Monitor Metaspace usage: -XX:MaxMetaspaceSize");
        System.out.println("  • Consider compressed OOPs impact on heap sizing");
        System.out.println("  • Use G1GC for large heaps (>6GB)");
        System.out.println("  • Enable compact strings if not already enabled");
        System.out.println("  • Monitor memory pool usage patterns");
        
        System.out.println("\nMigration Considerations:");
        System.out.println("  • Memory usage patterns may change slightly");
        System.out.println("  • PermGen to Metaspace migration may affect sizing");
        System.out.println("  • Object layout optimizations may improve density");
        System.out.println("  • Monitor application memory usage after migration");
        System.out.println("  • Adjust heap and non-heap memory settings as needed");
        
        // Demonstrate memory monitoring
        demonstrateMemoryMonitoring();
    }
    
    private static void demonstrateMemoryMonitoring() {
        System.out.println("\n=== Memory Monitoring Example ===");
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        
        System.out.println("Current memory usage snapshot:");
        
        // Heap usage
        MemoryUsage heap = memoryBean.getHeapMemoryUsage();
        double heapUtilization = (double) heap.getUsed() / heap.getCommitted() * 100;
        System.out.println("  Heap utilization: " + String.format("%.1f%%", heapUtilization));
        System.out.println("  Heap used/committed: " + formatBytes(heap.getUsed()) + 
                          " / " + formatBytes(heap.getCommitted()));
        
        // Non-heap usage
        MemoryUsage nonHeap = memoryBean.getNonHeapMemoryUsage();
        double nonHeapUtilization = (double) nonHeap.getUsed() / nonHeap.getCommitted() * 100;
        System.out.println("  Non-heap utilization: " + String.format("%.1f%%", nonHeapUtilization));
        System.out.println("  Non-heap used/committed: " + formatBytes(nonHeap.getUsed()) + 
                          " / " + formatBytes(nonHeap.getCommitted()));
        
        // Memory monitoring commands
        System.out.println("\nMemory monitoring tools:");
        System.out.println("  • jstat -gc <pid> - GC and memory statistics");
        System.out.println("  • jmap -histo <pid> - Object histogram");
        System.out.println("  • jcmd <pid> GC.run_finalization - Memory analysis");
        System.out.println("  • -Xlog:gc*:gc.log - GC logging");
        System.out.println("  • Java Flight Recorder for detailed analysis");
    }
    
    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}