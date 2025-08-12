package com.migration.java8.reflection;

import java.net.URLClassLoader;
import java.net.URL;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: System classloader is URLClassLoader, can be cast safely
 * JDK 11 BEHAVIOR: System classloader is AppClassLoader, casting fails
 * 
 * ERROR TYPE: ClassCastException
 * ERROR MESSAGE: class jdk.internal.loader.ClassLoaders$AppClassLoader cannot be cast to class java.net.URLClassLoader
 * 
 * MIGRATION FIX: Use ClassLoader interface methods instead of URLClassLoader-specific methods
 * EFFORT LEVEL: Simple
 */
public class Example32_SystemClassLoader {
    
    public static void main(String[] args) {
        demonstrateClassLoaderType();
        demonstrateURLClassLoaderCasting();
        demonstrateClassLoaderHierarchy();
        demonstrateResourceLoading();
    }
    
    private static void demonstrateClassLoaderType() {
        System.out.println("=== ClassLoader Type ===");
        
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        System.out.println("System ClassLoader type: " + systemClassLoader.getClass().getName());
        System.out.println("System ClassLoader: " + systemClassLoader);
        
        // Check inheritance hierarchy
        Class<?> clazz = systemClassLoader.getClass();
        System.out.println("Inheritance hierarchy:");
        while (clazz != null) {
            System.out.println("  " + clazz.getName());
            clazz = clazz.getSuperclass();
        }
        
        // Check if it's instance of URLClassLoader
        boolean isURLClassLoader = systemClassLoader instanceof URLClassLoader;
        System.out.println("Is URLClassLoader: " + isURLClassLoader);
    }
    
    private static void demonstrateURLClassLoaderCasting() {
        System.out.println("\n=== URLClassLoader Casting ===");
        
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        
        // This works in Java 8 but fails in JDK 11
        try {
            URLClassLoader urlClassLoader = (URLClassLoader) systemClassLoader;
            System.out.println("Successfully cast to URLClassLoader");
            
            // Access URLClassLoader-specific methods
            URL[] urls = urlClassLoader.getURLs();
            System.out.println("Classpath URLs:");
            for (URL url : urls) {
                System.out.println("  " + url);
            }
            
        } catch (ClassCastException e) {
            System.out.println("Cannot cast to URLClassLoader: " + e.getMessage());
            System.out.println("This is expected in JDK 9+");
        }
    }
    
    private static void demonstrateClassLoaderHierarchy() {
        System.out.println("\n=== ClassLoader Hierarchy ===");
        
        ClassLoader current = Thread.currentThread().getContextClassLoader();
        int level = 0;
        
        while (current != null) {
            String indent = "  ".repeat(level);
            System.out.println(indent + "Level " + level + ": " + current.getClass().getName());
            System.out.println(indent + "  " + current);
            
            current = current.getParent();
            level++;
        }
        
        System.out.println("  ".repeat(level) + "Level " + level + ": Bootstrap ClassLoader (null)");
    }
    
    private static void demonstrateResourceLoading() {
        System.out.println("\n=== Resource Loading ===");
        
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        
        // Test resource loading - this works regardless of classloader type
        URL resource = systemClassLoader.getResource("java/lang/String.class");
        if (resource != null) {
            System.out.println("Found String.class at: " + resource);
        } else {
            System.out.println("String.class not found via system classloader");
        }
        
        // Test loading application resources
        URL appResource = systemClassLoader.getResource("com/migration/java8/reflection/Example32_SystemClassLoader.class");
        if (appResource != null) {
            System.out.println("Found this class at: " + appResource);
        } else {
            System.out.println("This class not found via system classloader");
        }
        
        // List system properties related to classpath
        System.out.println("\nClasspath-related system properties:");
        System.out.println("java.class.path: " + System.getProperty("java.class.path"));
        System.out.println("java.library.path: " + System.getProperty("java.library.path"));
    }
    
    // Migration strategies (commented out)
    /*
    // Strategy 1: Use ClassLoader interface methods only
    public static void useClassLoaderInterface() {
        ClassLoader cl = ClassLoader.getSystemClassLoader();
        
        // Use ClassLoader methods instead of URLClassLoader methods
        try {
            Class<?> stringClass = cl.loadClass("java.lang.String");
            System.out.println("Loaded class: " + stringClass.getName());
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        // Use resource loading
        URL resource = cl.getResource("some/resource.txt");
        if (resource != null) {
            System.out.println("Resource found: " + resource);
        }
    }
    
    // Strategy 2: Create your own URLClassLoader when needed
    public static void createCustomURLClassLoader() {
        try {
            // Get classpath from system property
            String classpath = System.getProperty("java.class.path");
            String[] paths = classpath.split(System.getProperty("path.separator"));
            
            URL[] urls = new URL[paths.length];
            for (int i = 0; i < paths.length; i++) {
                urls[i] = new java.io.File(paths[i]).toURI().toURL();
            }
            
            // Create custom URLClassLoader
            URLClassLoader customLoader = new URLClassLoader(urls, ClassLoader.getSystemClassLoader());
            System.out.println("Created custom URLClassLoader with " + urls.length + " URLs");
            
            // Now you can use URLClassLoader-specific methods
            URL[] loaderURLs = customLoader.getURLs();
            System.out.println("Custom loader URLs: " + loaderURLs.length);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Strategy 3: Reflection-based access to internal classpath
    public static void getClasspathViaReflection() {
        ClassLoader cl = ClassLoader.getSystemClassLoader();
        
        try {
            // Try to access internal classpath information
            if (cl.getClass().getName().contains("AppClassLoader")) {
                // JDK 9+ AppClassLoader approach
                System.out.println("Using AppClassLoader approach");
                // Would need --add-opens java.base/jdk.internal.loader=ALL-UNNAMED
            } else if (cl instanceof URLClassLoader) {
                // Java 8 approach
                URLClassLoader urlCl = (URLClassLoader) cl;
                URL[] urls = urlCl.getURLs();
                System.out.println("Found " + urls.length + " URLs in classpath");
            }
        } catch (Exception e) {
            System.out.println("Could not access internal classpath: " + e.getMessage());
        }
    }
    
    // Strategy 4: Use module system APIs (JDK 9+)
    public static void useModuleSystemAPIs() {
        // In JDK 9+, use Module and ModuleLayer APIs
        // Module currentModule = Example32_SystemClassLoader.class.getModule();
        // System.out.println("Current module: " + currentModule.getName());
        // 
        // ModuleLayer boot = ModuleLayer.boot();
        // System.out.println("Boot layer modules: " + boot.modules().size());
    }
    
    // Strategy 5: Safe casting with instanceof check
    public static void safeCasting() {
        ClassLoader cl = ClassLoader.getSystemClassLoader();
        
        if (cl instanceof URLClassLoader) {
            URLClassLoader urlCl = (URLClassLoader) cl;
            URL[] urls = urlCl.getURLs();
            System.out.println("URLClassLoader with " + urls.length + " URLs");
        } else {
            System.out.println("Not a URLClassLoader: " + cl.getClass().getName());
            // Use alternative approach
            String classpath = System.getProperty("java.class.path");
            String[] paths = classpath.split(System.getProperty("path.separator"));
            System.out.println("Classpath has " + paths.length + " entries");
        }
    }
    */
}