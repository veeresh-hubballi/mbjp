package com.migration.java8.reflection;

import java.lang.reflect.Field;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: Reflective access to JDK internals works without warnings
 * JDK 11 BEHAVIOR: Illegal reflective access warning (or error with --illegal-access=deny)
 * 
 * ERROR TYPE: IllegalAccessError
 * ERROR MESSAGE: WARNING: Illegal reflective access by com.migration.java8.reflection.Example31_IllegalReflectiveAccess
 * 
 * MIGRATION FIX: Use public APIs or add --add-opens module declarations
 * EFFORT LEVEL: Moderate
 */
public class Example31_IllegalReflectiveAccess {
    
    public static void main(String[] args) {
        try {
            accessStringInternals();
            accessSystemProperties();
            accessClassLoaderInternals();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void accessStringInternals() throws Exception {
        System.out.println("=== Accessing String Internals ===");
        
        // Access private String fields - works in Java 8, warns in JDK 11
        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);
        
        String str = "Hello World";
        Object value = valueField.get(str);
        
        System.out.println("String value field type: " + value.getClass().getName());
        System.out.println("String value: " + value);
        
        // Try to modify immutable string (dangerous!)
        if (value instanceof char[]) {
            char[] charArray = (char[]) value;
            if (charArray.length > 0) {
                char original = charArray[0];
                charArray[0] = 'J';
                System.out.println("Modified string: " + str);
                charArray[0] = original; // Restore
            }
        } else if (value instanceof byte[]) {
            System.out.println("String uses compact strings (byte array)");
        }
    }
    
    private static void accessSystemProperties() throws Exception {
        System.out.println("\n=== Accessing System Properties Internals ===");
        
        // Access System class internals
        Field propsField = System.class.getDeclaredField("props");
        propsField.setAccessible(true);
        
        Object props = propsField.get(null);
        System.out.println("System properties object: " + props.getClass().getName());
        
        // Access private methods
        try {
            java.lang.reflect.Method getPropertyMethod = System.class.getDeclaredMethod("getProperty", String.class);
            System.out.println("Found getProperty method: " + getPropertyMethod.getName());
        } catch (NoSuchMethodException e) {
            System.out.println("getProperty method not found (it's public anyway)");
        }
    }
    
    private static void accessClassLoaderInternals() throws Exception {
        System.out.println("\n=== Accessing ClassLoader Internals ===");
        
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        
        // Access parent field
        Field parentField = ClassLoader.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        
        ClassLoader parent = (ClassLoader) parentField.get(systemClassLoader);
        System.out.println("System ClassLoader: " + systemClassLoader.getClass().getName());
        System.out.println("Parent ClassLoader: " + (parent != null ? parent.getClass().getName() : "null"));
        
        // Try to access more internal fields
        try {
            Field classesField = ClassLoader.class.getDeclaredField("classes");
            classesField.setAccessible(true);
            Object classes = classesField.get(systemClassLoader);
            System.out.println("Classes field: " + classes);
        } catch (NoSuchFieldException e) {
            System.out.println("Classes field not found in this JVM implementation");
        }
        
        // Access package information
        try {
            Field packagesField = ClassLoader.class.getDeclaredField("packages");
            packagesField.setAccessible(true);
            Object packages = packagesField.get(systemClassLoader);
            System.out.println("Packages field type: " + packages.getClass().getName());
        } catch (NoSuchFieldException e) {
            System.out.println("Packages field not found in this JVM implementation");
        }
    }
    
    // Migration strategies (commented out)
    /*
    // Strategy 1: Use --add-opens for specific modules
    // JVM args: --add-opens java.base/java.lang=ALL-UNNAMED
    
    // Strategy 2: Use public APIs when available
    public static void usePublicAPIs() {
        // Instead of accessing String internals, use public methods
        String str = "Hello World";
        System.out.println("String length: " + str.length());
        System.out.println("String chars: " + str.toCharArray().length);
        
        // Use system properties properly
        String javaVersion = System.getProperty("java.version");
        System.out.println("Java version: " + javaVersion);
        
        // Use ClassLoader public methods
        ClassLoader cl = ClassLoader.getSystemClassLoader();
        System.out.println("ClassLoader: " + cl.getClass().getName());
        System.out.println("Parent: " + cl.getParent());
    }
    
    // Strategy 3: Feature detection
    public static boolean canAccessInternals() {
        try {
            Field field = String.class.getDeclaredField("value");
            field.setAccessible(true);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Strategy 4: Alternative approaches
    public static void alternativeStringAccess() {
        String str = "Hello World";
        
        // Use string methods instead of field access
        byte[] bytes = str.getBytes();
        System.out.println("String as bytes: " + bytes.length);
        
        char[] chars = str.toCharArray();
        System.out.println("String as chars: " + chars.length);
        
        // Use StringBuilder for mutable strings
        StringBuilder sb = new StringBuilder(str);
        sb.setCharAt(0, 'J');
        System.out.println("Modified via StringBuilder: " + sb.toString());
    }
    */
}