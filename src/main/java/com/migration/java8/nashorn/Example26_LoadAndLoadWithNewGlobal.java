package com.migration.java8.nashorn;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: load() and loadWithNewGlobal() functions available in Nashorn
 * JDK 11 BEHAVIOR: Functions deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: ReferenceError (in alternative engines)
 * ERROR MESSAGE: ReferenceError: "load" is not defined
 * 
 * MIGRATION FIX: Implement custom loading mechanism or use alternative engines
 * EFFORT LEVEL: Moderate
 */
public class Example26_LoadAndLoadWithNewGlobal {
    
    public static void main(String[] args) {
        try {
            createTestScripts();
            demonstrateLoadFunction();
            demonstrateLoadWithNewGlobal();
            demonstrateLoadHTTP();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            cleanupTestScripts();
        }
    }
    
    private static void createTestScripts() throws IOException {
        // Create utility script
        try (FileWriter writer = new FileWriter("utility.js")) {
            writer.write("// Utility functions\n");
            writer.write("var utils = {\n");
            writer.write("  formatMessage: function(msg) {\n");
            writer.write("    return '[UTIL] ' + msg;\n");
            writer.write("  },\n");
            writer.write("  currentTime: function() {\n");
            writer.write("    return new Date().toISOString();\n");
            writer.write("  },\n");
            writer.write("  mathUtils: {\n");
            writer.write("    square: function(x) { return x * x; },\n");
            writer.write("    cube: function(x) { return x * x * x; }\n");
            writer.write("  }\n");
            writer.write("};\n");
            writer.write("\n");
            writer.write("// Global variables from utility\n");
            writer.write("var UTILITY_VERSION = '1.0';\n");
            writer.write("var LOADED_BY = 'utility.js';\n");
        }
        
        // Create configuration script
        try (FileWriter writer = new FileWriter("config.js")) {
            writer.write("// Configuration settings\n");
            writer.write("var config = {\n");
            writer.write("  appName: 'Nashorn Demo',\n");
            writer.write("  version: '2.0',\n");
            writer.write("  debug: true,\n");
            writer.write("  features: ['load', 'loadWithNewGlobal', 'javaIntegration']\n");
            writer.write("};\n");
            writer.write("\n");
            writer.write("function getConfigValue(key) {\n");
            writer.write("  return config[key] || null;\n");
            writer.write("}\n");
            writer.write("\n");
            writer.write("print('Configuration loaded: ' + config.appName + ' v' + config.version);\n");
        }
        
        // Create isolated script for loadWithNewGlobal
        try (FileWriter writer = new FileWriter("isolated.js")) {
            writer.write("// Isolated script with its own global scope\n");
            writer.write("var isolatedVariable = 'This is isolated';\n");
            writer.write("var isolatedFunction = function() {\n");
            writer.write("  return 'Function from isolated scope';\n");
            writer.write("};\n");
            writer.write("\n");
            writer.write("// This should not affect parent scope\n");
            writer.write("var globalConflict = 'Isolated value';\n");
            writer.write("\n");
            writer.write("print('Isolated script executed');\n");
            writer.write("print('Isolated variable: ' + isolatedVariable);\n");
        }
    }
    
    private static void demonstrateLoadFunction() throws ScriptException {
        System.out.println("=== Load Function ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Set up main scope
        engine.eval("var mainVariable = 'Main scope variable'");
        engine.eval("var globalConflict = 'Main value'");
        
        // Load utility script using load() function
        engine.eval("load('utility.js')");
        
        // Use loaded utilities
        engine.eval("print('Utility version: ' + UTILITY_VERSION)");
        engine.eval("print('Loaded by: ' + LOADED_BY)");
        engine.eval("print('Formatted message: ' + utils.formatMessage('Hello World'))");
        engine.eval("print('Current time: ' + utils.currentTime())");
        engine.eval("print('Square of 5: ' + utils.mathUtils.square(5))");
        engine.eval("print('Cube of 3: ' + utils.mathUtils.cube(3))");
        
        // Load configuration
        engine.eval("load('config.js')");
        
        // Use configuration
        engine.eval("print('App name: ' + getConfigValue('appName'))");
        engine.eval("print('Debug mode: ' + getConfigValue('debug'))");
        engine.eval("print('Features: ' + getConfigValue('features').join(', '))");
        
        // Verify scope sharing
        engine.eval("print('Main variable still accessible: ' + mainVariable)");
    }
    
    private static void demonstrateLoadWithNewGlobal() throws ScriptException {
        System.out.println("\n=== LoadWithNewGlobal Function ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Set up main scope
        engine.eval("var mainVariable = 'Main scope variable'");
        engine.eval("var globalConflict = 'Main value'");
        
        // Load with new global scope (isolated execution)
        engine.eval("print('Before loadWithNewGlobal - globalConflict: ' + globalConflict)");
        engine.eval("var isolatedResult = loadWithNewGlobal('isolated.js')");
        engine.eval("print('After loadWithNewGlobal - globalConflict: ' + globalConflict)");
        
        // Try to access isolated variables (should fail)
        try {
            engine.eval("print('Trying to access isolatedVariable: ' + isolatedVariable)");
        } catch (ScriptException e) {
            System.out.println("Cannot access isolated variable: " + e.getMessage());
        }
        
        // The isolated script doesn't affect main scope
        engine.eval("print('Main variable still intact: ' + mainVariable)");
        engine.eval("print('Global conflict unchanged: ' + globalConflict)");
    }
    
    private static void demonstrateLoadHTTP() throws ScriptException {
        System.out.println("\n=== Load HTTP Resources ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Note: This would work in Java 8 Nashorn but is risky and deprecated
        try {
            // Example of loading from HTTP (don't actually do this in production)
            engine.eval("try {");
            engine.eval("  // load('http://example.com/script.js'); // Don't actually do this");
            engine.eval("  print('HTTP loading would work in Nashorn but is security risk')");
            engine.eval("} catch (e) {");
            engine.eval("  print('HTTP loading failed: ' + e)");
            engine.eval("}");
        } catch (ScriptException e) {
            System.out.println("HTTP loading demonstration failed: " + e.getMessage());
        }
    }
    
    private static void cleanupTestScripts() {
        String[] files = {"utility.js", "config.js", "isolated.js"};
        for (String filename : files) {
            File file = new File(filename);
            if (file.exists()) {
                file.delete();
            }
        }
    }
    
    // Migration strategies (commented out)
    /*
    public static void migrationStrategies() {
        // Strategy 1: Custom load function implementation
        public static void implementCustomLoad(ScriptEngine engine) throws Exception {
            // Add custom load function to engine
            engine.eval("function load(filename) {" +
                       "  var content = Java.type('java.nio.file.Files')" +
                       "    .readString(Java.type('java.nio.file.Paths').get(filename));" +
                       "  eval(content);" +
                       "}");
        }
        
        // Strategy 2: Module-like system
        public static void implementModuleSystem(ScriptEngine engine) throws Exception {
            engine.eval("var modules = {};" +
                       "function require(moduleName) {" +
                       "  if (!modules[moduleName]) {" +
                       "    var moduleScope = {};" +
                       "    var content = Java.type('java.nio.file.Files')" +
                       "      .readString(Java.type('java.nio.file.Paths').get(moduleName + '.js'));" +
                       "    var wrappedContent = '(function(exports) { ' + content + '; return exports; })';" +
                       "    modules[moduleName] = eval(wrappedContent)(moduleScope);" +
                       "  }" +
                       "  return modules[moduleName];" +
                       "}");
        }
        
        // Strategy 3: Use ES6 modules with modern engines
        // GraalVM JavaScript supports ES6 import/export
        
        // Strategy 4: Preprocess and concatenate scripts
        public static String concatenateScripts(String... filenames) throws Exception {
            StringBuilder combined = new StringBuilder();
            for (String filename : filenames) {
                String content = java.nio.file.Files.readString(
                    java.nio.file.Paths.get(filename));
                combined.append("// === ").append(filename).append(" ===\n");
                combined.append(content).append("\n\n");
            }
            return combined.toString();
        }
    }
    */
}