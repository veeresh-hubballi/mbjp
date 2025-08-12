package com.migration.java8.modules;

/**
 * BREAKING CHANGE TYPE: Access Restriction
 * 
 * JAVA 8 BEHAVIOR: All public classes accessible regardless of package
 * JDK 11 BEHAVIOR: Requires --add-exports to access internal packages from other modules
 * 
 * ERROR TYPE: IllegalAccessError
 * ERROR MESSAGE: package is not accessible (package is not exported from module)
 * 
 * MIGRATION FIX: Use --add-exports JVM flag or redesign to use public APIs
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example77_AddExportsRequirements {
    
    public static void main(String[] args) {
        demonstrateExportConcept();
        showCommonExportScenarios();
        explainAddExportsFlag();
        provideMigrationGuidance();
    }
    
    private static void demonstrateExportConcept() {
        System.out.println("=== Module Export Concept ===");
        
        System.out.println("Module encapsulation principle:");
        System.out.println("  • Modules only export explicitly declared packages");
        System.out.println("  • Internal packages are not accessible from outside");
        System.out.println("  • Requires explicit 'exports' in module-info.java");
        System.out.println("  • Or --add-exports JVM flag for emergency access");
        
        System.out.println("\nExample module structure:");
        System.out.println("  com.myapp/");
        System.out.println("    ├── com.myapp.api/        (exported)");
        System.out.println("    ├── com.myapp.impl/       (internal)");
        System.out.println("    └── com.myapp.util/       (internal)");
        
        System.out.println("\nmodule-info.java:");
        System.out.println("```java");
        System.out.println("module com.myapp {");
        System.out.println("    exports com.myapp.api;     // Accessible to all");
        System.out.println("    // com.myapp.impl is NOT exported - internal only");
        System.out.println("    // com.myapp.util is NOT exported - internal only");
        System.out.println("}");
        System.out.println("```");
    }
    
    private static void showCommonExportScenarios() {
        System.out.println("\n=== Common Export Scenarios ===");
        
        System.out.println("1. JDK Internal Packages:");
        System.out.println("   Problem: Accessing sun.misc.Unsafe");
        System.out.println("   Solution: --add-exports java.base/sun.misc=ALL-UNNAMED");
        System.out.println("   Better: Use VarHandle or MethodHandles instead");
        
        System.out.println("\n2. XML Processing Internals:");
        System.out.println("   Problem: Accessing com.sun.org.apache.xml.internal");
        System.out.println("   Solution: --add-exports java.xml/com.sun.org.apache.xml.internal.utils=ALL-UNNAMED");
        System.out.println("   Better: Use public javax.xml APIs");
        
        System.out.println("\n3. Compiler Internals:");
        System.out.println("   Problem: Accessing com.sun.tools.javac");
        System.out.println("   Solution: --add-exports jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED");
        System.out.println("   Better: Use javax.tools.JavaCompiler API");
        
        System.out.println("\n4. Management Internals:");
        System.out.println("   Problem: Accessing com.sun.management internal classes");
        System.out.println("   Solution: --add-exports jdk.management/com.sun.management.internal=ALL-UNNAMED");
        System.out.println("   Better: Use java.lang.management APIs");
        
        demonstrateAccessAttempt();
    }
    
    private static void demonstrateAccessAttempt() {
        System.out.println("\n=== Access Attempt Demonstration ===");
        
        // Try to access some internal package that might be restricted
        testPackageAccess("sun.misc", "Unsafe");
        testPackageAccess("com.sun.management", "VMManagement"); 
        testPackageAccess("jdk.internal.misc", "Unsafe");
    }
    
    private static void testPackageAccess(String packageName, String className) {
        System.out.println("\nTesting access to " + packageName + "." + className + ":");
        
        try {
            String fullClassName = packageName + "." + className;
            Class<?> clazz = Class.forName(fullClassName);
            
            System.out.println("  ✓ Class loaded successfully");
            System.out.println("  Class: " + clazz.getName());
            
            // Try to get the module information
            try {
                Object module = clazz.getModule();
                if (module != null) {
                    String moduleName = (String) module.getClass().getMethod("getName").invoke(module);
                    System.out.println("  Module: " + moduleName);
                    
                    // Check if package is exported
                    boolean exported = (Boolean) module.getClass()
                        .getMethod("isExported", String.class)
                        .invoke(module, packageName);
                    System.out.println("  Package exported: " + exported);
                }
            } catch (Exception e) {
                System.out.println("  Module info not accessible");
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("  ✗ Class not found: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("  ✗ Access error: " + e.getClass().getSimpleName());
            System.out.println("    Message: " + e.getMessage());
            
            if (e.getMessage() != null && e.getMessage().contains("not exported")) {
                System.out.println("    This indicates a module export restriction");
                System.out.println("    Solution: Use --add-exports flag");
            }
        }
    }
    
    private static void explainAddExportsFlag() {
        System.out.println("\n=== --add-exports Flag Explanation ===");
        
        System.out.println("Syntax:");
        System.out.println("  --add-exports <source-module>/<package>=<target-module>");
        
        System.out.println("\nCommon patterns:");
        System.out.println("  --add-exports java.base/sun.misc=ALL-UNNAMED");
        System.out.println("  --add-exports java.xml/com.sun.org.apache.xml.internal.utils=com.myapp");
        System.out.println("  --add-exports jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED");
        
        System.out.println("\nParameters:");
        System.out.println("  source-module: Module containing the package");
        System.out.println("  package: Package to export");
        System.out.println("  target-module: Module that needs access (or ALL-UNNAMED)");
        
        System.out.println("\nALL-UNNAMED meaning:");
        System.out.println("  • Represents the unnamed module (classpath)");
        System.out.println("  • Use when your code runs on classpath");
        System.out.println("  • Most common for legacy applications");
        
        System.out.println("\nSpecific module targeting:");
        System.out.println("  --add-exports java.base/sun.misc=com.myapp.core");
        System.out.println("  • More secure than ALL-UNNAMED");
        System.out.println("  • Only specified module gets access");
        System.out.println("  • Recommended for modular applications");
        
        showExportExamples();
    }
    
    private static void showExportExamples() {
        System.out.println("\n=== Export Examples by Use Case ===");
        
        System.out.println("1. Legacy Reflection Code:");
        System.out.println("   Issue: Accessing sun.misc.Unsafe for memory operations");
        System.out.println("   Flag: --add-exports java.base/sun.misc=ALL-UNNAMED");
        System.out.println("   Usage: java --add-exports java.base/sun.misc=ALL-UNNAMED MyApp");
        
        System.out.println("\n2. XML Processing:");
        System.out.println("   Issue: Using internal XML utilities");
        System.out.println("   Flag: --add-exports java.xml/com.sun.org.apache.xml.internal.utils=ALL-UNNAMED");
        System.out.println("   Alternative: Use public javax.xml.* APIs");
        
        System.out.println("\n3. Compiler Access:");
        System.out.println("   Issue: Dynamic compilation using javac internals");
        System.out.println("   Flag: --add-exports jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED");
        System.out.println("   Alternative: Use javax.tools.JavaCompiler");
        
        System.out.println("\n4. Multiple Packages:");
        System.out.println("   java --add-exports java.base/sun.misc=ALL-UNNAMED \\");
        System.out.println("        --add-exports java.base/sun.reflect=ALL-UNNAMED \\");
        System.out.println("        --add-exports java.xml/com.sun.org.apache.xml.internal.utils=ALL-UNNAMED \\");
        System.out.println("        MyApp");
        
        System.out.println("\n5. Build Tool Configuration:");
        System.out.println("   Maven:");
        System.out.println("   ```xml");
        System.out.println("   <plugin>");
        System.out.println("       <groupId>org.apache.maven.plugins</groupId>");
        System.out.println("       <artifactId>maven-surefire-plugin</artifactId>");
        System.out.println("       <configuration>");
        System.out.println("           <argLine>");
        System.out.println("               --add-exports java.base/sun.misc=ALL-UNNAMED");
        System.out.println("           </argLine>");
        System.out.println("       </configuration>");
        System.out.println("   </plugin>");
        System.out.println("   ```");
    }
    
    private static void provideMigrationGuidance() {
        System.out.println("\n=== Migration Guidance ===");
        
        System.out.println("Step 1: Identify Export Needs");
        System.out.println("  • Run application with JDK 11+");
        System.out.println("  • Look for \"package is not exported\" errors");
        System.out.println("  • Use jdeps to analyze internal API usage:");
        System.out.println("    jdeps --jdk-internals myapp.jar");
        
        System.out.println("\nStep 2: Apply Temporary Fixes");
        System.out.println("  • Add --add-exports flags for immediate functionality");
        System.out.println("  • Test that application works with flags");
        System.out.println("  • Document all required flags");
        
        System.out.println("\nStep 3: Plan Long-term Migration");
        System.out.println("  • Research public API alternatives");
        System.out.println("  • Prioritize by usage frequency and importance");
        System.out.println("  • Create migration timeline");
        
        System.out.println("\nStep 4: Implement Alternatives");
        System.out.println("  • Replace internal API usage with public APIs");
        System.out.println("  • Use feature flags for gradual migration");  
        System.out.println("  • Test thoroughly with new implementations");
        
        System.out.println("\nStep 5: Remove Export Flags");
        System.out.println("  • Remove --add-exports flags one by one");
        System.out.println("  • Test after each removal");
        System.out.println("  • Ensure no runtime failures");
        
        showAlternativeApproaches();
    }
    
    private static void showAlternativeApproaches() {
        System.out.println("\n=== Alternative Approaches ===");
        
        System.out.println("Instead of --add-exports, consider:");
        
        System.out.println("\n1. Public API Replacement");
        System.out.println("   Before: sun.misc.Unsafe.compareAndSwapInt()");
        System.out.println("   After:  VarHandle.compareAndSet()");
        
        System.out.println("\n2. Library Updates");
        System.out.println("   • Update to newer library versions");
        System.out.println("   • Newer versions often have JDK 11+ support");
        System.out.println("   • May eliminate need for internal API access");
        
        System.out.println("\n3. Conditional Access");
        System.out.println("```java");
        System.out.println("try {");
        System.out.println("    // Try to access internal API");
        System.out.println("    Class<?> unsafeClass = Class.forName(\"sun.misc.Unsafe\");");
        System.out.println("    // Use unsafe operations");
        System.out.println("} catch (ClassNotFoundException | IllegalAccessException e) {");
        System.out.println("    // Fallback to public API");
        System.out.println("    usePublicAPIAlternative();");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n4. JVM Version Detection");
        System.out.println("```java");
        System.out.println("String javaVersion = System.getProperty(\"java.version\");");
        System.out.println("if (javaVersion.startsWith(\"1.8\")) {");
        System.out.println("    useJava8Approach();");
        System.out.println("} else {");
        System.out.println("    useJava11PlusApproach();");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nBest Practices:");
        System.out.println("  • Minimize use of --add-exports flags");
        System.out.println("  • Document why each flag is needed");
        System.out.println("  • Plan migration away from internal APIs");
        System.out.println("  • Test with strict module enforcement (--illegal-access=deny)");
        System.out.println("  • Consider modular vs non-modular deployment");
        System.out.println("  • Keep flags in centralized configuration");
    }
}