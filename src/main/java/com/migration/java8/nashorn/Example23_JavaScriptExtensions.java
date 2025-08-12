package com.migration.java8.nashorn;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: Nashorn-specific JavaScript extensions work (non-standard features)
 * JDK 11 BEHAVIOR: Deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: ClassNotFoundException (in JDK 15+), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: ReferenceError: Nashorn extensions not available in alternative engines
 * 
 * MIGRATION FIX: Rewrite using standard JavaScript or alternative engine features
 * EFFORT LEVEL: Complex
 */
public class Example23_JavaScriptExtensions {
    
    public static void main(String[] args) {
        try {
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("nashorn");
            
            if (engine == null) {
                System.out.println("Nashorn engine not available!");
                return;
            }
            
            // Nashorn-specific extensions
            demonstrateLoadFunction(engine);
            demonstrateJavaImporter(engine);
            demonstrateJavaExtend(engine);
            demonstrateNashornSpecificAPIs(engine);
            
        } catch (ScriptException e) {
            e.printStackTrace();
        }
    }
    
    private static void demonstrateLoadFunction(ScriptEngine engine) throws ScriptException {
        System.out.println("=== Load Function ===");
        
        // Create a temporary JavaScript file content in memory
        engine.eval("var tempScript = 'var loadedVar = \"Hello from loaded script\"; " +
                   "function loadedFunction() { return \"Loaded function called\"; }'");
        
        // In real scenario, this would load from file
        // load('script.js') - Nashorn specific
        engine.eval("eval(tempScript)"); // Simulating load
        
        // Use loaded variables and functions
        Object loadedVar = engine.eval("loadedVar");
        Object functionResult = engine.eval("loadedFunction()");
        
        System.out.println("Loaded variable: " + loadedVar);
        System.out.println("Loaded function result: " + functionResult);
    }
    
    private static void demonstrateJavaImporter(ScriptEngine engine) throws ScriptException {
        System.out.println("\n=== JavaImporter ===");
        
        // JavaImporter - Nashorn specific feature
        engine.eval("var imports = new JavaImporter(java.util, java.io)");
        engine.eval("with (imports) {");
        engine.eval("  var list = new ArrayList()");
        engine.eval("  var map = new HashMap()");
        engine.eval("  var file = new File('test.txt')");
        engine.eval("  list.add('JavaImporter item')");
        engine.eval("  map.put('key', 'value')");
        engine.eval("  print('List: ' + list)");
        engine.eval("  print('Map: ' + map)");
        engine.eval("  print('File: ' + file.getName())");
        engine.eval("}");
    }
    
    private static void demonstrateJavaExtend(ScriptEngine engine) throws ScriptException {
        System.out.println("\n=== Java.extend ===");
        
        // Java.extend - create Java subclasses in JavaScript
        engine.eval("var Runnable = Java.type('java.lang.Runnable')");
        engine.eval("var MyRunnable = Java.extend(Runnable, {");
        engine.eval("  run: function() {");
        engine.eval("    print('Running from JavaScript-extended Runnable')");
        engine.eval("  }");
        engine.eval("})");
        
        engine.eval("var runnable = new MyRunnable()");
        engine.eval("runnable.run()");
        
        // Get the runnable object back to Java
        Object runnable = engine.eval("runnable");
        if (runnable instanceof Runnable) {
            System.out.println("Successfully created Runnable from JavaScript");
            ((Runnable) runnable).run();
        }
    }
    
    private static void demonstrateNashornSpecificAPIs(ScriptEngine engine) throws ScriptException {
        System.out.println("\n=== Nashorn Specific APIs ===");
        
        // __FILE__ and __LINE__ - Nashorn specific
        engine.eval("print('Current file: ' + (typeof __FILE__ !== 'undefined' ? __FILE__ : 'not available'))");
        engine.eval("print('Current line: ' + (typeof __LINE__ !== 'undefined' ? __LINE__ : 'not available'))");
        
        // Engine-specific object
        engine.eval("print('Engine: ' + (typeof engine !== 'undefined' ? engine : 'not available'))");
        
        // Nashorn-specific global functions
        engine.eval("if (typeof quit !== 'undefined') {");
        engine.eval("  print('quit function available')");
        engine.eval("} else {");
        engine.eval("  print('quit function not available')");
        engine.eval("}");
        
        // Nashorn parsing API access
        engine.eval("try {");
        engine.eval("  var Parser = Java.type('jdk.nashorn.api.tree.Parser')");
        engine.eval("  print('Nashorn Parser API available')");
        engine.eval("} catch (e) {");
        engine.eval("  print('Nashorn Parser API not available: ' + e)");
        engine.eval("}");
    }
    
    // Migration strategies (commented out)
    /*
    public static void migrationStrategies() {
        // Strategy 1: Rewrite using standard JavaScript
        // - Replace load() with explicit script concatenation
        // - Replace JavaImporter with explicit Java.type() calls
        // - Replace Java.extend with composition patterns
        
        // Strategy 2: Use Rhino with custom extensions
        try {
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine rhinoEngine = manager.getEngineByName("rhino");
            
            if (rhinoEngine != null) {
                // Rhino has different but similar capabilities
                rhinoEngine.eval("importPackage(java.util)");
                rhinoEngine.eval("var list = new ArrayList()");
                rhinoEngine.eval("list.add('Rhino item')");
                rhinoEngine.eval("print('Rhino list: ' + list)");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Strategy 3: Use GraalVM with Polyglot API
        // Context context = Context.create("js");
        // context.eval("js", "console.log('GraalVM JavaScript')");
    }
    */
}