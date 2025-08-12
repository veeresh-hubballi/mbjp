package com.migration.java8.modules;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * BREAKING CHANGE TYPE: Access Restriction
 * 
 * JAVA 8 BEHAVIOR: Direct access to internal JDK classes and packages allowed
 * JDK 11 BEHAVIOR: Module system restricts access to internal APIs, requires --add-opens or --add-exports
 * 
 * ERROR TYPE: IllegalAccessError, InaccessibleObjectException
 * ERROR MESSAGE: Unable to make field/method accessible: module java.base does not "opens java.lang" to unnamed module
 * 
 * MIGRATION FIX: Use public APIs, add JVM arguments, or refactor to avoid internal API usage
 * EFFORT LEVEL: Moderate to Complex
 */
public class Example71_ModuleAccessRestrictions {
    
    public static void main(String[] args) {
        testStringInternalAccess();
        testSystemInternalAccess();
        testReflectionRestrictions();
        testPackageProtectedAccess();
        showMigrationStrategies();
    }
    
    private static void testStringInternalAccess() {
        System.out.println("=== String Internal Access Test ===");
        
        String testString = "Hello World";
        System.out.println("Testing access to String internals for: \"" + testString + "\"");
        
        try {
            // This worked in Java 8 but requires --add-opens in JDK 11+
            Field valueField = String.class.getDeclaredField("value");
            
            System.out.println("Attempting to access String.value field...");
            valueField.setAccessible(true);
            
            Object value = valueField.get(testString);
            
            if (value instanceof char[]) {
                char[] chars = (char[]) value;
                System.out.println("✓ Success: Accessed char[] with length " + chars.length);
                System.out.println("  Note: This indicates pre-compact strings (Java 8)");
            } else if (value instanceof byte[]) {
                byte[] bytes = (byte[]) value;
                System.out.println("✓ Success: Accessed byte[] with length " + bytes.length);
                System.out.println("  Note: This indicates compact strings (JDK 9+)");
                
                // Try to access coder field
                try {
                    Field coderField = String.class.getDeclaredField("coder");
                    coderField.setAccessible(true);
                    byte coder = coderField.getByte(testString);
                    System.out.println("  Coder: " + coder + " (" + (coder == 0 ? "LATIN-1" : "UTF-16") + ")");
                } catch (Exception e) {
                    System.out.println("  Could not access coder field: " + e.getMessage());
                }
            }
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access String internals: " + e.getClass().getSimpleName());
            System.out.println("  Message: " + e.getMessage());
            System.out.println("  This is expected in JDK 11+ without --add-opens java.base/java.lang=ALL-UNNAMED");
            
            suggestStringAccessAlternatives();
        }
    }
    
    private static void suggestStringAccessAlternatives() {
        System.out.println("\n  Alternative approaches:");
        System.out.println("  1. Use public String methods only");
        System.out.println("  2. Add JVM argument: --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("  3. Use String.isEmpty(), String.length(), etc. for validation");
        System.out.println("  4. Consider if internal access is actually necessary");
    }
    
    private static void testSystemInternalAccess() {
        System.out.println("\n=== System Internal Access Test ===");
        
        try {
            // Try to access System.in field (should work)
            Field inField = System.class.getDeclaredField("in");
            System.out.println("✓ Can access System.in field declaration");
            
            // Try to access internal System fields
            System.out.println("Attempting to access System.props field...");
            Field propsField = System.class.getDeclaredField("props");
            propsField.setAccessible(true);
            
            java.util.Properties props = (java.util.Properties) propsField.get(null);
            System.out.println("✓ Success: Accessed System.props");
            System.out.println("  Properties count: " + props.size());
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access System internals: " + e.getClass().getSimpleName());
            System.out.println("  Message: " + e.getMessage());
            
            // Show alternative
            System.out.println("\n  Alternative: Use System.getProperties() instead");
            java.util.Properties publicProps = System.getProperties();
            System.out.println("  Public properties count: " + publicProps.size());
        }
    }
    
    private static void testReflectionRestrictions() {
        System.out.println("\n=== Reflection Access Restrictions ===");
        
        // Test accessing various internal classes
        String[] restrictedClasses = {
            "sun.misc.Unsafe",
            "sun.nio.ch.DirectBuffer", 
            "java.lang.reflect.AccessibleObject",
            "java.util.concurrent.locks.AbstractQueuedSynchronizer"
        };
        
        for (String className : restrictedClasses) {
            testClassAccess(className);
        }
    }
    
    private static void testClassAccess(String className) {
        System.out.println("\nTesting access to: " + className);
        
        try {
            Class<?> clazz = Class.forName(className);
            System.out.println("  ✓ Class loaded successfully");
            
            // Try to access declared fields
            Field[] fields = clazz.getDeclaredFields();
            System.out.println("  Fields found: " + fields.length);
            
            if (fields.length > 0) {
                Field firstField = fields[0];
                System.out.println("  Trying to access field: " + firstField.getName());
                
                try {
                    firstField.setAccessible(true);
                    System.out.println("  ✓ Field made accessible");
                } catch (Exception e) {
                    System.out.println("  ✗ Cannot make field accessible: " + e.getMessage());
                    suggestReflectionAlternatives(className);
                }
            }
            
            // Try to access declared methods
            Method[] methods = clazz.getDeclaredMethods();
            System.out.println("  Methods found: " + methods.length);
            
            if (methods.length > 0) {
                Method firstMethod = methods[0];
                System.out.println("  Sample method: " + firstMethod.getName());
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("  ✗ Class not found: " + className);
            System.out.println("    This class may have been removed or relocated");
        } catch (Exception e) {
            System.out.println("  ✗ Access error: " + e.getMessage());
        }
    }
    
    private static void suggestReflectionAlternatives(String className) {
        System.out.println("    Alternatives for " + className + ":");
        
        switch (className) {
            case "sun.misc.Unsafe":
                System.out.println("    - Use VarHandle API for memory operations");
                System.out.println("    - Use MethodHandles for method invocation");
                System.out.println("    - Add --add-opens java.base/sun.misc=ALL-UNNAMED");
                break;
                
            case "sun.nio.ch.DirectBuffer":
                System.out.println("    - Use public ByteBuffer methods");
                System.out.println("    - Check ByteBuffer.isDirect() instead");
                break;
                
            default:
                System.out.println("    - Look for public API alternatives");
                System.out.println("    - Add appropriate --add-opens directive");
                System.out.println("    - Consider if access is truly necessary");
        }
    }
    
    private static void testPackageProtectedAccess() {
        System.out.println("\n=== Package-Protected Access Test ===");
        
        try {
            // Test accessing package-private members
            System.out.println("Testing access to package-private elements...");
            
            // Try to access Thread.threadLocalRandomSeed (if it exists)
            testThreadInternalAccess();
            
            // Try to access Integer cache
            testIntegerCacheAccess();
            
        } catch (Exception e) {
            System.out.println("Package access test failed: " + e.getMessage());
        }
    }
    
    private static void testThreadInternalAccess() {
        System.out.println("\nTesting Thread internal access:");
        
        try {
            Thread currentThread = Thread.currentThread();
            Field[] fields = Thread.class.getDeclaredFields();
            
            System.out.println("  Thread class has " + fields.length + " declared fields");
            
            // Look for interesting fields
            for (Field field : fields) {
                if (field.getName().contains("Random") || 
                    field.getName().contains("seed") ||
                    field.getName().equals("threadLocals")) {
                    
                    System.out.println("  Found field: " + field.getName() + " (" + field.getType().getSimpleName() + ")");
                    
                    try {
                        field.setAccessible(true);
                        Object value = field.get(currentThread);
                        System.out.println("    ✓ Successfully accessed: " + (value != null ? value.getClass().getSimpleName() : "null"));
                    } catch (Exception e) {
                        System.out.println("    ✗ Access denied: " + e.getMessage());
                    }
                }
            }
            
        } catch (Exception e) {
            System.out.println("  Failed to examine Thread class: " + e.getMessage());
        }
    }
    
    private static void testIntegerCacheAccess() {
        System.out.println("\nTesting Integer cache access:");
        
        try {
            // Try to access Integer.IntegerCache
            Class<?> integerClass = Integer.class;
            Class<?>[] declaredClasses = integerClass.getDeclaredClasses();
            
            System.out.println("  Integer has " + declaredClasses.length + " inner classes");
            
            for (Class<?> innerClass : declaredClasses) {
                if (innerClass.getSimpleName().contains("Cache")) {
                    System.out.println("  Found cache class: " + innerClass.getName());
                    
                    try {
                        Field[] cacheFields = innerClass.getDeclaredFields();
                        for (Field field : cacheFields) {
                            if (field.getName().contains("cache") || field.getName().contains("Cache")) {
                                field.setAccessible(true);
                                System.out.println("    ✓ Can access cache field: " + field.getName());
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("    ✗ Cannot access cache internals: " + e.getMessage());
                    }
                }
            }
            
        } catch (Exception e) {
            System.out.println("  Failed to examine Integer cache: " + e.getMessage());
        }
    }
    
    private static void showMigrationStrategies() {
        System.out.println("\n=== Migration Strategies ===");
        
        System.out.println("1. Immediate Workarounds (JDK 11):");
        System.out.println("   --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("   --add-opens java.base/java.util=ALL-UNNAMED");
        System.out.println("   --add-opens java.base/sun.misc=ALL-UNNAMED");
        System.out.println("   --illegal-access=warn  (temporary compatibility)");
        
        System.out.println("\n2. Long-term Solutions:");
        System.out.println("   • Replace internal API usage with public alternatives");
        System.out.println("   • Use VarHandle instead of Unsafe for memory operations");
        System.out.println("   • Use MethodHandles for dynamic method invocation");
        System.out.println("   • Redesign code to avoid deep reflection");
        
        System.out.println("\n3. API Alternatives:");
        System.out.println("   sun.misc.Unsafe → VarHandle, MethodHandles");
        System.out.println("   Direct field access → Getter/setter methods");
        System.out.println("   Package-private access → Public API equivalents");
        System.out.println("   Internal class usage → Standard library alternatives");
        
        System.out.println("\n4. Detection and Analysis:");
        System.out.println("   • Run with --illegal-access=warn to identify issues");
        System.out.println("   • Use jdeps to analyze dependencies");
        System.out.println("   • Static analysis tools for internal API usage");
        System.out.println("   • Gradual migration with feature flags");
        
        System.out.println("\n5. Testing Strategy:");
        System.out.println("   • Test with multiple JDK versions");
        System.out.println("   • Test with and without --add-opens flags");
        System.out.println("   • Test with --illegal-access=deny for future compatibility");
        System.out.println("   • Automated testing for reflection failures");
        
        demonstrateProperReflectionUsage();
    }
    
    private static void demonstrateProperReflectionUsage() {
        System.out.println("\n=== Proper Reflection Usage Examples ===");
        
        System.out.println("\nExample 1: Safe field access");
        System.out.println("```java");
        System.out.println("// Instead of accessing String.value directly:");
        System.out.println("public boolean isStringEmpty(String str) {");
        System.out.println("    return str == null || str.isEmpty(); // Use public API");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nExample 2: VarHandle instead of Unsafe");
        System.out.println("```java");
        System.out.println("// Instead of Unsafe.compareAndSwapInt:");
        System.out.println("private static final VarHandle VALUE_HANDLE = ");
        System.out.println("    MethodHandles.lookup().findVarHandle(MyClass.class, \"value\", int.class);");
        System.out.println("");
        System.out.println("public boolean compareAndSet(int expected, int update) {");
        System.out.println("    return VALUE_HANDLE.compareAndSet(this, expected, update);");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nExample 3: Public API alternatives");
        System.out.println("```java");
        System.out.println("// Instead of accessing Thread internals:");
        System.out.println("public String getThreadInfo() {");
        System.out.println("    Thread t = Thread.currentThread();");
        System.out.println("    return t.getName() + \" (\" + t.getState() + \")\"; // Public methods only");
        System.out.println("}");
        System.out.println("```");
    }
}