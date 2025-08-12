package com.migration.java8.reflection;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Class.forName() can load any class from classpath
 * JDK 11 BEHAVIOR: Module system restricts class loading across module boundaries
 * 
 * ERROR TYPE: ClassNotFoundException
 * ERROR MESSAGE: Class not found or not accessible due to module restrictions
 * 
 * MIGRATION FIX: Use proper module declarations or --add-reads flags
 * EFFORT LEVEL: Moderate
 */
public class Example36_ClassForNameChanges {
    
    public static void main(String[] args) {
        testJDKInternalClasses();
        testApplicationClasses();
        testBootstrapClassLoader();
        testDifferentClassLoaders();
    }
    
    private static void testJDKInternalClasses() {
        System.out.println("=== JDK Internal Class Loading ===");
        
        String[] internalClasses = {
            "sun.misc.Unsafe",
            "sun.misc.BASE64Encoder",
            "sun.reflect.Reflection",
            "jdk.internal.misc.Unsafe",
            "jdk.internal.loader.ClassLoaders",
            "com.sun.crypto.provider.SunJCE"
        };
        
        for (String className : internalClasses) {
            try {
                Class<?> clazz = Class.forName(className);
                System.out.println("✓ Loaded: " + className);
                System.out.println("  Module: " + clazz.getModule().getName());
                System.out.println("  ClassLoader: " + clazz.getClassLoader());
                
            } catch (ClassNotFoundException e) {
                System.out.println("✗ Not found: " + className);
            } catch (Exception e) {
                System.out.println("✗ Error loading " + className + ": " + e.getMessage());
            }
        }
    }
    
    private static void testApplicationClasses() {
        System.out.println("\n=== Application Class Loading ===");
        
        String[] appClasses = {
            "com.migration.java8.reflection.Example36_ClassForNameChanges",
            "java.lang.String",
            "java.util.ArrayList",
            "javax.script.ScriptEngine",
            "javax.xml.bind.JAXB"
        };
        
        for (String className : appClasses) {
            try {
                Class<?> clazz = Class.forName(className);
                System.out.println("✓ Loaded: " + className);
                System.out.println("  Package: " + clazz.getPackage().getName());
                System.out.println("  Modifiers: " + java.lang.reflect.Modifier.toString(clazz.getModifiers()));
                
            } catch (ClassNotFoundException e) {
                System.out.println("✗ Not found: " + className + " - " + e.getMessage());
            } catch (Exception e) {
                System.out.println("✗ Error loading " + className + ": " + e.getMessage());
            }
        }
    }
    
    private static void testBootstrapClassLoader() {
        System.out.println("\n=== Bootstrap ClassLoader Classes ===");
        
        String[] bootstrapClasses = {
            "java.lang.Object",
            "java.lang.String",
            "java.lang.Class", 
            "java.lang.ClassLoader",
            "java.lang.System"
        };
        
        for (String className : bootstrapClasses) {
            try {
                // Test with bootstrap class loader (null)
                Class<?> clazz = Class.forName(className, true, null);
                System.out.println("✓ Bootstrap loaded: " + className);
                System.out.println("  ClassLoader: " + clazz.getClassLoader()); // Should be null
                
            } catch (ClassNotFoundException e) {
                System.out.println("✗ Bootstrap failed: " + className);
            } catch (Exception e) {
                System.out.println("✗ Bootstrap error " + className + ": " + e.getMessage());
            }
        }
    }
    
    private static void testDifferentClassLoaders() {
        System.out.println("\n=== Different ClassLoader Tests ===");
        
        String testClass = "java.util.HashMap";
        
        // Test with different class loaders
        ClassLoader[] classLoaders = {
            null, // Bootstrap
            ClassLoader.getSystemClassLoader(),
            Thread.currentThread().getContextClassLoader(),
            Example36_ClassForNameChanges.class.getClassLoader()
        };
        
        String[] loaderNames = {
            "Bootstrap",
            "System",
            "Context",
            "Class"
        };
        
        for (int i = 0; i < classLoaders.length; i++) {
            try {
                Class<?> clazz = Class.forName(testClass, true, classLoaders[i]);
                System.out.println("✓ " + loaderNames[i] + " ClassLoader loaded: " + testClass);
                System.out.println("  Actual loader: " + clazz.getClassLoader());
                
            } catch (ClassNotFoundException e) {
                System.out.println("✗ " + loaderNames[i] + " ClassLoader failed: " + testClass);
            } catch (Exception e) {
                System.out.println("✗ " + loaderNames[i] + " error: " + e.getMessage());
            }
        }
        
        // Test class initialization flag
        System.out.println("\nTesting initialization flag:");
        try {
            // Load without initialization
            Class<?> clazz1 = Class.forName("java.util.ArrayList", false, null);
            System.out.println("Loaded without init: " + clazz1.getName());
            
            // Load with initialization
            Class<?> clazz2 = Class.forName("java.util.ArrayList", true, null);
            System.out.println("Loaded with init: " + clazz2.getName());
            
        } catch (Exception e) {
            System.out.println("Initialization test failed: " + e.getMessage());
        }
    }
}