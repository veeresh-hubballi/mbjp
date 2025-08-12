package com.migration.java8.reflection;

import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * BREAKING CHANGE TYPE: Performance
 * 
 * JAVA 8 BEHAVIOR: Reflection performance characteristics
 * JDK 11 BEHAVIOR: Module system overhead affects reflection performance
 * 
 * ERROR TYPE: Performance degradation
 * ERROR MESSAGE: Slower reflection operations due to module access checks
 * 
 * MIGRATION FIX: Cache reflection objects, use MethodHandles, or avoid reflection
 * EFFORT LEVEL: Moderate  
 */
public class Example40_ReflectionPerformance {
    
    private static final int ITERATIONS = 1000000;
    
    private static class TestClass {
        private String field = "test";
        
        public String getField() {
            return field;
        }
        
        public void setField(String field) {
            this.field = field;
        }
    }
    
    public static void main(String[] args) {
        warmup();
        testMethodInvocationPerformance();
        testFieldAccessPerformance();
        testClassLookupPerformance();
    }
    
    private static void warmup() {
        // JVM warmup
        for (int i = 0; i < 10000; i++) {
            new TestClass().getField();
        }
    }
    
    private static void testMethodInvocationPerformance() {
        System.out.println("=== Method Invocation Performance ===");
        
        TestClass instance = new TestClass();
        
        // Direct method call
        long startTime = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            instance.getField();
        }
        long directTime = System.nanoTime() - startTime;
        
        // Reflection method call - uncached
        try {
            startTime = System.nanoTime();
            for (int i = 0; i < ITERATIONS; i++) {
                Method method = TestClass.class.getMethod("getField");
                method.invoke(instance);
            }
            long uncachedReflectionTime = System.nanoTime() - startTime;
            
            // Reflection method call - cached
            Method cachedMethod = TestClass.class.getMethod("getField");
            startTime = System.nanoTime();
            for (int i = 0; i < ITERATIONS; i++) {
                cachedMethod.invoke(instance);
            }
            long cachedReflectionTime = System.nanoTime() - startTime;
            
            System.out.println("Direct call time: " + (directTime / 1_000_000) + " ms");
            System.out.println("Uncached reflection time: " + (uncachedReflectionTime / 1_000_000) + " ms");
            System.out.println("Cached reflection time: " + (cachedReflectionTime / 1_000_000) + " ms");
            System.out.println("Uncached reflection overhead: " + (uncachedReflectionTime / directTime) + "x");
            System.out.println("Cached reflection overhead: " + (cachedReflectionTime / directTime) + "x");
            
        } catch (Exception e) {
            System.out.println("Reflection performance test failed: " + e.getMessage());
        }
    }
    
    private static void testFieldAccessPerformance() {
        System.out.println("\n=== Field Access Performance ===");
        
        TestClass instance = new TestClass();
        
        // Direct field access via getter
        long startTime = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            instance.getField();
        }
        long directTime = System.nanoTime() - startTime;
        
        // Reflection field access
        try {
            Field field = TestClass.class.getDeclaredField("field");
            field.setAccessible(true);
            
            startTime = System.nanoTime();
            for (int i = 0; i < ITERATIONS; i++) {
                field.get(instance);
            }
            long reflectionTime = System.nanoTime() - startTime;
            
            System.out.println("Direct field access time: " + (directTime / 1_000_000) + " ms");
            System.out.println("Reflection field access time: " + (reflectionTime / 1_000_000) + " ms");
            System.out.println("Reflection field overhead: " + (reflectionTime / directTime) + "x");
            
        } catch (Exception e) {
            System.out.println("Field access performance test failed: " + e.getMessage());
        }
    }
    
    private static void testClassLookupPerformance() {
        System.out.println("\n=== Class Lookup Performance ===");
        
        // Class.forName performance
        long startTime = System.nanoTime();
        for (int i = 0; i < ITERATIONS / 10; i++) { // Fewer iterations for expensive operation
            try {
                Class.forName("java.lang.String");
            } catch (ClassNotFoundException e) {
                // Ignore
            }
        }
        long forNameTime = System.nanoTime() - startTime;
        
        // Cached class reference
        startTime = System.nanoTime();
        for (int i = 0; i < ITERATIONS / 10; i++) {
            Class<?> clazz = String.class;
        }
        long cachedTime = System.nanoTime() - startTime;
        
        System.out.println("Class.forName time: " + (forNameTime / 1_000_000) + " ms");
        System.out.println("Cached class reference time: " + (cachedTime / 1_000_000) + " ms");
        System.out.println("Class.forName overhead: " + (forNameTime / cachedTime) + "x");
    }
}