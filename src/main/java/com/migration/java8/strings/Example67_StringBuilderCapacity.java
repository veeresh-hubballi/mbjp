package com.migration.java8.strings;

/**
 * BREAKING CHANGE TYPE: Performance
 * 
 * JAVA 8 BEHAVIOR: StringBuilder capacity expansion algorithm
 * JDK 11 BEHAVIOR: Optimized capacity expansion and memory usage
 * 
 * ERROR TYPE: Performance difference
 * ERROR MESSAGE: Different memory allocation patterns
 * 
 * MIGRATION FIX: Review StringBuilder usage patterns, adjust initial capacity if needed
 * EFFORT LEVEL: Simple
 */
public class Example67_StringBuilderCapacity {
    
    public static void main(String[] args) {
        testDefaultCapacity();
        testCapacityExpansion();
        testOptimalCapacityUsage();
        testMemoryEfficiency();
    }
    
    private static void testDefaultCapacity() {
        System.out.println("=== Default StringBuilder Capacity ===");
        
        StringBuilder sb1 = new StringBuilder();
        System.out.println("Default constructor capacity: " + sb1.capacity());
        
        StringBuilder sb2 = new StringBuilder("");
        System.out.println("Empty string constructor capacity: " + sb2.capacity());
        
        StringBuilder sb3 = new StringBuilder("Hello");
        System.out.println("String constructor capacity: " + sb3.capacity());
        System.out.println("String constructor length: " + sb3.length());
        
        StringBuilder sb4 = new StringBuilder(50);
        System.out.println("Explicit capacity constructor: " + sb4.capacity());
        
        // Test initial state
        System.out.println("\nInitial state comparison:");
        System.out.println("sb1 (default): capacity=" + sb1.capacity() + ", length=" + sb1.length());
        System.out.println("sb3 (\"Hello\"): capacity=" + sb3.capacity() + ", length=" + sb3.length());
        System.out.println("sb4 (50): capacity=" + sb4.capacity() + ", length=" + sb4.length());
    }
    
    private static void testCapacityExpansion() {
        System.out.println("\n=== Capacity Expansion Behavior ===");
        
        StringBuilder sb = new StringBuilder();
        System.out.println("Starting capacity: " + sb.capacity());
        
        // Track capacity changes as we add content
        String[] expansionPhases = {
            "Initial",
            "First expansion", 
            "Second expansion",
            "Third expansion",
            "Fourth expansion"
        };
        
        int phaseIndex = 0;
        int lastCapacity = sb.capacity();
        
        for (int i = 0; i < 100; i++) {
            sb.append("ABCDEFGHIJ"); // 10 characters each iteration
            
            int currentCapacity = sb.capacity();
            if (currentCapacity != lastCapacity) {
                System.out.println("After " + (i + 1) + " iterations (" + sb.length() + " chars):");
                System.out.println("  Capacity changed: " + lastCapacity + " → " + currentCapacity);
                System.out.println("  Expansion ratio: " + ((double) currentCapacity / lastCapacity));
                System.out.println("  Phase: " + (phaseIndex < expansionPhases.length ? 
                    expansionPhases[phaseIndex] : "Expansion #" + phaseIndex));
                
                lastCapacity = currentCapacity;
                phaseIndex++;
                
                if (phaseIndex > 10) break; // Limit output
            }
        }
        
        System.out.println("Final state:");
        System.out.println("  Length: " + sb.length());
        System.out.println("  Capacity: " + sb.capacity());
        System.out.println("  Utilization: " + (sb.length() * 100.0 / sb.capacity()) + "%");
    }
    
    private static void testOptimalCapacityUsage() {
        System.out.println("\n=== Optimal Capacity Usage ===");
        
        int targetLength = 1000;
        String testData = "Test data for StringBuilder capacity analysis. ";
        int iterations = targetLength / testData.length() + 1;
        
        // Test 1: Default capacity (no pre-sizing)
        long startTime = System.nanoTime();
        StringBuilder sb1 = new StringBuilder();
        for (int i = 0; i < iterations; i++) {
            sb1.append(testData);
        }
        long time1 = System.nanoTime() - startTime;
        
        // Test 2: Pre-sized capacity
        startTime = System.nanoTime();
        StringBuilder sb2 = new StringBuilder(targetLength);
        for (int i = 0; i < iterations; i++) {
            sb2.append(testData);
        }
        long time2 = System.nanoTime() - startTime;
        
        // Test 3: Oversized capacity
        startTime = System.nanoTime();
        StringBuilder sb3 = new StringBuilder(targetLength * 2);
        for (int i = 0; i < iterations; i++) {
            sb3.append(testData);
        }
        long time3 = System.nanoTime() - startTime;
        
        System.out.println("Performance comparison (" + iterations + " iterations):");
        System.out.println("Default capacity:");
        System.out.println("  Time: " + (time1 / 1_000_000) + " ms");
        System.out.println("  Final capacity: " + sb1.capacity());
        System.out.println("  Final length: " + sb1.length());
        System.out.println("  Utilization: " + (sb1.length() * 100.0 / sb1.capacity()) + "%");
        
        System.out.println("Pre-sized capacity:");
        System.out.println("  Time: " + (time2 / 1_000_000) + " ms");
        System.out.println("  Final capacity: " + sb2.capacity());
        System.out.println("  Final length: " + sb2.length());
        System.out.println("  Utilization: " + (sb2.length() * 100.0 / sb2.capacity()) + "%");
        
        System.out.println("Oversized capacity:");
        System.out.println("  Time: " + (time3 / 1_000_000) + " ms");
        System.out.println("  Final capacity: " + sb3.capacity());
        System.out.println("  Final length: " + sb3.length());
        System.out.println("  Utilization: " + (sb3.length() * 100.0 / sb3.capacity()) + "%");
        
        System.out.println("Performance improvement with pre-sizing: " + 
            ((double) time1 / time2) + "x");
    }
    
    private static void testMemoryEfficiency() {
        System.out.println("\n=== Memory Efficiency Analysis ===");
        
        // Test different approaches to building large strings
        testStringBuildingApproach("StringBuilder (default)", () -> {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 1000; i++) {
                sb.append("item_").append(i).append(",");
            }
            return sb.toString();
        });
        
        testStringBuildingApproach("StringBuilder (pre-sized)", () -> {
            StringBuilder sb = new StringBuilder(10000); // Estimate capacity
            for (int i = 0; i < 1000; i++) {
                sb.append("item_").append(i).append(",");
            }
            return sb.toString();
        });
        
        testStringBuildingApproach("String concatenation", () -> {
            String result = "";
            for (int i = 0; i < 1000; i++) {
                result += "item_" + i + ",";
            }
            return result;
        });
        
        // Test trimToSize functionality
        System.out.println("\nTesting trimToSize functionality:");
        StringBuilder sb = new StringBuilder(1000);
        sb.append("Small content");
        
        System.out.println("Before trimToSize:");
        System.out.println("  Capacity: " + sb.capacity());
        System.out.println("  Length: " + sb.length());
        System.out.println("  Waste: " + (sb.capacity() - sb.length()) + " chars");
        
        sb.trimToSize();
        
        System.out.println("After trimToSize:");
        System.out.println("  Capacity: " + sb.capacity());
        System.out.println("  Length: " + sb.length());
        System.out.println("  Waste: " + (sb.capacity() - sb.length()) + " chars");
        
        // Show best practices
        System.out.println("\nBest practices for StringBuilder capacity:");
        System.out.println("1. Pre-size when you know approximate final length");
        System.out.println("2. Use trimToSize() if keeping StringBuilder for long periods");
        System.out.println("3. Consider StringJoiner for delimiter-separated values");
        System.out.println("4. Monitor capacity utilization in performance-critical code");
    }
    
    @FunctionalInterface
    interface StringBuildingTask {
        String execute();
    }
    
    private static void testStringBuildingApproach(String name, StringBuildingTask task) {
        // Warm up
        for (int i = 0; i < 10; i++) {
            task.execute();
        }
        
        // Measure
        long startTime = System.nanoTime();
        String result = task.execute();
        long endTime = System.nanoTime();
        
        long duration = endTime - startTime;
        System.out.println(name + ":");
        System.out.println("  Time: " + (duration / 1_000_000) + " ms");
        System.out.println("  Result length: " + result.length());
        System.out.println("  Time per character: " + (duration / result.length()) + " ns");
    }
}