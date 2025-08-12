package com.migration.java8.removed;

import sun.reflect.Reflection;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: sun.reflect.Reflection.getCallerClass() works
 * JDK 11 BEHAVIOR: Class not found or method removed
 * 
 * ERROR TYPE: CompilationError
 * ERROR MESSAGE: package sun.reflect does not exist
 * 
 * MIGRATION FIX: Use StackWalker API introduced in Java 9
 * EFFORT LEVEL: Moderate
 */
public class Example03_SunReflectReflection {
    
    public static void main(String[] args) {
        demonstrateCallerClass();
    }
    
    public static void demonstrateCallerClass() {
        // This will fail in JDK 11
        Class<?> caller = Reflection.getCallerClass(1);
        System.out.println("Caller class: " + caller.getName());
        
        // Deprecated method also fails
        caller = Reflection.getCallerClass();
        System.out.println("Direct caller: " + caller.getName());
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    public static void migrationFix() {
        // Java 9+ StackWalker approach
        StackWalker walker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
        Class<?> caller = walker.getCallerClass();
        System.out.println("Caller class (Java 9+): " + caller.getName());
        
        // Alternative with stack trace
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        if (stack.length > 2) {
            System.out.println("Caller method: " + stack[2].getClassName());
        }
    }
    */
}