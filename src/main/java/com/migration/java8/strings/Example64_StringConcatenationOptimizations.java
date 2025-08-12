package com.migration.java8.strings;

/**
 * BREAKING CHANGE TYPE: Performance
 * 
 * JAVA 8 BEHAVIOR: String concatenation uses StringBuilder internally
 * JDK 11 BEHAVIOR: Uses invokedynamic with StringConcatFactory for better performance
 * 
 * ERROR TYPE: Performance difference
 * ERROR MESSAGE: Different performance characteristics for string concatenation
 * 
 * MIGRATION FIX: No code changes needed, but performance testing may be required
 * EFFORT LEVEL: Trivial
 */
public class Example64_StringConcatenationOptimizations {
    
    public static void main(String[] args) {
        testSimpleConcatenation();
        testComplexConcatenation();
        testLoopConcatenation();
        testPerformanceComparison();
    }
    
    private static void testSimpleConcatenation() {
        System.out.println("=== Simple Concatenation ===");
        
        String a = "Hello";
        String b = "World";
        int number = 42;
        
        // Simple concatenation - optimized differently in JDK 9+
        String result1 = a + " " + b;
        String result2 = a + " " + b + " " + number;
        String result3 = "Result: " + a + " " + b + " = " + number;
        
        System.out.println("Result 1: " + result1);
        System.out.println("Result 2: " + result2);
        System.out.println("Result 3: " + result3);
        
        // Test with null values
        String nullValue = null;
        String result4 = a + " " + nullValue + " " + b;
        System.out.println("With null: " + result4);
    }
    
    private static void testComplexConcatenation() {
        System.out.println("\n=== Complex Concatenation ===");
        
        // Complex concatenation with various types
        String name = "John";
        int age = 30;
        double salary = 50000.50;
        boolean isActive = true;
        char grade = 'A';
        
        String complex = "Employee: " + name + ", Age: " + age + 
                        ", Salary: $" + salary + ", Active: " + isActive + 
                        ", Grade: " + grade;
        
        System.out.println("Complex result: " + complex);
        
        // Concatenation in expressions
        String conditional = "Status: " + (isActive ? "Active" : "Inactive") + 
                           " (Grade " + grade + ")";
        System.out.println("Conditional: " + conditional);
        
        // Method call in concatenation
        String methodCall = "Length of name '" + name + "' is " + name.length();
        System.out.println("Method call: " + methodCall);
    }
    
    private static void testLoopConcatenation() {
        System.out.println("\n=== Loop Concatenation Performance ===");
        
        int iterations = 1000;
        
        // BAD: String concatenation in loop (creates many intermediate objects)
        long startTime = System.nanoTime();
        String badResult = "";
        for (int i = 0; i < iterations; i++) {
            badResult += "item" + i + ",";
        }
        long badTime = System.nanoTime() - startTime;
        
        // GOOD: StringBuilder
        startTime = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < iterations; i++) {
            sb.append("item").append(i).append(",");
        }
        String goodResult = sb.toString();
        long goodTime = System.nanoTime() - startTime;
        
        // Show results (truncated)
        System.out.println("Bad result length: " + badResult.length());
        System.out.println("Good result length: " + goodResult.length());
        System.out.println("Results equal: " + badResult.equals(goodResult));
        
        System.out.println("Performance (" + iterations + " iterations):");
        System.out.println("  String += : " + (badTime / 1_000_000) + " ms");
        System.out.println("  StringBuilder: " + (goodTime / 1_000_000) + " ms");
        
        if (goodTime > 0) {
            System.out.println("  StringBuilder is " + (badTime / goodTime) + "x faster");
        }
    }
    
    private static void testPerformanceComparison() {
        System.out.println("\n=== Performance Comparison ===");
        
        int iterations = 100000;
        String a = "Hello";
        String b = "World";
        int num = 42;
        
        // Test 1: Simple concatenation
        long startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            String result = a + " " + b + " " + num;
        }
        long simpleTime = System.nanoTime() - startTime;
        
        // Test 2: StringBuilder equivalent
        startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            StringBuilder sb = new StringBuilder();
            sb.append(a).append(" ").append(b).append(" ").append(num);
            String result = sb.toString();
        }
        long sbTime = System.nanoTime() - startTime;
        
        // Test 3: String.format
        startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            String result = String.format("%s %s %d", a, b, num);
        }
        long formatTime = System.nanoTime() - startTime;
        
        // Test 4: String.join (for multiple strings)
        String[] parts = {a, b, String.valueOf(num)};
        startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            String result = String.join(" ", parts);
        }
        long joinTime = System.nanoTime() - startTime;
        
        System.out.println("Performance comparison (" + iterations + " iterations):");
        System.out.println("  String concatenation (+): " + (simpleTime / 1_000_000) + " ms");
        System.out.println("  StringBuilder: " + (sbTime / 1_000_000) + " ms");
        System.out.println("  String.format: " + (formatTime / 1_000_000) + " ms");
        System.out.println("  String.join: " + (joinTime / 1_000_000) + " ms");
        
        // Show relative performance
        System.out.println("Relative to concatenation:");
        System.out.println("  StringBuilder: " + ((double) sbTime / simpleTime) + "x");
        System.out.println("  String.format: " + ((double) formatTime / simpleTime) + "x");
        System.out.println("  String.join: " + ((double) joinTime / simpleTime) + "x");
        
        // Memory usage estimation
        System.out.println("\nMemory considerations:");
        System.out.println("  String + creates intermediate objects in Java 8");
        System.out.println("  JDK 11+ uses invokedynamic for optimization");
        System.out.println("  StringBuilder gives explicit control over capacity");
        System.out.println("  String.format is flexible but slower");
        System.out.println("  String.join is efficient for arrays/collections");
    }
}