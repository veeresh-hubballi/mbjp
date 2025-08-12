package com.migration.java8.modules;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Only classpath used for loading classes and resources
 * JDK 11 BEHAVIOR: Module path takes precedence, different class loading behavior
 * 
 * ERROR TYPE: ClassNotFoundException, ModuleNotFoundException
 * ERROR MESSAGE: Module not found, Class not found on module path
 * 
 * MIGRATION FIX: Understand module path vs classpath interactions, adjust deployment
 * EFFORT LEVEL: Moderate
 */
public class Example73_ModulePathVsClasspath {
    
    public static void main(String[] args) {
        analyzeCurrentEnvironment();
        demonstrateClasspathBehavior();
        explainModulePathPrecedence();
        showClassLoadingDifferences();
        demonstrateResourceLoading();
    }
    
    private static void analyzeCurrentEnvironment() {
        System.out.println("=== Current Environment Analysis ===");
        
        // Check Java version
        String javaVersion = System.getProperty("java.version");
        String javaHome = System.getProperty("java.home");
        System.out.println("Java Version: " + javaVersion);
        System.out.println("Java Home: " + javaHome);
        
        // Check if we're running in module mode
        boolean moduleMode = isRunningInModuleMode();
        System.out.println("Module Mode: " + (moduleMode ? "YES" : "NO"));
        
        // Analyze classpath
        analyzeClasspath();
        
        // Check for module path
        analyzeModulePath();
    }
    
    private static boolean isRunningInModuleMode() {
        // Try to access ModuleLayer (available in JDK 9+)
        try {
            Class<?> moduleLayerClass = Class.forName("java.lang.ModuleLayer");
            Object bootLayer = moduleLayerClass.getMethod("boot").invoke(null);
            return bootLayer != null;
        } catch (Exception e) {
            return false;
        }
    }
    
    private static void analyzeClasspath() {
        System.out.println("\n=== Classpath Analysis ===");
        
        String classpath = System.getProperty("java.class.path");
        if (classpath != null && !classpath.isEmpty()) {
            String[] classpathEntries = classpath.split(File.pathSeparator);
            System.out.println("Classpath entries (" + classpathEntries.length + "):");
            
            for (int i = 0; i < Math.min(classpathEntries.length, 10); i++) {
                String entry = classpathEntries[i];
                System.out.println("  " + (i + 1) + ": " + entry);
                
                // Analyze entry type
                File entryFile = new File(entry);
                if (entryFile.exists()) {
                    if (entryFile.isDirectory()) {
                        System.out.println("     (directory)");
                    } else if (entry.endsWith(".jar")) {
                        System.out.println("     (JAR file)");
                    }
                } else {
                    System.out.println("     (does not exist)");
                }
            }
            
            if (classpathEntries.length > 10) {
                System.out.println("  ... and " + (classpathEntries.length - 10) + " more");
            }
        } else {
            System.out.println("No classpath specified (empty or null)");
        }
    }
    
    private static void analyzeModulePath() {
        System.out.println("\n=== Module Path Analysis ===");
        
        String modulePath = System.getProperty("jdk.module.path");
        if (modulePath != null && !modulePath.isEmpty()) {
            String[] modulePathEntries = modulePath.split(File.pathSeparator);
            System.out.println("Module path entries (" + modulePathEntries.length + "):");
            
            for (String entry : modulePathEntries) {
                System.out.println("  " + entry);
                
                File entryFile = new File(entry);
                if (entryFile.exists()) {
                    if (entryFile.isDirectory()) {
                        System.out.println("    (module directory)");
                        analyzeModuleDirectory(entryFile);
                    } else if (entry.endsWith(".jar")) {
                        System.out.println("    (modular JAR)");
                    }
                }
            }
        } else {
            System.out.println("No module path specified");
            System.out.println("Running in classpath mode");
        }
        
        // Check for automatic modules
        analyzeAutomaticModules();
    }
    
    private static void analyzeModuleDirectory(File moduleDir) {
        File[] files = moduleDir.listFiles();
        if (files != null) {
            long moduleInfoCount = Arrays.stream(files)
                .filter(f -> f.getName().equals("module-info.class"))
                .count();
            
            if (moduleInfoCount > 0) {
                System.out.println("      Contains module-info.class (explicit module)");
            }
        }
    }
    
    private static void analyzeAutomaticModules() {
        System.out.println("\n=== Automatic Modules Detection ===");
        
        try {
            // Try to get ModuleLayer and analyze modules
            Class<?> moduleLayerClass = Class.forName("java.lang.ModuleLayer");
            Object bootLayer = moduleLayerClass.getMethod("boot").invoke(null);
            
            if (bootLayer != null) {
                // Get modules from boot layer
                Object modules = moduleLayerClass.getMethod("modules").invoke(bootLayer);
                
                if (modules instanceof java.util.Set) {
                    @SuppressWarnings("unchecked")
                    java.util.Set<Object> moduleSet = (java.util.Set<Object>) modules;
                    
                    System.out.println("Boot layer modules: " + moduleSet.size());
                    
                    // Look for automatic modules (simplified detection)
                    int automaticCount = 0;
                    for (Object module : moduleSet) {
                        String moduleName = module.toString();
                        
                        // Heuristic: automatic modules often have names derived from JAR files
                        if (moduleName.contains(".") && !moduleName.startsWith("java.") && !moduleName.startsWith("jdk.")) {
                            automaticCount++;
                            if (automaticCount <= 5) { // Show first 5
                                System.out.println("  Potential automatic module: " + moduleName);
                            }
                        }
                    }
                    
                    if (automaticCount > 5) {
                        System.out.println("  ... and " + (automaticCount - 5) + " more automatic modules");
                    }
                }
            }
            
        } catch (Exception e) {
            System.out.println("Cannot analyze modules (pre-JDK 9 or other error): " + e.getMessage());
        }
    }
    
    private static void demonstrateClasspathBehavior() {
        System.out.println("\n=== Classpath Loading Behavior ===");
        
        // Test standard library classes
        testClassLoading("java.lang.String", "JDK core class");
        testClassLoading("java.util.ArrayList", "JDK collection class");
        testClassLoading("junit.framework.TestCase", "External library (if present)");
        
        // Test current application class
        testClassLoading(Example73_ModulePathVsClasspath.class.getName(), "Current application class");
        
        // Analyze class loader hierarchy
        analyzeClassLoaderHierarchy();
    }
    
    private static void testClassLoading(String className, String description) {
        System.out.println("\nTesting: " + className + " (" + description + ")");
        
        try {
            Class<?> clazz = Class.forName(className);
            ClassLoader loader = clazz.getClassLoader();
            
            System.out.println("  ✓ Successfully loaded");
            System.out.println("  Class loader: " + (loader != null ? loader.getClass().getSimpleName() : "Bootstrap"));
            
            if (loader != null) {
                System.out.println("  Loader details: " + loader.toString());
            }
            
            // Check if it's from a module
            try {
                Object module = clazz.getClass().getMethod("getModule").invoke(clazz);
                if (module != null) {
                    String moduleName = module.getClass().getMethod("getName").invoke(module).toString();
                    System.out.println("  Module: " + moduleName);
                }
            } catch (Exception e) {
                System.out.println("  Module info not available");
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("  ✗ Class not found: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("  ✗ Error loading class: " + e.getMessage());
        }
    }
    
    private static void analyzeClassLoaderHierarchy() {
        System.out.println("\n=== Class Loader Hierarchy ===");
        
        ClassLoader currentLoader = Example73_ModulePathVsClasspath.class.getClassLoader();
        System.out.println("Current class loader hierarchy:");
        
        int level = 0;
        while (currentLoader != null) {
            String indent = "  ".repeat(level);
            System.out.println(indent + level + ": " + currentLoader.getClass().getSimpleName());
            System.out.println(indent + "   " + currentLoader.toString());
            
            currentLoader = currentLoader.getParent();
            level++;
            
            if (level > 10) { // Prevent infinite loops
                System.out.println(indent + "... (truncated)");
                break;
            }
        }
        
        System.out.println("  ".repeat(level) + level + ": Bootstrap ClassLoader (null)");
    }
    
    private static void explainModulePathPrecedence() {
        System.out.println("\n=== Module Path vs Classpath Precedence ===");
        
        System.out.println("Class loading order in JDK 11:");
        System.out.println("  1. Bootstrap classes (JDK internal)");
        System.out.println("  2. Platform modules (java.* and jdk.*)");
        System.out.println("  3. Application modules (from module path)");
        System.out.println("  4. Automatic modules (JARs on module path without module-info)");
        System.out.println("  5. Classpath (traditional JAR/class files)");
        
        System.out.println("\nKey differences:");
        System.out.println("  • Module path JARs become automatic modules");
        System.out.println("  • Automatic modules can read all other modules");
        System.out.println("  • Classpath JARs remain in unnamed module");
        System.out.println("  • Unnamed module can read all named modules");
        System.out.println("  • Named modules cannot read unnamed module (without requires)");
        
        demonstratePrecedenceExample();
    }
    
    private static void demonstratePrecedenceExample() {
        System.out.println("\n=== Precedence Example ===");
        
        System.out.println("Scenario: Same class on both module path and classpath");
        System.out.println("  Module path: com.example.MyClass (version 2.0)");
        System.out.println("  Classpath:   com.example.MyClass (version 1.0)");
        System.out.println("  Result: Module path version (2.0) is loaded");
        System.out.println("  Reason: Module path has higher precedence");
        
        System.out.println("\nScenario: Dependency resolution");
        System.out.println("  Application requires: com.google.gson");
        System.out.println("  Module path: gson-2.8.jar (becomes automatic module)");
        System.out.println("  Classpath:   gson-2.6.jar");
        System.out.println("  Result: Version 2.8 from module path is used");
        
        System.out.println("\nScenario: Split packages");
        System.out.println("  Package com.example exists in both:");
        System.out.println("  - Named module: com.myapp");
        System.out.println("  - Classpath JAR");
        System.out.println("  Result: Split package error - JVM may fail to start");
    }
    
    private static void showClassLoadingDifferences() {
        System.out.println("\n=== Class Loading Differences ===");
        
        System.out.println("Java 8 Behavior:");
        System.out.println("  • Single flat classpath");
        System.out.println("  • First-found wins for duplicate classes");
        System.out.println("  • All packages accessible to all classes");
        System.out.println("  • No visibility restrictions");
        
        System.out.println("\nJDK 11 Module System Behavior:");
        System.out.println("  • Hierarchical module system");
        System.out.println("  • Strong encapsulation by default");
        System.out.println("  • Explicit dependencies (requires)");
        System.out.println("  • Controlled exports (exports/opens)");
        
        // Demonstrate visibility differences
        demonstrateVisibilityDifferences();
    }
    
    private static void demonstrateVisibilityDifferences() {
        System.out.println("\n=== Visibility Differences Example ===");
        
        try {
            // Try to access a package that might have different visibility
            String packageName = "sun.misc";
            System.out.println("Testing access to package: " + packageName);
            
            // Attempt to list classes in the package (this is a simplified test)
            ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
            
            if (systemClassLoader instanceof URLClassLoader) {
                URLClassLoader urlClassLoader = (URLClassLoader) systemClassLoader;
                URL[] urls = urlClassLoader.getURLs();
                System.out.println("  System ClassLoader URLs: " + urls.length);
                
                for (URL url : Arrays.stream(urls).limit(3).toArray(URL[]::new)) {
                    System.out.println("    " + url);
                }
                
                if (urls.length > 3) {
                    System.out.println("    ... and " + (urls.length - 3) + " more");
                }
            } else {
                System.out.println("  System ClassLoader type: " + systemClassLoader.getClass().getSimpleName());
                System.out.println("  Not URLClassLoader - module system in use");
            }
            
        } catch (Exception e) {
            System.out.println("  Error analyzing class loader: " + e.getMessage());
        }
    }
    
    private static void demonstrateResourceLoading() {
        System.out.println("\n=== Resource Loading Differences ===");
        
        // Test resource loading from different locations
        testResourceLoading("/java/lang/String.class", "JDK class file");
        testResourceLoading("META-INF/MANIFEST.MF", "JAR manifest");
        testResourceLoading("module-info.class", "Module descriptor");
        
        // Show resource loading strategies
        showResourceLoadingStrategies();
    }
    
    private static void testResourceLoading(String resourcePath, String description) {
        System.out.println("\nTesting resource: " + resourcePath + " (" + description + ")");
        
        // Try different ways to load the resource
        ClassLoader[] loaders = {
            Thread.currentThread().getContextClassLoader(),
            Example73_ModulePathVsClasspath.class.getClassLoader(),
            ClassLoader.getSystemClassLoader()
        };
        
        String[] loaderNames = {
            "Context ClassLoader",
            "Class ClassLoader", 
            "System ClassLoader"
        };
        
        for (int i = 0; i < loaders.length; i++) {
            ClassLoader loader = loaders[i];
            String loaderName = loaderNames[i];
            
            if (loader != null) {
                URL resource = loader.getResource(resourcePath);
                System.out.println("  " + loaderName + ": " + 
                                 (resource != null ? "Found (" + resource + ")" : "Not found"));
            } else {
                System.out.println("  " + loaderName + ": null");
            }
        }
    }
    
    private static void showResourceLoadingStrategies() {
        System.out.println("\n=== Resource Loading Strategies ===");
        
        System.out.println("Best practices for resource loading:");
        
        System.out.println("\n1. Use Class.getResource() for resources in same module:");
        System.out.println("   URL resource = MyClass.class.getResource(\"/config.properties\");");
        
        System.out.println("\n2. Use Module.getResourceAsStream() for explicit module access:");
        System.out.println("   Module module = MyClass.class.getModule();");
        System.out.println("   InputStream is = module.getResourceAsStream(\"config.properties\");");
        
        System.out.println("\n3. Use ClassLoader for classpath resources:");
        System.out.println("   ClassLoader loader = Thread.currentThread().getContextClassLoader();");
        System.out.println("   URL resource = loader.getResource(\"config.properties\");");
        
        System.out.println("\n4. Handle both module and classpath scenarios:");
        System.out.println("   URL resource = MyClass.class.getResource(\"/config.properties\");");
        System.out.println("   if (resource == null) {");
        System.out.println("       resource = ClassLoader.getSystemResource(\"config.properties\");");
        System.out.println("   }");
        
        System.out.println("\nMigration considerations:");
        System.out.println("  • Test resource loading in both module and classpath modes");
        System.out.println("  • Use relative paths when possible");
        System.out.println("  • Consider using ServiceLoader for plugin architectures");
        System.out.println("  • Be aware of split package issues");
        System.out.println("  • Test with different deployment configurations");
    }
}