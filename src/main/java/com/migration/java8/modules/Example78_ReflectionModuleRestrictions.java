package com.migration.java8.modules;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * BREAKING CHANGE TYPE: Access Restriction
 * 
 * JAVA 8 BEHAVIOR: Reflection can access any accessible member
 * JDK 11 BEHAVIOR: Module boundaries restrict reflective access, requires --add-opens
 * 
 * ERROR TYPE: InaccessibleObjectException, IllegalAccessException  
 * ERROR MESSAGE: Unable to make field/method accessible: module does not open package
 * 
 * MIGRATION FIX: Use --add-opens JVM flag or redesign to avoid deep reflection
 * EFFORT LEVEL: Moderate
 */
public class Example78_ReflectionModuleRestrictions {
    
    public static void main(String[] args) {
        demonstrateReflectionRestrictions();
        showOpenVsExport();
        explainAddOpensFlag();
        demonstrateWorkarounds();
    }
    
    private static void demonstrateReflectionRestrictions() {
        System.out.println("=== Reflection Module Restrictions ===");
        
        System.out.println("Key differences:");
        System.out.println("  exports: Makes packages accessible for normal access");
        System.out.println("  opens: Makes packages accessible for deep reflection");
        
        // Test various reflection scenarios
        testStringReflection();
        testSystemReflection(); 
        testCollectionReflection();
    }
    
    private static void testStringReflection() {
        System.out.println("\n=== String Reflection Test ===");
        
        String testString = "Hello World";
        System.out.println("Testing reflective access to String internals...");
        
        try {
            Field valueField = String.class.getDeclaredField("value");
            System.out.println("✓ Found String.value field");
            
            // This is where JDK 11+ restrictions kick in
            valueField.setAccessible(true);
            Object value = valueField.get(testString);
            
            System.out.println("✓ Successfully accessed String.value");
            System.out.println("  Value type: " + value.getClass().getSimpleName());
            
            if (value instanceof char[]) {
                System.out.println("  Length: " + ((char[]) value).length + " chars (pre-compact strings)");
            } else if (value instanceof byte[]) {
                System.out.println("  Length: " + ((byte[]) value).length + " bytes (compact strings)");
            }
            
        } catch (Exception e) {
            System.out.println("✗ Reflection failed: " + e.getClass().getSimpleName());
            System.out.println("  Message: " + e.getMessage());
            
            if (e.getClass().getSimpleName().equals("InaccessibleObjectException")) {
                System.out.println("  This is a module access restriction");
                System.out.println("  Solution: --add-opens java.base/java.lang=ALL-UNNAMED");
            }
        }
    }
    
    private static void testSystemReflection() {
        System.out.println("\n=== System Class Reflection Test ===");
        
        try {
            Field propsField = System.class.getDeclaredField("props");
            System.out.println("✓ Found System.props field");
            
            propsField.setAccessible(true);
            Object props = propsField.get(null);
            
            System.out.println("✓ Successfully accessed System.props");
            System.out.println("  Type: " + props.getClass().getName());
            
        } catch (Exception e) {
            System.out.println("✗ Reflection failed: " + e.getClass().getSimpleName());
            System.out.println("  Message: " + e.getMessage());
            
            System.out.println("  Alternative: Use System.getProperties() instead");
            java.util.Properties publicProps = System.getProperties();
            System.out.println("  Public API result: " + publicProps.size() + " properties");
        }
    }
    
    private static void testCollectionReflection() {
        System.out.println("\n=== Collection Reflection Test ===");
        
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        list.add("item1");
        list.add("item2");
        
        try {
            Field elementDataField = java.util.ArrayList.class.getDeclaredField("elementData");
            System.out.println("✓ Found ArrayList.elementData field");
            
            elementDataField.setAccessible(true);
            Object[] elementData = (Object[]) elementDataField.get(list);
            
            System.out.println("✓ Successfully accessed ArrayList internals");
            System.out.println("  Internal array length: " + elementData.length);
            System.out.println("  List size: " + list.size());
            
        } catch (Exception e) {
            System.out.println("✗ Reflection failed: " + e.getClass().getSimpleName());
            System.out.println("  Message: " + e.getMessage());
        }
    }
    
    private static void showOpenVsExport() {
        System.out.println("\n=== Opens vs Exports ===");
        
        System.out.println("exports package:");
        System.out.println("  • Makes public types accessible");
        System.out.println("  • Allows normal code access");
        System.out.println("  • Does NOT allow deep reflection");
        System.out.println("  • setAccessible() calls will fail");
        
        System.out.println("\nopens package:");
        System.out.println("  • Allows deep reflective access");
        System.out.println("  • Permits setAccessible() calls");
        System.out.println("  • Does NOT make types accessible for normal code");
        System.out.println("  • Used by frameworks (Spring, Hibernate, etc.)");
        
        System.out.println("\nexports + opens:");
        System.out.println("  exports com.myapp.api;           // Normal access");
        System.out.println("  opens com.myapp.entities;        // Reflection only");
        System.out.println("  opens com.myapp.api;             // Both normal + reflection");
        
        System.out.println("\nCommon patterns:");
        System.out.println("```java");
        System.out.println("module com.myapp {");
        System.out.println("    exports com.myapp.api;              // Public API");
        System.out.println("    opens com.myapp.entities to");
        System.out.println("        hibernate.core,                  // ORM access");
        System.out.println("        com.fasterxml.jackson.databind;  // JSON serialization");
        System.out.println("    opens com.myapp.config to");
        System.out.println("        spring.core;                     // DI framework");
        System.out.println("}");
        System.out.println("```");
    }
    
    private static void explainAddOpensFlag() {
        System.out.println("\n=== --add-opens Flag ===");
        
        System.out.println("Syntax:");
        System.out.println("  --add-opens <source-module>/<package>=<target-module>");
        
        System.out.println("\nCommon usage patterns:");
        System.out.println("  --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("  --add-opens java.base/java.util=ALL-UNNAMED");
        System.out.println("  --add-opens java.base/java.lang.reflect=ALL-UNNAMED");
        
        System.out.println("\nFramework-specific examples:");
        System.out.println("  Spring Framework:");
        System.out.println("  --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("  --add-opens java.base/java.util=ALL-UNNAMED");
        
        System.out.println("\n  Hibernate:");
        System.out.println("  --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("  --add-opens java.base/java.math=ALL-UNNAMED");
        
        System.out.println("\n  Jackson:");
        System.out.println("  --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("  --add-opens java.base/java.util=ALL-UNNAMED");
        
        System.out.println("\nBuild tool configuration:");
        System.out.println("Maven:");
        System.out.println("```xml");
        System.out.println("<argLine>");
        System.out.println("  --add-opens java.base/java.lang=ALL-UNNAMED");
        System.out.println("  --add-opens java.base/java.util=ALL-UNNAMED");
        System.out.println("</argLine>");
        System.out.println("```");
        
        System.out.println("\nGradle:");
        System.out.println("```gradle");
        System.out.println("test {");
        System.out.println("    jvmArgs '--add-opens', 'java.base/java.lang=ALL-UNNAMED'");
        System.out.println("    jvmArgs '--add-opens', 'java.base/java.util=ALL-UNNAMED'");
        System.out.println("}");
        System.out.println("```");
    }
    
    private static void demonstrateWorkarounds() {
        System.out.println("\n=== Reflection Workarounds ===");
        
        System.out.println("1. Conditional Reflection:");
        System.out.println("```java");
        System.out.println("private static Object getFieldValue(Object obj, String fieldName) {");
        System.out.println("    try {");
        System.out.println("        Field field = obj.getClass().getDeclaredField(fieldName);");
        System.out.println("        field.setAccessible(true);");
        System.out.println("        return field.get(obj);");
        System.out.println("    } catch (InaccessibleObjectException e) {");
        System.out.println("        // Module restriction - use alternative approach");
        System.out.println("        return getFieldValueAlternative(obj, fieldName);");
        System.out.println("    } catch (Exception e) {");
        System.out.println("        throw new RuntimeException(e);");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n2. MethodHandles Alternative:");
        System.out.println("```java");
        System.out.println("import java.lang.invoke.MethodHandles;");
        System.out.println("import java.lang.invoke.VarHandle;");
        System.out.println("");
        System.out.println("// More module-friendly approach");
        System.out.println("MethodHandles.Lookup lookup = MethodHandles.lookup();");
        System.out.println("VarHandle handle = lookup.findVarHandle(MyClass.class, \"field\", String.class);");
        System.out.println("String value = (String) handle.get(instance);");
        System.out.println("```");
        
        System.out.println("\n3. Public API Redesign:");
        System.out.println("```java");
        System.out.println("// Instead of reflection to access private fields");
        System.out.println("public class MyClass {");
        System.out.println("    private String value;");
        System.out.println("    ");
        System.out.println("    // Provide public accessor for legitimate use cases");
        System.out.println("    public String getValue() { return value; }");
        System.out.println("    ");
        System.out.println("    // Or provide debug/introspection methods");
        System.out.println("    public Map<String, Object> getDebugInfo() {");
        System.out.println("        Map<String, Object> info = new HashMap<>();");
        System.out.println("        info.put(\"value\", value);");
        System.out.println("        return info;");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n4. Framework Configuration:");
        System.out.println("For frameworks that need reflection, configure opens:");
        System.out.println("```java");
        System.out.println("module com.myapp {");
        System.out.println("    // Open specific packages to frameworks");
        System.out.println("    opens com.myapp.entities to hibernate.core;");
        System.out.println("    opens com.myapp.dto to com.fasterxml.jackson.databind;");
        System.out.println("    opens com.myapp.config to spring.core, spring.beans;");
        System.out.println("}");
        System.out.println("```");
        
        showBestPractices();
    }
    
    private static void showBestPractices() {
        System.out.println("\n=== Best Practices ===");
        
        System.out.println("Detection and Analysis:");
        System.out.println("  • Run with --illegal-access=warn to identify issues");
        System.out.println("  • Use --illegal-access=debug for stack traces");
        System.out.println("  • Test with --illegal-access=deny for future compatibility");
        
        System.out.println("\nMigration Strategy:");
        System.out.println("  1. Identify all reflection usage points");
        System.out.println("  2. Categorize by necessity (essential vs convenience)");
        System.out.println("  3. Apply --add-opens for immediate fixes");
        System.out.println("  4. Redesign to use public APIs where possible");
        System.out.println("  5. Use MethodHandles for remaining cases");
        
        System.out.println("\nFramework Considerations:");
        System.out.println("  • Update frameworks to module-aware versions");
        System.out.println("  • Check framework documentation for JDK 11+ guidance");
        System.out.println("  • Configure framework-specific module opens");
        System.out.println("  • Consider alternative frameworks if needed");
        
        System.out.println("\nTesting Approach:");
        System.out.println("  • Test on both classpath and module path");
        System.out.println("  • Gradually remove --add-opens flags");
        System.out.println("  • Test with different JDK versions");
        System.out.println("  • Validate that reflection is actually necessary");
        
        System.out.println("\nLong-term Goals:");
        System.out.println("  • Minimize reflection usage");
        System.out.println("  • Use public APIs whenever possible");
        System.out.println("  • Design with module boundaries in mind");
        System.out.println("  • Prepare for future JDK versions with stricter enforcement");
    }
}