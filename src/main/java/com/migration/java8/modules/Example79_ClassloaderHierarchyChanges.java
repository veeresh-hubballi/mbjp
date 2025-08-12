package com.migration.java8.modules;

/**
 * BREAKING CHANGE TYPE: Architectural
 * 
 * JAVA 8 BEHAVIOR: Traditional 3-tier classloader hierarchy (Bootstrap, Extension, System)
 * JDK 11 BEHAVIOR: Platform classloader replaces Extension, different module loading behavior
 * 
 * ERROR TYPE: ClassNotFoundException, NoSuchMethodException
 * ERROR MESSAGE: Method getSystemClassLoader() behavior changed, URLClassLoader assumptions broken
 * 
 * MIGRATION FIX: Update code that depends on specific classloader types or hierarchy
 * EFFORT LEVEL: Moderate
 */
public class Example79_ClassloaderHierarchyChanges {
    
    public static void main(String[] args) {
        analyzeClassLoaderHierarchy();
        demonstrateHierarchyChanges();
        showURLClassLoaderChanges();
        explainMigrationImpact();
    }
    
    private static void analyzeClassLoaderHierarchy() {
        System.out.println("=== ClassLoader Hierarchy Analysis ===");
        
        System.out.println("Java 8 Hierarchy:");
        System.out.println("  Bootstrap ClassLoader (null)");
        System.out.println("  ├── Extension ClassLoader (URLClassLoader)");
        System.out.println("      └── System/Application ClassLoader (URLClassLoader)");
        
        System.out.println("\nJDK 11+ Hierarchy:");
        System.out.println("  Bootstrap ClassLoader (null)");
        System.out.println("  ├── Platform ClassLoader (not URLClassLoader)");
        System.out.println("      └── System/Application ClassLoader (not URLClassLoader)");
        
        // Analyze current hierarchy
        analyzeCurrentHierarchy();
    }
    
    private static void analyzeCurrentHierarchy() {
        System.out.println("\n=== Current ClassLoader Hierarchy ===");
        
        ClassLoader currentLoader = Example79_ClassloaderHierarchyChanges.class.getClassLoader();
        
        int level = 0;
        while (currentLoader != null) {
            String indent = "  ".repeat(level);
            String loaderName = getClassLoaderName(currentLoader);
            String loaderType = currentLoader.getClass().getSimpleName();
            
            System.out.println(indent + level + ": " + loaderName + " (" + loaderType + ")");
            System.out.println(indent + "   Class: " + currentLoader.getClass().getName());
            
            // Check if it's URLClassLoader
            if (currentLoader instanceof java.net.URLClassLoader) {
                java.net.URLClassLoader urlLoader = (java.net.URLClassLoader) currentLoader;
                java.net.URL[] urls = urlLoader.getURLs();
                System.out.println(indent + "   URLs: " + urls.length + " entries");
                
                // Show first few URLs
                for (int i = 0; i < Math.min(3, urls.length); i++) {
                    System.out.println(indent + "     " + urls[i]);
                }
                if (urls.length > 3) {
                    System.out.println(indent + "     ... and " + (urls.length - 3) + " more");
                }
            } else {
                System.out.println(indent + "   Not a URLClassLoader - cannot access URLs");
            }
            
            currentLoader = currentLoader.getParent();
            level++;
            
            if (level > 10) break; // Prevent infinite loops
        }
        
        System.out.println("  ".repeat(level) + level + ": Bootstrap ClassLoader (null)");
    }
    
    private static String getClassLoaderName(ClassLoader loader) {
        String className = loader.getClass().getSimpleName();
        
        // Try to get more descriptive names
        switch (className) {
            case "AppClassLoader":
                return "Application ClassLoader";
            case "PlatformClassLoader":
                return "Platform ClassLoader";
            case "ExtClassLoader":
                return "Extension ClassLoader";
            case "URLClassLoader":
                return "URL ClassLoader";
            default:
                return className;
        }
    }
    
    private static void demonstrateHierarchyChanges() {
        System.out.println("\n=== Hierarchy Changes Demonstration ===");
        
        // Test system classloader
        testSystemClassLoader();
        
        // Test parent classloader assumptions
        testParentClassLoaderAssumptions();
        
        // Test classloader capabilities
        testClassLoaderCapabilities();
    }
    
    private static void testSystemClassLoader() {
        System.out.println("\nSystem ClassLoader Analysis:");
        
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        System.out.println("  Type: " + systemLoader.getClass().getName());
        System.out.println("  Simple name: " + systemLoader.getClass().getSimpleName());
        
        // Check if it's URLClassLoader (was true in Java 8, false in JDK 11+)
        boolean isURLClassLoader = systemLoader instanceof java.net.URLClassLoader;
        System.out.println("  Is URLClassLoader: " + isURLClassLoader);
        
        if (isURLClassLoader) {
            System.out.println("  ✓ Java 8 behavior - can cast to URLClassLoader");
            java.net.URLClassLoader urlLoader = (java.net.URLClassLoader) systemLoader;
            System.out.println("  URLs available: " + urlLoader.getURLs().length);
        } else {
            System.out.println("  ✗ JDK 11+ behavior - cannot cast to URLClassLoader");
            System.out.println("  This breaks code that assumes URLClassLoader");
        }
        
        // Test string representation
        System.out.println("  String representation: " + systemLoader.toString());
    }
    
    private static void testParentClassLoaderAssumptions() {
        System.out.println("\nParent ClassLoader Assumptions:");
        
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        ClassLoader parentLoader = systemLoader.getParent();
        
        if (parentLoader != null) {
            System.out.println("  Parent type: " + parentLoader.getClass().getName());
            System.out.println("  Parent simple name: " + parentLoader.getClass().getSimpleName());
            
            // Check if parent is URLClassLoader
            boolean parentIsURLClassLoader = parentLoader instanceof java.net.URLClassLoader;
            System.out.println("  Parent is URLClassLoader: " + parentIsURLClassLoader);
            
            if (parentIsURLClassLoader) {
                System.out.println("  ✓ Java 8 behavior - Extension ClassLoader was URLClassLoader");
            } else {
                System.out.println("  ✗ JDK 11+ behavior - Platform ClassLoader is not URLClassLoader");
            }
            
            // Try to identify platform classloader
            if (parentLoader.getClass().getName().contains("PlatformClassLoader")) {
                System.out.println("  ✓ Detected Platform ClassLoader (JDK 9+)");
            }
        } else {
            System.out.println("  No parent ClassLoader (unusual)");
        }
    }
    
    private static void testClassLoaderCapabilities() {
        System.out.println("\nClassLoader Capabilities:");
        
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        
        // Test resource loading
        testResourceLoading(systemLoader);
        
        // Test class loading
        testClassLoading(systemLoader);
    }
    
    private static void testResourceLoading(ClassLoader loader) {
        System.out.println("  Resource loading test:");
        
        String[] testResources = {
            "java/lang/String.class",
            "META-INF/MANIFEST.MF"
        };
        
        for (String resource : testResources) {
            java.net.URL resourceUrl = loader.getResource(resource);
            System.out.println("    " + resource + ": " + 
                             (resourceUrl != null ? "Found" : "Not found"));
        }
    }
    
    private static void testClassLoading(ClassLoader loader) {
        System.out.println("  Class loading test:");
        
        String[] testClasses = {
            "java.lang.String",
            "java.util.ArrayList",
            Example79_ClassloaderHierarchyChanges.class.getName()
        };
        
        for (String className : testClasses) {
            try {
                Class<?> clazz = loader.loadClass(className);
                ClassLoader classLoader = clazz.getClassLoader();
                System.out.println("    " + className + ": ✓ Loaded by " + 
                                 (classLoader != null ? classLoader.getClass().getSimpleName() : "Bootstrap"));
            } catch (ClassNotFoundException e) {
                System.out.println("    " + className + ": ✗ Not found");
            }
        }
    }
    
    private static void showURLClassLoaderChanges() {
        System.out.println("\n=== URLClassLoader Changes ===");
        
        System.out.println("Java 8 assumptions that break in JDK 11+:");
        
        System.out.println("\n1. System ClassLoader casting:");
        System.out.println("   // Java 8 - works");
        System.out.println("   URLClassLoader systemLoader = (URLClassLoader) ClassLoader.getSystemClassLoader();");
        System.out.println("   URL[] urls = systemLoader.getURLs();");
        System.out.println("   ");
        System.out.println("   // JDK 11+ - throws ClassCastException");
        System.out.println("   // System ClassLoader is no longer URLClassLoader");
        
        System.out.println("\n2. Extension ClassLoader assumptions:");
        System.out.println("   // Java 8 - Extension ClassLoader extends URLClassLoader");
        System.out.println("   URLClassLoader extLoader = (URLClassLoader) systemLoader.getParent();");
        System.out.println("   ");
        System.out.println("   // JDK 11+ - Platform ClassLoader is not URLClassLoader");
        System.out.println("   // Cannot cast to URLClassLoader");
        
        System.out.println("\n3. Dynamic URL addition:");
        System.out.println("   // Java 8 - could add URLs dynamically (hack)");
        System.out.println("   Method addURL = URLClassLoader.class.getDeclaredMethod(\"addURL\", URL.class);");
        System.out.println("   addURL.setAccessible(true);");
        System.out.println("   addURL.invoke(systemLoader, new URL(\"file:///path/to/jar\"));");
        System.out.println("   ");
        System.out.println("   // JDK 11+ - no longer possible with system loader");
        
        demonstrateURLClasseLoaderWorkarounds();
    }
    
    private static void demonstrateURLClasseLoaderWorkarounds() {
        System.out.println("\n=== URLClassLoader Workarounds ===");
        
        System.out.println("1. Safe ClassLoader type checking:");
        System.out.println("```java");
        System.out.println("ClassLoader systemLoader = ClassLoader.getSystemClassLoader();");
        System.out.println("if (systemLoader instanceof URLClassLoader) {");
        System.out.println("    URLClassLoader urlLoader = (URLClassLoader) systemLoader;");
        System.out.println("    URL[] urls = urlLoader.getURLs();");
        System.out.println("    // Handle URLs");
        System.out.println("} else {");
        System.out.println("    // Use alternative approach for JDK 11+");
        System.out.println("    handleNonURLClassLoader(systemLoader);");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n2. Custom URLClassLoader creation:");
        System.out.println("```java");
        System.out.println("// Create your own URLClassLoader if you need URL manipulation");
        System.out.println("URL[] urls = {new URL(\"file:///path/to/custom.jar\")};");
        System.out.println("URLClassLoader customLoader = new URLClassLoader(urls, ");
        System.out.println("    ClassLoader.getSystemClassLoader());");
        System.out.println("```");
        
        System.out.println("\n3. Module path approach:");
        System.out.println("```bash");
        System.out.println("# Instead of dynamic classpath manipulation, use module path");
        System.out.println("java --module-path /path/to/modules --module com.myapp/com.myapp.Main");
        System.out.println("```");
        
        System.out.println("\n4. System property approach:");
        System.out.println("```java");
        System.out.println("// Use system property to get classpath information");
        System.out.println("String classpath = System.getProperty(\"java.class.path\");");
        System.out.println("String[] paths = classpath.split(File.pathSeparator);");
        System.out.println("// Process classpath entries");
        System.out.println("```");
    }
    
    private static void explainMigrationImpact() {
        System.out.println("\n=== Migration Impact ===");
        
        System.out.println("Code patterns that need updating:");
        
        System.out.println("\n1. ClassLoader type assumptions:");
        System.out.println("   ✗ Casting system/platform loaders to URLClassLoader");
        System.out.println("   ✓ Check instanceof before casting");
        System.out.println("   ✓ Use reflection to access URLs if needed");
        
        System.out.println("\n2. Dynamic classpath manipulation:");
        System.out.println("   ✗ Adding URLs to system classloader");
        System.out.println("   ✓ Create custom URLClassLoader");
        System.out.println("   ✓ Use module path for dynamic loading");
        
        System.out.println("\n3. Extension mechanism usage:");
        System.out.println("   ✗ Relying on java.ext.dirs property (removed)");
        System.out.println("   ✓ Use module path or application classpath");
        System.out.println("   ✓ Migrate to services or modular approach");
        
        System.out.println("\n4. ClassLoader hierarchy navigation:");
        System.out.println("   ✗ Assuming specific loader types at each level");
        System.out.println("   ✓ Use getParent() and check capabilities");
        System.out.println("   ✓ Focus on functionality, not implementation");
        
        System.out.println("\nTesting strategy:");
        System.out.println("  • Test on both Java 8 and JDK 11+");
        System.out.println("  • Check all ClassLoader casting operations");
        System.out.println("  • Test with different deployment scenarios");
        System.out.println("  • Verify resource loading still works");
        System.out.println("  • Test any custom classloader code");
        
        System.out.println("\nBest practices:");
        System.out.println("  • Don't assume specific ClassLoader implementations");
        System.out.println("  • Use public APIs instead of internal behavior");
        System.out.println("  • Create custom loaders when URL manipulation needed");
        System.out.println("  • Consider migrating to module system for new code");
        System.out.println("  • Document ClassLoader dependencies clearly");
    }
}