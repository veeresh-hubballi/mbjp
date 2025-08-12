package com.migration.java8.nashorn;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: Java.type() function allows access to Java classes from JavaScript
 * JDK 11 BEHAVIOR: Deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: ClassNotFoundException (in JDK 15+), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: ReferenceError: "Java" is not defined (in alternative engines)
 * 
 * MIGRATION FIX: Use alternative JavaScript engines with different Java integration
 * EFFORT LEVEL: Complex
 */
public class Example22_JavaTypeAccess {
    
    public static void main(String[] args) {
        try {
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("nashorn");
            
            if (engine == null) {
                System.out.println("Nashorn engine not available!");
                return;
            }
            
            // Access Java types from JavaScript
            engine.eval("var ArrayList = Java.type('java.util.ArrayList')");
            engine.eval("var HashMap = Java.type('java.util.HashMap')");
            engine.eval("var System = Java.type('java.lang.System')");
            engine.eval("var File = Java.type('java.io.File')");
            
            // Create Java objects in JavaScript
            engine.eval("var list = new ArrayList()");
            engine.eval("list.add('Item 1')");
            engine.eval("list.add('Item 2')");
            engine.eval("list.add('Item 3')");
            
            // Use Java objects
            engine.eval("System.out.println('List size: ' + list.size())");
            engine.eval("for (var i = 0; i < list.size(); i++) {");
            engine.eval("  System.out.println('Item ' + i + ': ' + list.get(i))");
            engine.eval("}");
            
            // Work with HashMap
            engine.eval("var map = new HashMap()");
            engine.eval("map.put('key1', 'value1')");
            engine.eval("map.put('key2', 'value2')");
            engine.eval("System.out.println('Map: ' + map)");
            
            // File operations
            engine.eval("var tempFile = new File('temp.txt')");
            engine.eval("System.out.println('File exists: ' + tempFile.exists())");
            engine.eval("System.out.println('File path: ' + tempFile.getAbsolutePath())");
            
            // Access static methods
            engine.eval("var currentTime = System.currentTimeMillis()");
            engine.eval("System.out.println('Current time: ' + currentTime)");
            
            // Use Java arrays
            engine.eval("var StringArray = Java.type('java.lang.String[]')");
            engine.eval("var array = new StringArray(3)");
            engine.eval("array[0] = 'First'");
            engine.eval("array[1] = 'Second'");
            engine.eval("array[2] = 'Third'");
            engine.eval("System.out.println('Array length: ' + array.length)");
            
        } catch (ScriptException e) {
            e.printStackTrace();
        }
    }
    
    // Migration examples (commented out)
    /*
    // GraalVM JavaScript approach
    public static void graalJSExample() {
        try {
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("graal.js");
            
            if (engine != null) {
                // GraalVM uses different syntax for Java integration
                engine.getContext().getBindings(ScriptContext.ENGINE_SCOPE)
                    .put("ArrayList", java.util.ArrayList.class);
                
                engine.eval("var list = new ArrayList()");
                engine.eval("list.add('GraalVM Item')");
                // Different approach needed for full Java integration
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Alternative: Pass Java objects as bindings
    public static void useBindings() {
        try {
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("rhino");
            
            if (engine != null) {
                // Pass Java objects as bindings instead of using Java.type()
                java.util.List<String> list = new java.util.ArrayList<>();
                engine.put("javaList", list);
                
                engine.eval("javaList.add('Binding Item 1')");
                engine.eval("javaList.add('Binding Item 2')");
                engine.eval("print('List from binding: ' + javaList)");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}