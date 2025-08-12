package com.migration.java8.gc;

import java.lang.reflect.Field;

/**
 * BREAKING CHANGE TYPE: Performance
 * 
 * JAVA 8 BEHAVIOR: Strings stored as char[] arrays (2 bytes per character)
 * JDK 11 BEHAVIOR: Compact Strings with byte[] + coder (1 byte for Latin-1, 2 bytes for UTF-16)
 * 
 * ERROR TYPE: Performance difference
 * ERROR MESSAGE: Different memory usage patterns and GC behavior due to compact strings
 * 
 * MIGRATION FIX: Monitor memory usage, consider string content patterns, adjust heap sizing if needed
 * EFFORT LEVEL: Simple
 */
public class Example53_CompactStringsMemoryImpact {
    
    public static void main(String[] args) {
        testCompactStringFeature();
        measureMemoryImpact();
        testStringInternals();
        demonstrateGCImpact();
    }
    
    private static void testCompactStringFeature() {
        System.out.println("=== Compact Strings Feature Test ===");
        
        // Check if compact strings are enabled
        boolean compactStringsEnabled = isCompactStringsEnabled();
        System.out.println("Compact Strings enabled: " + compactStringsEnabled);
        
        // Test different string types
        String[] testStrings = {
            "Hello",                    // ASCII/Latin-1 characters
            "Café",                     // Latin-1 with accented character
            "こんにちは",                  // Japanese (requires UTF-16)
            "Здравствуй",              // Cyrillic
            "🌍🚀💻",                   // Emojis (require UTF-16)
            "Mixed: Hello こんにちは",    // Mixed ASCII and Unicode
            ""                         // Empty string
        };
        
        for (String str : testStrings) {
            analyzeStringStorage(str);
        }
    }
    
    private static boolean isCompactStringsEnabled() {
        try {
            // Try to get the COMPACT_STRINGS field from String class
            Field compactStringsField = String.class.getDeclaredField("COMPACT_STRINGS");
            compactStringsField.setAccessible(true);
            return compactStringsField.getBoolean(null);
        } catch (Exception e) {
            // If field doesn't exist, compact strings might not be available
            // or we're on an older JVM
            return false;
        }
    }
    
    private static void analyzeStringStorage(String str) {
        System.out.println("\nAnalyzing string: \"" + str + "\"");
        System.out.println("  Length: " + str.length() + " characters");
        
        try {
            // Try to access internal fields (this may not work on newer JVMs due to module restrictions)
            Field valueField = String.class.getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(str);
            
            if (value instanceof byte[]) {
                byte[] bytes = (byte[]) value;
                System.out.println("  Storage: byte[] with " + bytes.length + " bytes");
                
                // Try to get coder field
                try {
                    Field coderField = String.class.getDeclaredField("coder");
                    coderField.setAccessible(true);
                    byte coder = coderField.getByte(str);
                    System.out.println("  Coder: " + coder + " (" + (coder == 0 ? "LATIN-1" : "UTF-16") + ")");
                    
                    if (coder == 0) {
                        System.out.println("  Memory efficiency: ~50% savings (1 byte per char vs 2)");
                    } else {
                        System.out.println("  Memory efficiency: Standard (2 bytes per char)");
                    }
                } catch (Exception e) {
                    System.out.println("  Coder: Not accessible (" + e.getMessage() + ")");
                }
                
            } else if (value instanceof char[]) {
                char[] chars = (char[]) value;
                System.out.println("  Storage: char[] with " + chars.length + " characters");
                System.out.println("  Memory usage: " + (chars.length * 2) + " bytes (pre-compact strings)");
            } else {
                System.out.println("  Storage: " + value.getClass().getSimpleName());
            }
            
        } catch (Exception e) {
            System.out.println("  Internal structure not accessible: " + e.getMessage());
            System.out.println("  This is expected on JDK 17+ with strong encapsulation");
        }
        
        // Alternative approach - estimate memory usage
        estimateStringMemoryUsage(str);
    }
    
    private static void estimateStringMemoryUsage(String str) {
        // Rough estimation of string memory usage
        int baseObjectOverhead = 16; // Object header in 64-bit JVM with compressed OOPs
        int lengthField = 4;         // int length field
        int coderField = 1;          // byte coder field (in compact strings)
        int valueReference = 4;      // reference to value array (compressed OOP)
        int arrayOverhead = 16;      // Array object overhead
        
        boolean isLatin1Compatible = str.chars().allMatch(c -> c <= 255);
        int contentBytes = isLatin1Compatible ? str.length() : str.length() * 2;
        
        int estimatedSize = baseObjectOverhead + lengthField + coderField + valueReference + 
                           arrayOverhead + contentBytes;
        
        System.out.println("  Estimated memory: " + estimatedSize + " bytes");
        System.out.println("  Latin-1 compatible: " + isLatin1Compatible);
    }
    
    private static void measureMemoryImpact() {
        System.out.println("\n=== Memory Impact Measurement ===");
        
        // Test memory usage with different string types
        measureStringSetMemory("ASCII strings", generateAsciiStrings(10000));
        measureStringSetMemory("Unicode strings", generateUnicodeStrings(10000));
        measureStringSetMemory("Mixed strings", generateMixedStrings(10000));
    }
    
    private static String[] generateAsciiStrings(int count) {
        String[] strings = new String[count];
        for (int i = 0; i < count; i++) {
            strings[i] = "String_" + i + "_test";
        }
        return strings;
    }
    
    private static String[] generateUnicodeStrings(int count) {
        String[] strings = new String[count];
        String[] prefixes = {"こんにちは", "Здравствуй", "🌍", "café"};
        
        for (int i = 0; i < count; i++) {
            strings[i] = prefixes[i % prefixes.length] + "_" + i;
        }
        return strings;
    }
    
    private static String[] generateMixedStrings(int count) {
        String[] strings = new String[count];
        for (int i = 0; i < count; i++) {
            if (i % 2 == 0) {
                strings[i] = "ASCII_" + i;
            } else {
                strings[i] = "Unicode_" + i + "_こんにちは";
            }
        }
        return strings;
    }
    
    private static void measureStringSetMemory(String description, String[] strings) {
        System.out.println("\nMeasuring: " + description);
        
        Runtime runtime = Runtime.getRuntime();
        System.gc(); // Suggest garbage collection
        
        try {
            Thread.sleep(100); // Give GC time to run
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long beforeMemory = runtime.totalMemory() - runtime.freeMemory();
        
        // Keep reference to prevent GC
        Object reference = strings;
        
        long afterMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = afterMemory - beforeMemory;
        
        System.out.println("  String count: " + strings.length);
        System.out.println("  Memory used: " + formatBytes(memoryUsed));
        System.out.println("  Average per string: " + formatBytes(memoryUsed / strings.length));
        
        // Calculate character statistics
        int totalChars = 0;
        int latin1Compatible = 0;
        
        for (String str : strings) {
            totalChars += str.length();
            if (str.chars().allMatch(c -> c <= 255)) {
                latin1Compatible++;
            }
        }
        
        System.out.println("  Total characters: " + totalChars);
        System.out.println("  Latin-1 compatible strings: " + latin1Compatible + "/" + strings.length + 
                          " (" + (latin1Compatible * 100 / strings.length) + "%)");
        
        // Keep reference alive to prevent premature GC
        if (reference.hashCode() == 0) {
            System.out.println("Unlikely");
        }
    }
    
    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }
    
    private static void testStringInternals() {
        System.out.println("\n=== String Internals Comparison ===");
        
        // Compare behavior between different JVM versions
        System.out.println("String internal representation changes:");
        System.out.println("  Java 8: String uses char[] internally");
        System.out.println("  JDK 9+: String uses byte[] + coder for compact strings");
        
        // Test string concatenation performance
        testStringConcatenationPerformance();
        
        // Test substring behavior
        testSubstringBehavior();
    }
    
    private static void testStringConcatenationPerformance() {
        System.out.println("\nString concatenation performance:");
        
        int iterations = 10000;
        
        // Test ASCII concatenation
        long startTime = System.nanoTime();
        String result1 = "";
        for (int i = 0; i < iterations; i++) {
            result1 += "a";
        }
        long asciiTime = System.nanoTime() - startTime;
        
        // Test Unicode concatenation  
        startTime = System.nanoTime();
        String result2 = "";
        for (int i = 0; i < iterations; i++) {
            result2 += "こ";
        }
        long unicodeTime = System.nanoTime() - startTime;
        
        System.out.println("  ASCII concatenation: " + (asciiTime / 1_000_000) + " ms");
        System.out.println("  Unicode concatenation: " + (unicodeTime / 1_000_000) + " ms");
        System.out.println("  Performance ratio: " + String.format("%.2f", (double) unicodeTime / asciiTime));
        
        // Prevent optimization
        if (result1.length() > 0 && result2.length() > 0) {
            System.out.println("  Results created successfully");
        }
    }
    
    private static void testSubstringBehavior() {
        System.out.println("\nSubstring behavior:");
        
        String original = "Hello World! This is a test string with some content.";
        String substring = original.substring(6, 12); // "World!"
        
        System.out.println("  Original: \"" + original + "\" (length: " + original.length() + ")");
        System.out.println("  Substring: \"" + substring + "\" (length: " + substring.length() + ")");
        
        // In modern JVMs, substring creates a new string (copy) rather than sharing the char array
        System.out.println("  Modern behavior: Substring creates independent copy");
        System.out.println("  Memory impact: Each substring uses its own storage");
    }
    
    private static void demonstrateGCImpact() {
        System.out.println("\n=== GC Impact of Compact Strings ===");
        
        System.out.println("Compact Strings impact on Garbage Collection:");
        
        System.out.println("\n1. Positive impacts:");
        System.out.println("   - Reduced memory usage for Latin-1 strings (50% savings)");
        System.out.println("   - Fewer GC cycles due to lower memory pressure");
        System.out.println("   - Better cache locality for string operations");
        System.out.println("   - Reduced heap fragmentation");
        
        System.out.println("\n2. Potential concerns:");
        System.out.println("   - Mixed workloads may not see significant benefits");
        System.out.println("   - String operations may have slight CPU overhead for coder checks");
        System.out.println("   - Applications with mostly Unicode strings see minimal benefit");
        
        System.out.println("\n3. Monitoring recommendations:");
        System.out.println("   - Monitor heap usage patterns after migration");
        System.out.println("   - Use -XX:+PrintStringDeduplicationStatistics (with G1GC)");
        System.out.println("   - Analyze string content characteristics in your application");
        System.out.println("   - Consider -XX:-CompactStrings to disable if problematic");
        
        System.out.println("\n4. Tuning options:");
        System.out.println("   -XX:+CompactStrings     (default in JDK 9+)");
        System.out.println("   -XX:-CompactStrings     (disable compact strings)");
        System.out.println("   -XX:+UseStringDeduplication (G1GC string deduplication)");
        
        // Demonstrate the feature with a realistic test
        demonstrateMemorySavings();
    }
    
    private static void demonstrateMemorySavings() {
        System.out.println("\n=== Memory Savings Demonstration ===");
        
        Runtime runtime = Runtime.getRuntime();
        
        // Test 1: Many Latin-1 strings
        System.gc();
        long beforeLatin1 = runtime.totalMemory() - runtime.freeMemory();
        
        String[] latin1Strings = new String[50000];
        for (int i = 0; i < latin1Strings.length; i++) {
            latin1Strings[i] = "Item_" + i + "_data";
        }
        
        long afterLatin1 = runtime.totalMemory() - runtime.freeMemory();
        long latin1Memory = afterLatin1 - beforeLatin1;
        
        // Test 2: Many Unicode strings
        System.gc();
        long beforeUnicode = runtime.totalMemory() - runtime.freeMemory();
        
        String[] unicodeStrings = new String[50000];
        for (int i = 0; i < unicodeStrings.length; i++) {
            unicodeStrings[i] = "アイテム_" + i + "_データ";
        }
        
        long afterUnicode = runtime.totalMemory() - runtime.freeMemory();
        long unicodeMemory = afterUnicode - beforeUnicode;
        
        System.out.println("Memory usage comparison:");
        System.out.println("  Latin-1 strings (50k): " + formatBytes(latin1Memory));
        System.out.println("  Unicode strings (50k): " + formatBytes(unicodeMemory));
        System.out.println("  Memory ratio: " + String.format("%.2f", (double) unicodeMemory / latin1Memory));
        
        if (unicodeMemory > latin1Memory) {
            long savings = unicodeMemory - latin1Memory;
            System.out.println("  Compact strings potential savings: " + formatBytes(savings));
        }
        
        // Keep references to prevent GC
        if (latin1Strings.length > 0 && unicodeStrings.length > 0) {
            System.out.println("  Test completed successfully");
        }
    }
}