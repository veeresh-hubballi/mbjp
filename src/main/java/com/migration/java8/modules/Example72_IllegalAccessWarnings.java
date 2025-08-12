package com.migration.java8.modules;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * BREAKING CHANGE TYPE: Warning/Behavioral
 * 
 * JAVA 8 BEHAVIOR: No warnings for accessing internal JDK APIs
 * JDK 11 BEHAVIOR: Illegal access warnings printed to stderr, future removal planned
 * 
 * ERROR TYPE: Warning message
 * ERROR MESSAGE: WARNING: Illegal reflective access by ... to field/method ...
 * 
 * MIGRATION FIX: Use --illegal-access=deny to enforce, migrate to public APIs
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example72_IllegalAccessWarnings {
    
    public static void main(String[] args) {
        System.out.println("=== Illegal Access Warnings Demonstration ===");
        
        demonstrateWarningScenarios();
        testAccessModes();
        showWarningSuppressionOptions();
        demonstrateDetectionStrategies();
    }
    
    private static void demonstrateWarningScenarios() {
        System.out.println("\nScenario 1: Accessing String internals");
        accessStringInternals();
        
        System.out.println("\nScenario 2: Accessing Thread internals");
        accessThreadInternals();
        
        System.out.println("\nScenario 3: Accessing system internals");
        accessSystemInternals();
        
        System.out.println("\nScenario 4: Accessing collection internals");
        accessCollectionInternals();
    }
    
    private static void accessStringInternals() {
        try {
            String testString = "Test String";
            System.out.println("Attempting to access String.value field...");
            
            // This will trigger warning in JDK 11 (first time only)
            Field valueField = String.class.getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(testString);
            
            System.out.println("✓ Successfully accessed String internals");
            System.out.println("  Value type: " + value.getClass().getSimpleName());
            System.out.println("  Note: Warning may appear in stderr");
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access String internals: " + e.getMessage());
        }
    }
    
    private static void accessThreadInternals() {
        try {
            Thread currentThread = Thread.currentThread();
            System.out.println("Attempting to access Thread internal fields...");
            
            // Look for threadLocals field
            Field threadLocalsField = Thread.class.getDeclaredField("threadLocals");
            threadLocalsField.setAccessible(true);
            Object threadLocals = threadLocalsField.get(currentThread);
            
            System.out.println("✓ Successfully accessed Thread.threadLocals");
            System.out.println("  ThreadLocals: " + (threadLocals != null ? "present" : "null"));
            
        } catch (NoSuchFieldException e) {
            System.out.println("Field 'threadLocals' not found - may vary by JDK version");
        } catch (Exception e) {
            System.out.println("✗ Failed to access Thread internals: " + e.getMessage());
        }
    }
    
    private static void accessSystemInternals() {
        try {
            System.out.println("Attempting to access System.props field...");
            
            Field propsField = System.class.getDeclaredField("props");
            propsField.setAccessible(true);
            java.util.Properties props = (java.util.Properties) propsField.get(null);
            
            System.out.println("✓ Successfully accessed System.props");
            System.out.println("  Properties count: " + props.size());
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access System internals: " + e.getMessage());
        }
    }
    
    private static void accessCollectionInternals() {
        try {
            java.util.ArrayList<String> list = new java.util.ArrayList<>();
            list.add("test1");
            list.add("test2");
            
            System.out.println("Attempting to access ArrayList.elementData field...");
            
            Field elementDataField = java.util.ArrayList.class.getDeclaredField("elementData");
            elementDataField.setAccessible(true);
            Object[] elementData = (Object[]) elementDataField.get(list);
            
            System.out.println("✓ Successfully accessed ArrayList.elementData");
            System.out.println("  Array length: " + elementData.length);
            System.out.println("  List size: " + list.size());
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access ArrayList internals: " + e.getMessage());
        }
    }
    
    private static void testAccessModes() {
        System.out.println("\n=== Illegal Access Control Modes ===");
        
        String illegalAccess = System.getProperty("jdk.module.illegalAccess");
        System.out.println("Current illegal access mode: " + 
                          (illegalAccess != null ? illegalAccess : "default (warn)"));
        
        System.out.println("\nAvailable modes:");
        System.out.println("  warn (default): First illegal access to each package warns");
        System.out.println("  permit: All illegal access permitted (no warnings)");
        System.out.println("  debug: Like warn but with stack trace");
        System.out.println("  deny: All illegal access denied");
        
        // Demonstrate what each mode means
        demonstrateModeEffects();
    }
    
    private static void demonstrateModeEffects() {
        System.out.println("\n=== Mode Effects Demonstration ===");
        
        System.out.println("Mode: warn (default JDK 11)");
        System.out.println("  • First access to each module package prints warning");
        System.out.println("  • Subsequent accesses to same package are silent");
        System.out.println("  • Access still succeeds");
        
        System.out.println("\nMode: permit");
        System.out.println("  • No warnings printed");
        System.out.println("  • All reflective access allowed");
        System.out.println("  • Equivalent to Java 8 behavior");
        
        System.out.println("\nMode: debug");
        System.out.println("  • Warning printed with full stack trace");
        System.out.println("  • Useful for identifying all illegal access points");
        System.out.println("  • Access still succeeds");
        
        System.out.println("\nMode: deny");
        System.out.println("  • All illegal access throws exceptions");
        System.out.println("  • Enforces strict module boundaries");
        System.out.println("  • Preview of future JDK behavior");
        
        // Test current behavior
        testCurrentAccessBehavior();
    }
    
    private static void testCurrentAccessBehavior() {
        System.out.println("\n=== Current Access Behavior Test ===");
        
        try {
            // Access something that should trigger the current policy
            Field field = String.class.getDeclaredField("value");
            field.setAccessible(true);
            
            String testStr = "Hello";
            Object value = field.get(testStr);
            
            System.out.println("✓ Reflective access succeeded");
            System.out.println("  This indicates mode is: warn, permit, or debug");
            System.out.println("  Check stderr for warning messages");
            
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("module")) {
                System.out.println("✗ Reflective access denied");
                System.out.println("  This indicates mode is: deny");
                System.out.println("  Or --add-opens is required");
            } else {
                System.out.println("✗ Unexpected error: " + e.getMessage());
            }
        }
    }
    
    private static void showWarningSuppressionOptions() {
        System.out.println("\n=== Warning Suppression Options ===");
        
        System.out.println("JVM Options to control illegal access:");
        
        System.out.println("\n1. Suppress all warnings:");
        System.out.println("   --illegal-access=permit");
        System.out.println("   Effect: No warnings, access allowed (Java 8 behavior)");
        
        System.out.println("\n2. Enable debug information:");
        System.out.println("   --illegal-access=debug");
        System.out.println("   Effect: Warnings with stack traces");
        
        System.out.println("\n3. Enforce strict access:");
        System.out.println("   --illegal-access=deny");
        System.out.println("   Effect: Exceptions thrown for illegal access");
        
        System.out.println("\n4. Selective opening:");
        System.out.println("   --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("   --add-opens java.base/java.util=ALL-UNNAMED");
        System.out.println("   Effect: Allow specific package access");
        
        System.out.println("\n5. Export specific packages:");
        System.out.println("   --add-exports java.base/sun.misc=ALL-UNNAMED");
        System.out.println("   Effect: Make internal packages accessible");
        
        demonstrateGradualMigration();
    }
    
    private static void demonstrateGradualMigration() {
        System.out.println("\n=== Gradual Migration Strategy ===");
        
        System.out.println("Phase 1: Identify (JDK 11 with default settings)");
        System.out.println("  • Run application normally");
        System.out.println("  • Collect warning messages from stderr");
        System.out.println("  • Document all illegal access points");
        
        System.out.println("\nPhase 2: Analyze (JDK 11 with debug mode)");
        System.out.println("  • Run with --illegal-access=debug");
        System.out.println("  • Get full stack traces for each access");
        System.out.println("  • Prioritize based on criticality");
        
        System.out.println("\nPhase 3: Migrate (Gradual replacement)");
        System.out.println("  • Replace with public API alternatives where possible");
        System.out.println("  • Use --add-opens for remaining cases");
        System.out.println("  • Test thoroughly with each change");
        
        System.out.println("\nPhase 4: Validate (Strict mode testing)");
        System.out.println("  • Test with --illegal-access=deny");
        System.out.println("  • Ensure no exceptions thrown");
        System.out.println("  • Prepare for future JDK versions");
        
        showMigrationExample();
    }
    
    private static void showMigrationExample() {
        System.out.println("\n=== Migration Example ===");
        
        System.out.println("BEFORE (causes warnings in JDK 11):");
        System.out.println("```java");
        System.out.println("Field valueField = String.class.getDeclaredField(\"value\");");
        System.out.println("valueField.setAccessible(true);");
        System.out.println("Object value = valueField.get(str);");
        System.out.println("return value instanceof char[];");
        System.out.println("```");
        
        System.out.println("\nAFTER (migration options):");
        System.out.println("Option 1 - Public API:");
        System.out.println("```java");
        System.out.println("// Use public methods instead");
        System.out.println("return str.length() > 0; // or other public API");
        System.out.println("```");
        
        System.out.println("\nOption 2 - JVM flags:");
        System.out.println("```bash");
        System.out.println("java --add-opens java.base/java.lang=ALL-UNNAMED MyApp");
        System.out.println("```");
        
        System.out.println("\nOption 3 - Conditional access:");
        System.out.println("```java");
        System.out.println("try {");
        System.out.println("    Field valueField = String.class.getDeclaredField(\"value\");");
        System.out.println("    valueField.setAccessible(true);");
        System.out.println("    // ... use reflection");
        System.out.println("} catch (InaccessibleObjectException e) {");
        System.out.println("    // Fallback to public API");
        System.out.println("    return fallbackImplementation(str);");
        System.out.println("}");
        System.out.println("```");
    }
    
    private static void demonstrateDetectionStrategies() {
        System.out.println("\n=== Detection Strategies ===");
        
        System.out.println("1. Runtime Detection:");
        System.out.println("   • Monitor stderr for WARNING messages");
        System.out.println("   • Use logging frameworks to capture warnings");
        System.out.println("   • Implement custom error handlers");
        
        System.out.println("\n2. Static Analysis:");
        System.out.println("   • Use jdeps tool: jdeps --jdk-internals myapp.jar");
        System.out.println("   • IDE warnings for deprecated/internal APIs");
        System.out.println("   • Custom lint rules for reflection patterns");
        
        System.out.println("\n3. Testing Approaches:");
        System.out.println("   • Automated tests with different illegal-access modes");
        System.out.println("   • CI/CD pipeline with strict mode validation");
        System.out.println("   • Regular testing with latest JDK previews");
        
        System.out.println("\n4. Monitoring in Production:");
        System.out.println("   • Log warning messages");
        System.out.println("   • Alert on illegal access patterns");
        System.out.println("   • Track migration progress");
        
        // Demonstrate warning capture
        demonstrateWarningCapture();
    }
    
    private static void demonstrateWarningCapture() {
        System.out.println("\n=== Warning Capture Example ===");
        
        System.out.println("To capture illegal access warnings:");
        System.out.println("```java");
        System.out.println("// Redirect stderr to capture warnings");
        System.out.println("PrintStream originalErr = System.err;");
        System.out.println("ByteArrayOutputStream baos = new ByteArrayOutputStream();");
        System.out.println("System.setErr(new PrintStream(baos));");
        System.out.println("");
        System.out.println("try {");
        System.out.println("    // Perform operations that might warn");
        System.out.println("    performReflectiveOperations();");
        System.out.println("} finally {");
        System.out.println("    System.setErr(originalErr);");
        System.out.println("    String warnings = baos.toString();");
        System.out.println("    if (!warnings.isEmpty()) {");
        System.out.println("        logger.warn(\"Illegal access detected: \" + warnings);");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nCommand line detection:");
        System.out.println("```bash");
        System.out.println("# Redirect stderr to file for analysis");
        System.out.println("java MyApp 2>warnings.log");
        System.out.println("");
        System.out.println("# Filter for illegal access warnings");
        System.out.println("grep \"WARNING.*Illegal reflective access\" warnings.log");
        System.out.println("```");
    }
}