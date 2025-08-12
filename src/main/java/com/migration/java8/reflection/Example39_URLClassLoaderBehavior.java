package com.migration.java8.reflection;

import java.net.URL;
import java.net.URLClassLoader;
import java.io.File;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: URLClassLoader behavior consistent and predictable
 * JDK 11 BEHAVIOR: System classloader no longer URLClassLoader, different resource loading
 * 
 * ERROR TYPE: ClassCastException
 * ERROR MESSAGE: Cannot cast AppClassLoader to URLClassLoader
 * 
 * MIGRATION FIX: Use ClassLoader interface methods or create custom URLClassLoader
 * EFFORT LEVEL: Simple
 */
public class Example39_URLClassLoaderBehavior {
    
    public static void main(String[] args) {
        testSystemClassLoaderCasting();
        testCustomURLClassLoader();
        testResourceLoading();
        testClassPathAccess();
    }
    
    private static void testSystemClassLoaderCasting() {
        System.out.println("=== System ClassLoader Casting ===");
        
        ClassLoader systemCL = ClassLoader.getSystemClassLoader();
        System.out.println("System ClassLoader type: " + systemCL.getClass().getName());
        
        // This works in Java 8 but fails in JDK 11
        if (systemCL instanceof URLClassLoader) {
            URLClassLoader urlCL = (URLClassLoader) systemCL;
            URL[] urls = urlCL.getURLs();
            System.out.println("✓ Successfully cast to URLClassLoader");
            System.out.println("URLs count: " + urls.length);
            
            for (int i = 0; i < Math.min(3, urls.length); i++) {
                System.out.println("  URL " + i + ": " + urls[i]);
            }
        } else {
            System.out.println("✗ Cannot cast to URLClassLoader");
            System.out.println("This is expected in JDK 9+");
        }
    }
    
    private static void testCustomURLClassLoader() {
        System.out.println("\n=== Custom URLClassLoader ===");
        
        try {
            // Create custom URLClassLoader
            URL[] urls = {new File(".").toURI().toURL()};
            URLClassLoader customLoader = new URLClassLoader(urls, ClassLoader.getSystemClassLoader());
            
            System.out.println("✓ Created custom URLClassLoader");
            System.out.println("URLs: " + customLoader.getURLs().length);
            
            // Test loading a class
            try {
                Class<?> clazz = customLoader.loadClass("java.lang.String");
                System.out.println("✓ Loaded String class via custom loader");
                System.out.println("Actual loader: " + clazz.getClassLoader());
            } catch (ClassNotFoundException e) {
                System.out.println("✗ Could not load String class: " + e.getMessage());
            }
            
            customLoader.close();
            
        } catch (Exception e) {
            System.out.println("✗ Custom URLClassLoader failed: " + e.getMessage());
        }
    }
    
    private static void testResourceLoading() {
        System.out.println("\n=== Resource Loading Differences ===");
        
        ClassLoader systemCL = ClassLoader.getSystemClassLoader();
        
        // Test resource loading
        String[] resources = {
            "java/lang/String.class",
            "META-INF/MANIFEST.MF",
            "com/migration/java8/reflection/Example39_URLClassLoaderBehavior.class"
        };
        
        for (String resource : resources) {
            URL resourceUrl = systemCL.getResource(resource);
            if (resourceUrl != null) {
                System.out.println("✓ Found resource: " + resource);
                System.out.println("  URL: " + resourceUrl);
            } else {
                System.out.println("✗ Not found: " + resource);
            }
        }
    }
    
    private static void testClassPathAccess() {
        System.out.println("\n=== ClassPath Access Methods ===");
        
        // Method 1: System property
        String classPath = System.getProperty("java.class.path");
        if (classPath != null) {
            String[] paths = classPath.split(System.getProperty("path.separator"));
            System.out.println("ClassPath entries from system property: " + paths.length);
            for (int i = 0; i < Math.min(3, paths.length); i++) {
                System.out.println("  " + paths[i]);
            }
        }
        
        // Method 2: URLClassLoader (if available)
        ClassLoader systemCL = ClassLoader.getSystemClassLoader();
        if (systemCL instanceof URLClassLoader) {
            URLClassLoader urlCL = (URLClassLoader) systemCL;
            URL[] urls = urlCL.getURLs();
            System.out.println("URLs from URLClassLoader: " + urls.length);
        } else {
            System.out.println("System ClassLoader is not URLClassLoader");
        }
        
        // Method 3: ManagementFactory (alternative approach)
        try {
            java.lang.management.RuntimeMXBean runtimeMXBean = 
                java.lang.management.ManagementFactory.getRuntimeMXBean();
            String classPathFromMX = runtimeMXBean.getClassPath();
            System.out.println("ClassPath from ManagementFactory available: " + (classPathFromMX != null));
        } catch (Exception e) {
            System.out.println("ManagementFactory approach failed: " + e.getMessage());
        }
    }
}