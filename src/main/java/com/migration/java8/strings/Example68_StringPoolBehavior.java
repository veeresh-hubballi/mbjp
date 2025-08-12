package com.migration.java8.strings;

/**
 * BREAKING CHANGE TYPE: Performance
 * 
 * JAVA 8 BEHAVIOR: String pool implementation and GC behavior
 * JDK 11 BEHAVIOR: Optimized string pool with different memory characteristics
 * 
 * ERROR TYPE: Performance difference
 * ERROR MESSAGE: Different string interning and memory usage patterns
 * 
 * MIGRATION FIX: Review string interning usage, monitor memory consumption
 * EFFORT LEVEL: Simple
 */
public class Example68_StringPoolBehavior {
    
    public static void main(String[] args) {
        testStringInterning();
        testLiteralPooling();
        testInternPerformance();
        testMemoryUsage();
    }
    
    private static void testStringInterning() {
        System.out.println("=== String Interning Test ===");
        
        // Literal strings are automatically interned
        String literal1 = "Hello World";
        String literal2 = "Hello World";
        
        System.out.println("String literals:");
        System.out.println("  literal1 == literal2: " + (literal1 == literal2));
        System.out.println("  Same object reference: " + (System.identityHashCode(literal1) == System.identityHashCode(literal2)));
        
        // Constructed strings are not automatically interned
        String constructed1 = new String("Hello World");
        String constructed2 = new String("Hello World");
        
        System.out.println("\nConstructed strings:");
        System.out.println("  constructed1 == constructed2: " + (constructed1 == constructed2));
        System.out.println("  constructed1.equals(constructed2): " + constructed1.equals(constructed2));
        System.out.println("  Same object reference: " + (System.identityHashCode(constructed1) == System.identityHashCode(constructed2)));
        
        // Manual interning
        String interned1 = constructed1.intern();
        String interned2 = constructed2.intern();
        
        System.out.println("\nManually interned strings:");
        System.out.println("  interned1 == interned2: " + (interned1 == interned2));
        System.out.println("  interned1 == literal1: " + (interned1 == literal1));
        System.out.println("  Same object reference: " + (System.identityHashCode(interned1) == System.identityHashCode(interned2)));
        
        // Test with concatenation
        String concat = "Hello" + " " + "World";
        System.out.println("\nConcatenated compile-time constant:");
        System.out.println("  concat == literal1: " + (concat == literal1));
        
        String runtimeConcat = "Hello" + " " + new String("World");
        System.out.println("Runtime concatenation:");
        System.out.println("  runtimeConcat == literal1: " + (runtimeConcat == literal1));
        System.out.println("  runtimeConcat.intern() == literal1: " + (runtimeConcat.intern() == literal1));
    }
    
    private static void testLiteralPooling() {
        System.out.println("\n=== Literal Pooling Behavior ===");
        
        // Test various literal scenarios
        String[] literals = {
            "test",
            "test" + "",
            "test" + "ing",
            new String("test").intern(),
            StringBuilder.class.getName().substring(0, 4) // Should not be pooled
        };
        
        String reference = "test";
        
        for (int i = 0; i < literals.length; i++) {
            String literal = literals[i];
            boolean sameReference = (literal == reference);
            boolean sameValue = literal.equals(reference);
            
            System.out.println("Literal " + i + ": '" + literal + "'");
            System.out.println("  Same reference as 'test': " + sameReference);
            System.out.println("  Same value as 'test': " + sameValue);
            System.out.println("  Identity hash: " + System.identityHashCode(literal));
            
            if (i == 4) {
                System.out.println("  (Runtime-computed string, not pooled)");
            }
        }
        
        System.out.println("Reference 'test' identity hash: " + System.identityHashCode(reference));
    }
    
    private static void testInternPerformance() {
        System.out.println("\n=== Intern Performance Test ===");
        
        int iterations = 10000;
        String baseString = "Performance test string #";
        
        // Test 1: Creating unique strings without interning
        long startTime = System.nanoTime();
        String[] uniqueStrings = new String[iterations];
        for (int i = 0; i < iterations; i++) {
            uniqueStrings[i] = baseString + i;
        }
        long time1 = System.nanoTime() - startTime;
        
        // Test 2: Creating and interning unique strings
        startTime = System.nanoTime();
        String[] internedStrings = new String[iterations];
        for (int i = 0; i < iterations; i++) {
            internedStrings[i] = (baseString + i).intern();
        }
        long time2 = System.nanoTime() - startTime;
        
        // Test 3: Creating duplicate strings without interning
        startTime = System.nanoTime();
        String[] duplicateStrings = new String[iterations];
        for (int i = 0; i < iterations; i++) {
            duplicateStrings[i] = new String(baseString + (i % 100)); // Only 100 unique values
        }
        long time3 = System.nanoTime() - startTime;
        
        // Test 4: Creating and interning duplicate strings  
        startTime = System.nanoTime();
        String[] internedDuplicates = new String[iterations];
        for (int i = 0; i < iterations; i++) {
            internedDuplicates[i] = (new String(baseString + (i % 100))).intern();
        }
        long time4 = System.nanoTime() - startTime;
        
        System.out.println("Performance comparison (" + iterations + " iterations):");
        System.out.println("Unique strings (no intern): " + (time1 / 1_000_000) + " ms");
        System.out.println("Unique strings (with intern): " + (time2 / 1_000_000) + " ms");
        System.out.println("Duplicate strings (no intern): " + (time3 / 1_000_000) + " ms");
        System.out.println("Duplicate strings (with intern): " + (time4 / 1_000_000) + " ms");
        
        System.out.println("\nIntern overhead:");
        System.out.println("Unique strings: " + ((double) time2 / time1) + "x slower");
        System.out.println("Duplicate strings: " + ((double) time4 / time3) + "x slower");
        
        // Test reference equality for duplicates
        int equalReferences = 0;
        for (int i = 0; i < iterations - 1; i++) {
            if (internedDuplicates[i] == internedDuplicates[i + 1]) {
                equalReferences++;
            }
        }
        System.out.println("Interned duplicates with same reference: " + equalReferences + "/" + (iterations - 1));
    }
    
    private static void testMemoryUsage() {
        System.out.println("\n=== Memory Usage Analysis ===");
        
        // This is a conceptual test - actual memory measurement would require JVM tools
        System.out.println("Memory usage concepts:");
        
        System.out.println("\n1. String literals:");
        System.out.println("   - Stored in string pool (heap in JDK 8+)");
        System.out.println("   - Shared across all references");
        System.out.println("   - Memory efficient for duplicate strings");
        
        System.out.println("\n2. Constructed strings:");
        System.out.println("   - Created in heap memory");
        System.out.println("   - Each instance uses separate memory");
        System.out.println("   - Not automatically deduplicated");
        
        System.out.println("\n3. Interned strings:");
        System.out.println("   - Moved/referenced in string pool");
        System.out.println("   - Can reduce memory for duplicates");
        System.out.println("   - Pool cleanup depends on GC implementation");
        
        // Demonstrate potential memory savings
        demonstrateMemorySavings();
        
        System.out.println("\n4. Best practices:");
        System.out.println("   - Don't intern strings unless you have many duplicates");
        System.out.println("   - Monitor string pool size in production");
        System.out.println("   - Consider alternatives like enums for fixed string sets");
        System.out.println("   - Be aware of memory leaks with long-lived interned strings");
    }
    
    private static void demonstrateMemorySavings() {
        System.out.println("\nMemory savings demonstration:");
        
        // Scenario: Processing many duplicate string values
        String[] duplicateValues = {"ACTIVE", "INACTIVE", "PENDING", "CANCELLED"};
        int recordCount = 1000;
        
        // Without interning - each record creates new strings
        String[] statusesWithoutIntern = new String[recordCount];
        for (int i = 0; i < recordCount; i++) {
            statusesWithoutIntern[i] = new String(duplicateValues[i % duplicateValues.length]);
        }
        
        // With interning - strings are shared
        String[] statusesWithIntern = new String[recordCount];
        for (int i = 0; i < recordCount; i++) {
            statusesWithIntern[i] = (new String(duplicateValues[i % duplicateValues.length])).intern();
        }
        
        // Count unique object references
        int uniqueWithoutIntern = countUniqueReferences(statusesWithoutIntern);
        int uniqueWithIntern = countUniqueReferences(statusesWithIntern);
        
        System.out.println("Records: " + recordCount + ", Unique values: " + duplicateValues.length);
        System.out.println("Without intern - unique objects: " + uniqueWithoutIntern);
        System.out.println("With intern - unique objects: " + uniqueWithIntern);
        System.out.println("Memory savings: " + ((recordCount - uniqueWithIntern) * 100.0 / recordCount) + "%");
    }
    
    private static int countUniqueReferences(String[] strings) {
        java.util.Set<Integer> identityHashes = new java.util.HashSet<>();
        for (String s : strings) {
            identityHashes.add(System.identityHashCode(s));
        }
        return identityHashes.size();
    }
}