package com.migration.java8.reflection;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: setAccessible(true) works on all fields/methods
 * JDK 11 BEHAVIOR: setAccessible blocked for JDK internal classes
 * 
 * ERROR TYPE: InaccessibleObjectException
 * ERROR MESSAGE: Unable to make field accessible: module java.base does not "opens java.lang" to unnamed module
 * 
 * MIGRATION FIX: Use --add-opens or find alternative public APIs
 * EFFORT LEVEL: Moderate
 */
public class Example34_SetAccessibleRestrictions {
    
    public static void main(String[] args) {
        testJDKInternalFieldAccess();
        testJDKInternalMethodAccess();
        testApplicationClassAccess();
        testPrimitiveWrapperAccess();
    }
    
    private static void testJDKInternalFieldAccess() {
        System.out.println("=== JDK Internal Field Access ===");
        
        // Test accessing String internal fields
        try {
            Field valueField = String.class.getDeclaredField("value");
            System.out.println("Found String.value field: " + valueField.getName());
            
            valueField.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on String.value");
            
            String testString = "test";
            Object value = valueField.get(testString);
            System.out.println("✓ Successfully accessed String.value: " + value.getClass().getSimpleName());
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access String.value: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        // Test accessing System internal fields
        try {
            Field securityField = System.class.getDeclaredField("security");
            System.out.println("Found System.security field: " + securityField.getName());
            
            securityField.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on System.security");
            
            Object security = securityField.get(null);
            System.out.println("✓ Successfully accessed System.security: " + security);
            
        } catch (NoSuchFieldException e) {
            System.out.println("System.security field not found (may not exist in this JVM)");
        } catch (Exception e) {
            System.out.println("✗ Failed to access System.security: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        // Test accessing ClassLoader internal fields
        try {
            Field parentField = ClassLoader.class.getDeclaredField("parent");
            System.out.println("Found ClassLoader.parent field");
            
            parentField.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on ClassLoader.parent");
            
            ClassLoader systemCL = ClassLoader.getSystemClassLoader();
            Object parent = parentField.get(systemCL);
            System.out.println("✓ Successfully accessed ClassLoader.parent: " + parent);
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access ClassLoader.parent: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testJDKInternalMethodAccess() {
        System.out.println("\n=== JDK Internal Method Access ===");
        
        // Test accessing String internal methods
        try {
            Method[] declaredMethods = String.class.getDeclaredMethods();
            Method internalMethod = null;
            
            for (Method method : declaredMethods) {
                if (!method.isAccessible() && method.getName().contains("encode")) {
                    internalMethod = method;
                    break;
                }
            }
            
            if (internalMethod != null) {
                System.out.println("Found internal method: " + internalMethod.getName());
                internalMethod.setAccessible(true);
                System.out.println("✓ setAccessible(true) succeeded on internal method");
            } else {
                System.out.println("No suitable internal method found for testing");
            }
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access internal method: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        // Test accessing ClassLoader internal methods
        try {
            Method findClassMethod = ClassLoader.class.getDeclaredMethod("findClass", String.class);
            System.out.println("Found ClassLoader.findClass method");
            
            findClassMethod.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on ClassLoader.findClass");
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access ClassLoader.findClass: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testApplicationClassAccess() {
        System.out.println("\n=== Application Class Access ===");
        
        // Test accessing our own private fields/methods - should work
        try {
            Field privateField = TestClass.class.getDeclaredField("privateField");
            privateField.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on application private field");
            
            TestClass instance = new TestClass();
            Object value = privateField.get(instance);
            System.out.println("✓ Successfully accessed private field: " + value);
            
            Method privateMethod = TestClass.class.getDeclaredMethod("privateMethod");
            privateMethod.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on application private method");
            
            Object result = privateMethod.invoke(instance);
            System.out.println("✓ Successfully invoked private method: " + result);
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access application class: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testPrimitiveWrapperAccess() {
        System.out.println("\n=== Primitive Wrapper Access ===");
        
        // Test accessing Integer cache
        try {
            Field cacheField = Integer.class.getDeclaredField("cache");
            System.out.println("Found Integer.cache field");
            
            cacheField.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on Integer.cache");
            
            Object cache = cacheField.get(null);
            if (cache instanceof Integer[]) {
                Integer[] intCache = (Integer[]) cache;
                System.out.println("✓ Successfully accessed Integer cache, size: " + intCache.length);
            } else {
                System.out.println("✓ Successfully accessed Integer cache: " + cache);
            }
            
        } catch (NoSuchFieldException e) {
            System.out.println("Integer.cache field not found (implementation dependent)");
        } catch (Exception e) {
            System.out.println("✗ Failed to access Integer.cache: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        // Test accessing Boolean internal fields
        try {
            Field trueField = Boolean.class.getDeclaredField("TRUE");
            trueField.setAccessible(true);
            System.out.println("✓ setAccessible(true) succeeded on Boolean.TRUE");
            
            Object trueValue = trueField.get(null);
            System.out.println("✓ Successfully accessed Boolean.TRUE: " + trueValue);
            
        } catch (Exception e) {
            System.out.println("✗ Failed to access Boolean.TRUE: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    // Test class for application-level reflection
    private static class TestClass {
        private String privateField = "private value";
        
        private String privateMethod() {
            return "private method result";
        }
        
        public String getPrivateField() {
            return privateField;
        }
    }
    
    // Migration strategies (commented out)
    /*
    // Strategy 1: Check if setAccessible will work
    public static boolean canSetAccessible(Field field) {
        try {
            field.setAccessible(true);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Strategy 2: Use --add-opens JVM argument
    // --add-opens java.base/java.lang=ALL-UNNAMED
    // --add-opens java.base/java.util=ALL-UNNAMED
    
    // Strategy 3: Alternative access patterns
    public static void alternativeStringAccess() {
        String str = "test";
        
        // Instead of accessing internal char[] directly
        char[] chars = str.toCharArray();
        System.out.println("String chars via toCharArray(): " + chars.length);
        
        // Use public methods
        byte[] bytes = str.getBytes();
        System.out.println("String bytes via getBytes(): " + bytes.length);
        
        // Use reflection on public methods only
        try {
            Method lengthMethod = String.class.getMethod("length");
            int length = (Integer) lengthMethod.invoke(str);
            System.out.println("String length via reflection: " + length);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Strategy 4: Graceful degradation
    public static void gracefulDegradation() {
        String str = "test";
        
        try {
            // Try to access internal field
            Field valueField = String.class.getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(str);
            System.out.println("Internal access successful: " + value.getClass().getSimpleName());
            
        } catch (Exception e) {
            // Fall back to public API
            System.out.println("Internal access failed, using public API");
            char[] chars = str.toCharArray();
            System.out.println("Fallback result: " + chars.length + " characters");
        }
    }
    
    // Strategy 5: Use MethodHandles for better module compatibility
    public static void useMethodHandles() {
        try {
            // MethodHandles.Lookup lookup = MethodHandles.lookup();
            // MethodHandle lengthHandle = lookup.findVirtual(String.class, "length", MethodType.methodType(int.class));
            // int length = (int) lengthHandle.invoke("test");
            // System.out.println("Length via MethodHandle: " + length);
        } catch (Exception e) {
            System.out.println("MethodHandle approach failed: " + e.getMessage());
        }
    }
    */
}