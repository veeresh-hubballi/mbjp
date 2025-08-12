package com.migration.java8.reflection;

import java.io.InputStream;
import java.net.URL;
import java.util.Enumeration;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Resources accessible from any location via ClassLoader
 * JDK 11 BEHAVIOR: Module system restricts resource access between modules
 * 
 * ERROR TYPE: ResourceNotFound
 * ERROR MESSAGE: Resource not accessible due to module encapsulation
 * 
 * MIGRATION FIX: Properly configure module access or use public APIs
 * EFFORT LEVEL: Moderate
 */
public class Example33_ModuleResourceAccess {
    
    public static void main(String[] args) {
        demonstrateJDKResourceAccess();
        demonstratePackageResourceAccess();
        demonstrateResourceEnumeration();
        demonstrateClassResourceAccess();
    }
    
    private static void demonstrateJDKResourceAccess() {
        System.out.println("=== JDK Internal Resource Access ===");
        
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        
        // Try to access JDK internal resources
        String[] internalResources = {
            "java/lang/Object.class",
            "java/util/List.class",
            "java/io/File.class",
            "sun/misc/Unsafe.class",
            "jdk/internal/misc/Unsafe.class"
        };
        
        for (String resource : internalResources) {
            try {
                URL resourceUrl = systemClassLoader.getResource(resource);
                if (resourceUrl != null) {
                    System.out.println("✓ Found: " + resource + " at " + resourceUrl);
                } else {
                    System.out.println("✗ Not found: " + resource);
                }
                
                // Try to open stream
                InputStream stream = systemClassLoader.getResourceAsStream(resource);
                if (stream != null) {
                    System.out.println("  ✓ Stream accessible");
                    stream.close();
                } else {
                    System.out.println("  ✗ Stream not accessible");
                }
                
            } catch (Exception e) {
                System.out.println("✗ Error accessing " + resource + ": " + e.getMessage());
            }
        }
    }
    
    private static void demonstratePackageResourceAccess() {
        System.out.println("\n=== Package Resource Access ===");
        
        // Try to access resources from different packages
        String[] packageResources = {
            "com/migration/java8/reflection/Example33_ModuleResourceAccess.class",
            "javax/xml/bind/JAXB.class",
            "javax/activation/DataSource.class",
            "org/omg/CORBA/ORB.class"
        };
        
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        
        for (String resource : packageResources) {
            System.out.println("Checking resource: " + resource);
            
            // Try with context class loader
            URL contextUrl = contextClassLoader.getResource(resource);
            System.out.println("  Context ClassLoader: " + (contextUrl != null ? "Found" : "Not found"));
            
            // Try with system class loader
            URL systemUrl = ClassLoader.getSystemResource(resource);
            System.out.println("  System ClassLoader: " + (systemUrl != null ? "Found" : "Not found"));
            
            // Try with this class's classloader
            URL classUrl = Example33_ModuleResourceAccess.class.getClassLoader().getResource(resource);
            System.out.println("  Class ClassLoader: " + (classUrl != null ? "Found" : "Not found"));
        }
    }
    
    private static void demonstrateResourceEnumeration() {
        System.out.println("\n=== Resource Enumeration ===");
        
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        
        // Try to enumerate resources
        String[] resourcePatterns = {
            "META-INF/MANIFEST.MF",
            "META-INF/services/javax.script.ScriptEngineFactory",
            "java/lang/",
            "com/migration/"
        };
        
        for (String pattern : resourcePatterns) {
            try {
                System.out.println("Enumerating: " + pattern);
                Enumeration<URL> resources = classLoader.getResources(pattern);
                
                int count = 0;
                while (resources.hasMoreElements()) {
                    URL resource = resources.nextElement();
                    System.out.println("  " + resource);
                    count++;
                    if (count > 5) {
                        System.out.println("  ... (truncated)");
                        break;
                    }
                }
                
                if (count == 0) {
                    System.out.println("  No resources found");
                }
                
            } catch (Exception e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }
    
    private static void demonstrateClassResourceAccess() {
        System.out.println("\n=== Class-based Resource Access ===");
        
        // Access resources relative to class location
        Class<?> thisClass = Example33_ModuleResourceAccess.class;
        
        // Try different resource access methods
        System.out.println("Class: " + thisClass.getName());
        System.out.println("Package: " + thisClass.getPackage().getName());
        
        // Resource in same package
        URL samePackageResource = thisClass.getResource("Example33_ModuleResourceAccess.class");
        System.out.println("Same package resource: " + samePackageResource);
        
        // Resource in parent package
        URL parentPackageResource = thisClass.getResource("../Example33_ModuleResourceAccess.class");
        System.out.println("Parent package resource: " + parentPackageResource);
        
        // Absolute resource
        URL absoluteResource = thisClass.getResource("/com/migration/java8/reflection/Example33_ModuleResourceAccess.class");
        System.out.println("Absolute resource: " + absoluteResource);
        
        // Try to access JDK classes
        try {
            URL jdkClass = thisClass.getResource("/java/lang/String.class");
            System.out.println("JDK String class: " + jdkClass);
        } catch (Exception e) {
            System.out.println("Cannot access JDK String class: " + e.getMessage());
        }
        
        // Check class loader
        ClassLoader classClassLoader = thisClass.getClassLoader();
        System.out.println("Class ClassLoader: " + classClassLoader);
        if (classClassLoader != null) {
            System.out.println("  Type: " + classClassLoader.getClass().getName());
        }
    }
    
    // Migration strategies (commented out)
    /*
    // Strategy 1: Use proper module declarations
    // module.info content:
    // opens com.migration.java8.reflection to ALL-UNNAMED;
    // requires java.base;
    
    // Strategy 2: Use --add-opens for runtime access
    // JVM args: --add-opens java.base/java.lang=ALL-UNNAMED
    
    // Strategy 3: Check resource accessibility
    public static boolean isResourceAccessible(String resourceName) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        URL resource = cl.getResource(resourceName);
        
        if (resource == null) {
            return false;
        }
        
        try (InputStream stream = cl.getResourceAsStream(resourceName)) {
            return stream != null;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Strategy 4: Alternative resource access
    public static void alternativeResourceAccess() {
        // Use Class.getResourceAsStream() instead of ClassLoader
        try (InputStream stream = String.class.getResourceAsStream("String.class")) {
            if (stream != null) {
                System.out.println("String.class accessible via Class.getResourceAsStream()");
            }
        } catch (Exception e) {
            System.out.println("String.class not accessible: " + e.getMessage());
        }
        
        // Use system properties to locate resources
        String javaHome = System.getProperty("java.home");
        System.out.println("Java home: " + javaHome);
        
        // Use standard library methods
        Package[] packages = Package.getPackages();
        System.out.println("Available packages: " + packages.length);
    }
    
    // Strategy 5: Resource discovery patterns
    public static void discoverResources() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        
        // Look for service provider configurations
        Enumeration<URL> services = cl.getResources("META-INF/services/");
        while (services.hasMoreElements()) {
            System.out.println("Service config: " + services.nextElement());
        }
        
        // Look for manifest files
        Enumeration<URL> manifests = cl.getResources("META-INF/MANIFEST.MF");
        while (manifests.hasMoreElements()) {
            System.out.println("Manifest: " + manifests.nextElement());
        }
    }
    
    // Strategy 6: Module-aware resource access (JDK 9+)
    public static void moduleAwareAccess() {
        // Module module = Example33_ModuleResourceAccess.class.getModule();
        // System.out.println("Module name: " + module.getName());
        // System.out.println("Is named: " + module.isNamed());
        // 
        // // Check if module can access resources
        // try (InputStream stream = module.getResourceAsStream("some/resource.txt")) {
        //     if (stream != null) {
        //         System.out.println("Resource accessible via module");
        //     }
        // } catch (Exception e) {
        //     System.out.println("Resource not accessible via module: " + e.getMessage());
        // }
    }
    */
}