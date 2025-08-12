package com.migration.java8.modules;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: All code runs in single global namespace
 * JDK 11 BEHAVIOR: Classpath code runs in unnamed module with different visibility rules
 * 
 * ERROR TYPE: IllegalAccessError, ClassNotFoundException
 * ERROR MESSAGE: class is not accessible, module does not export package
 * 
 * MIGRATION FIX: Understand unnamed module behavior, use --add-reads and --add-exports
 * EFFORT LEVEL: Moderate
 */
public class Example81_UnnamedModuleInteractions {
    
    public static void main(String[] args) {
        explainUnnamedModule();
        demonstrateVisibilityRules();
        showModuleInteractions();
        provideWorkarounds();
    }
    
    private static void explainUnnamedModule() {
        System.out.println("=== Unnamed Module Explained ===");
        
        System.out.println("What is the unnamed module?");
        System.out.println("  • Container for all code on the classpath");
        System.out.println("  • Has no name (hence 'unnamed')");
        System.out.println("  • Provides backward compatibility for non-modular code");
        System.out.println("  • All packages are exported to other unnamed modules");
        
        System.out.println("\nUnnamed module characteristics:");
        System.out.println("  • Can read all named modules");
        System.out.println("  • Can read all other unnamed modules");
        System.out.println("  • Cannot be read by named modules (by default)");
        System.out.println("  • All packages are implicitly exported");
        
        System.out.println("\nModule types comparison:");
        System.out.printf("%-15s %-15s %-15s %-20s%n", "Module Type", "Location", "Readable By", "Can Read");
        System.out.println("─".repeat(65));
        System.out.printf("%-15s %-15s %-15s %-20s%n", "Named", "Module path", "Named modules", "Required modules");
        System.out.printf("%-15s %-15s %-15s %-20s%n", "Automatic", "Module path", "All modules", "All modules");
        System.out.printf("%-15s %-15s %-15s %-20s%n", "Unnamed", "Classpath", "Unnamed only", "All modules");
        
        analyzeCurrentModule();
    }
    
    private static void analyzeCurrentModule() {
        System.out.println("\n=== Current Module Analysis ===");
        
        Class<?> currentClass = Example81_UnnamedModuleInteractions.class;
        
        try {
            // Get module information (JDK 9+ feature)
            Object module = currentClass.getModule();
            
            if (module != null) {
                // Get module name
                String moduleName = (String) module.getClass().getMethod("getName").invoke(module);
                
                System.out.println("Current class module:");
                System.out.println("  Module name: " + (moduleName != null ? moduleName : "(unnamed)"));
                System.out.println("  Is named: " + (moduleName != null));
                System.out.println("  Is unnamed: " + (moduleName == null));
                
                // Check if it's the unnamed module
                boolean isUnnamed = (Boolean) module.getClass().getMethod("isNamed").invoke(module);
                System.out.println("  Module.isNamed(): " + isUnnamed);
                
                // Get class loader
                ClassLoader classLoader = currentClass.getClassLoader();
                System.out.println("  Class loader: " + (classLoader != null ? classLoader.getClass().getSimpleName() : "Bootstrap"));
                
                analyzeModuleCapabilities(module);
                
            } else {
                System.out.println("No module information available (pre-JDK 9)");
            }
            
        } catch (Exception e) {
            System.out.println("Error analyzing module: " + e.getMessage());
        }
    }
    
    private static void analyzeModuleCapabilities(Object module) {
        try {
            System.out.println("\n  Module capabilities:");
            
            // Check if module can read java.base
            Object javaBaseModule = String.class.getModule();
            boolean canReadJavaBase = (Boolean) module.getClass()
                .getMethod("canRead", module.getClass())
                .invoke(module, javaBaseModule);
            System.out.println("    Can read java.base: " + canReadJavaBase);
            
            // Check package exports (simplified)
            String packageName = Example81_UnnamedModuleInteractions.class.getPackage().getName();
            boolean isExported = (Boolean) module.getClass()
                .getMethod("isExported", String.class)
                .invoke(module, packageName);
            System.out.println("    Package '" + packageName + "' exported: " + isExported);
            
        } catch (Exception e) {
            System.out.println("    Could not analyze module capabilities: " + e.getMessage());
        }
    }
    
    private static void demonstrateVisibilityRules() {
        System.out.println("\n=== Visibility Rules Demonstration ===");
        
        System.out.println("Testing access to various modules/packages:");
        
        // Test access to JDK modules
        testModuleAccess("java.base", "java.lang.String");
        testModuleAccess("java.logging", "java.util.logging.Logger");
        testModuleAccess("java.sql", "java.sql.Connection");
        
        // Test access to internal packages
        testInternalPackageAccess();
    }
    
    private static void testModuleAccess(String moduleName, String className) {
        System.out.println("\nTesting access to " + moduleName + ":");
        
        try {
            Class<?> clazz = Class.forName(className);
            System.out.println("  ✓ Can access " + className);
            
            // Get module information
            Object module = clazz.getModule();
            if (module != null) {
                String actualModuleName = (String) module.getClass().getMethod("getName").invoke(module);
                System.out.println("    Module: " + actualModuleName);
                
                // Check if our module can read this module
                Object ourModule = Example81_UnnamedModuleInteractions.class.getModule();
                boolean canRead = (Boolean) ourModule.getClass()
                    .getMethod("canRead", module.getClass())
                    .invoke(ourModule, module);
                System.out.println("    Can read from unnamed module: " + canRead);
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("  ✗ Cannot access " + className + " (not available)");
        } catch (Exception e) {
            System.out.println("  ✗ Error accessing " + className + ": " + e.getMessage());
        }
    }
    
    private static void testInternalPackageAccess() {
        System.out.println("\nTesting access to internal packages:");
        
        String[] internalClasses = {
            "sun.misc.Unsafe",
            "com.sun.management.VMOption",
        };
        
        for (String className : internalClasses) {
            try {
                Class<?> clazz = Class.forName(className);
                System.out.println("  ✓ Can load " + className);
                
                // Try to access the class
                try {
                    Object instance = null;
                    // For Unsafe, try to get instance
                    if (className.equals("sun.misc.Unsafe")) {
                        java.lang.reflect.Field theUnsafe = clazz.getDeclaredField("theUnsafe");
                        theUnsafe.setAccessible(true);
                        instance = theUnsafe.get(null);
                        System.out.println("    ✓ Can access Unsafe instance");
                    }
                } catch (Exception e) {
                    System.out.println("    ✗ Cannot access internals: " + e.getClass().getSimpleName());
                }
                
            } catch (ClassNotFoundException e) {
                System.out.println("  ✗ Cannot load " + className);
            }
        }
    }
    
    private static void showModuleInteractions() {
        System.out.println("\n=== Module Interaction Scenarios ===");
        
        System.out.println("1. Unnamed module → Named module:");
        System.out.println("   ✓ Can access exported packages from named modules");
        System.out.println("   ✗ Cannot access non-exported packages");
        System.out.println("   Example: Can use java.lang.String (exported from java.base)");
        
        System.out.println("\n2. Named module → Unnamed module:");
        System.out.println("   ✗ Cannot read unnamed module by default");
        System.out.println("   Solution: Use --add-reads to allow access");
        System.out.println("   Example: --add-reads com.mymodule=ALL-UNNAMED");
        
        System.out.println("\n3. Unnamed module → Automatic module:");
        System.out.println("   ✓ Can access all packages from automatic modules");
        System.out.println("   ✓ Automatic modules export all packages");
        System.out.println("   Example: Can use any class from JAR on module path");
        
        System.out.println("\n4. Automatic module → Unnamed module:");
        System.out.println("   ✓ Can access unnamed module packages");
        System.out.println("   ✓ Automatic modules can read all modules");
        
        System.out.println("\n5. Unnamed module → Unnamed module:");
        System.out.println("   ✓ Full access (traditional classpath behavior)");
        System.out.println("   ✓ All packages visible to each other");
        
        demonstrateInteractionExample();
    }
    
    private static void demonstrateInteractionExample() {
        System.out.println("\n=== Interaction Example ===");
        
        System.out.println("Scenario: Mixed deployment");
        System.out.println("  • com.myapp.core (named module on module path)");
        System.out.println("  • legacy-library.jar (unnamed module on classpath)");
        System.out.println("  • apache-commons.jar (automatic module on module path)");
        
        System.out.println("\ncom.myapp.core module-info.java:");
        System.out.println("```java");
        System.out.println("module com.myapp.core {");
        System.out.println("    requires commons.lang3;  // Automatic module - OK");
        System.out.println("    // Cannot require unnamed module directly");
        System.out.println("    ");
        System.out.println("    exports com.myapp.core.api;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nProblems that can occur:");
        System.out.println("  ✗ Named module cannot access legacy-library.jar");
        System.out.println("  ✗ legacy-library.jar cannot be declared in requires");
        System.out.println("  ✓ Both can access apache-commons.jar");
        
        System.out.println("\nSolutions:");
        System.out.println("  1. Move legacy-library.jar to module path (becomes automatic)");
        System.out.println("  2. Use --add-reads com.myapp.core=ALL-UNNAMED");
        System.out.println("  3. Migrate legacy-library.jar to named module");
        System.out.println("  4. Keep all code on classpath (unnamed modules)");
    }
    
    private static void provideWorkarounds() {
        System.out.println("\n=== Unnamed Module Workarounds ===");
        
        System.out.println("1. Enable named module to read unnamed module:");
        System.out.println("   --add-reads com.mymodule=ALL-UNNAMED");
        System.out.println("   Effect: Named module can access classpath code");
        
        System.out.println("\n2. Export unnamed module packages to named modules:");
        System.out.println("   --add-exports ALL-UNNAMED/com.legacy.package=com.mymodule");
        System.out.println("   Effect: Named module can access specific classpath packages");
        
        System.out.println("\n3. Open unnamed module packages for reflection:");
        System.out.println("   --add-opens ALL-UNNAMED/com.legacy.package=com.mymodule");
        System.out.println("   Effect: Named module can use reflection on classpath code");
        
        System.out.println("\n4. Multiple flags combination:");
        System.out.println("   java --add-reads com.mymodule=ALL-UNNAMED \\");
        System.out.println("        --add-exports ALL-UNNAMED/com.legacy=com.mymodule \\");
        System.out.println("        --module-path mods \\");
        System.out.println("        --module com.mymodule/com.mymodule.Main");
        
        System.out.println("\n5. Gradual migration strategy:");
        System.out.println("   Phase 1: Keep everything on classpath (all unnamed)");
        System.out.println("   Phase 2: Move stable libraries to module path (automatic)");
        System.out.println("   Phase 3: Create named modules for new code");
        System.out.println("   Phase 4: Migrate legacy code to named modules");
        
        showBestPractices();
    }
    
    private static void showBestPractices() {
        System.out.println("\n=== Best Practices ===");
        
        System.out.println("Design considerations:");
        System.out.println("  • Plan module boundaries early in development");
        System.out.println("  • Minimize dependencies between unnamed and named modules");
        System.out.println("  • Use automatic modules as stepping stone");
        System.out.println("  • Test with both classpath and module path deployments");
        
        System.out.println("\nMigration approach:");
        System.out.println("  • Start with mixed deployment (classpath + module path)");
        System.out.println("  • Gradually move JARs from classpath to module path");
        System.out.println("  • Add module-info.java to create named modules");
        System.out.println("  • Remove --add-reads flags as dependencies become modular");
        
        System.out.println("\nTesting strategy:");
        System.out.println("  • Test with pure classpath deployment");
        System.out.println("  • Test with mixed classpath/module path");
        System.out.println("  • Test with pure module path deployment");
        System.out.println("  • Verify access patterns work in all scenarios");
        
        System.out.println("\nDeployment options:");
        System.out.println("  Traditional: java -cp app.jar:lib/* com.myapp.Main");
        System.out.println("  Mixed: java -cp legacy.jar --module-path mods --module com.myapp");
        System.out.println("  Modular: java --module-path mods --module com.myapp");
        
        System.out.println("\nMonitoring:");
        System.out.println("  • Use --show-module-resolution to debug module loading");
        System.out.println("  • Monitor for IllegalAccessError exceptions");
        System.out.println("  • Check module readability with jdeps");
        System.out.println("  • Validate service loading works correctly");
    }
}