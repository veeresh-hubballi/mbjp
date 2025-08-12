package com.migration.java8.nashorn;

import jdk.nashorn.api.scripting.NashornScriptEngine;
import jdk.nashorn.api.scripting.NashornScriptEngineFactory;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: jdk.nashorn.api.scripting package provides Nashorn-specific APIs
 * JDK 11 BEHAVIOR: Package deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: CompilationError (in JDK 15+), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: package jdk.nashorn.api.scripting does not exist
 * 
 * MIGRATION FIX: Use standard javax.script APIs or alternative engines
 * EFFORT LEVEL: Moderate
 */
public class Example25_NashornAPI {
    
    public static void main(String[] args) {
        try {
            demonstrateNashornScriptEngine();
            demonstrateNashornEngineFactory();
            demonstrateAdvancedFeatures();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void demonstrateNashornScriptEngine() throws ScriptException {
        System.out.println("=== Nashorn Script Engine API ===");
        
        // Create Nashorn engine using specific API
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        NashornScriptEngine engine = (NashornScriptEngine) factory.getScriptEngine();
        
        System.out.println("Engine name: " + engine.getFactory().getEngineName());
        System.out.println("Engine version: " + engine.getFactory().getEngineVersion());
        System.out.println("Language name: " + engine.getFactory().getLanguageName());
        System.out.println("Language version: " + engine.getFactory().getLanguageVersion());
        
        // Execute JavaScript
        engine.eval("var greeting = 'Hello from Nashorn API'");
        Object result = engine.eval("greeting");
        System.out.println("Result: " + result);
        
        // Compile scripts (Nashorn-specific feature)
        javax.script.CompiledScript compiled = engine.compile("Math.sqrt(144)");
        Object mathResult = compiled.eval();
        System.out.println("Compiled script result: " + mathResult);
    }
    
    private static void demonstrateNashornEngineFactory() throws ScriptException {
        System.out.println("\n=== Nashorn Engine Factory ===");
        
        // Create factory with options
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        
        // Create engine with custom options
        String[] options = {
            "--strict",
            "--language=es6",
            "--no-deprecation-warning"
        };
        
        ScriptEngine engine = factory.getScriptEngine(options);
        
        // Test strict mode
        try {
            engine.eval("var x = 010"); // Octal literals not allowed in strict mode
            System.out.println("Octal literal test passed");
        } catch (ScriptException e) {
            System.out.println("Strict mode caught octal literal: " + e.getMessage());
        }
        
        // Test ES6 features
        try {
            engine.eval("let es6Variable = 'ES6 support'");
            engine.eval("const CONSTANT = 'ES6 constant'");
            Object es6Result = engine.eval("es6Variable + ' and ' + CONSTANT");
            System.out.println("ES6 features: " + es6Result);
        } catch (ScriptException e) {
            System.out.println("ES6 features not available: " + e.getMessage());
        }
    }
    
    private static void demonstrateAdvancedFeatures() throws ScriptException {
        System.out.println("\n=== Advanced Nashorn Features ===");
        
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        
        // Create engine with class filter
        String[] options = {"--no-java"};
        ScriptEngine restrictedEngine = factory.getScriptEngine(options);
        
        // Test Java access restriction
        try {
            restrictedEngine.eval("var System = Java.type('java.lang.System')");
            System.out.println("Java access allowed");
        } catch (ScriptException e) {
            System.out.println("Java access restricted: " + e.getMessage());
        }
        
        // Create engine with custom class loader
        ClassLoader customClassLoader = Thread.currentThread().getContextClassLoader();
        ScriptEngine engineWithClassLoader = factory.getScriptEngine(customClassLoader);
        
        // Test custom features
        engineWithClassLoader.eval("var customMessage = 'Engine with custom class loader'");
        Object customResult = engineWithClassLoader.eval("customMessage");
        System.out.println("Custom class loader engine: " + customResult);
        
        // Demonstrate engine options
        System.out.println("\nAvailable Nashorn options:");
        for (String param : factory.getParameter(ScriptEngine.NAME).toString().split(" ")) {
            if (param.startsWith("--")) {
                System.out.println("  " + param);
            }
        }
    }
    
    // Migration strategies (commented out)
    /*
    public static void migrationStrategies() {
        // Strategy 1: Use standard ScriptEngine APIs only
        try {
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("nashorn");
            
            // Avoid Nashorn-specific APIs, use only javax.script
            if (engine != null) {
                engine.eval("print('Using standard APIs only')");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Strategy 2: Feature detection
        public static boolean isNashornAvailable() {
            try {
                Class.forName("jdk.nashorn.api.scripting.NashornScriptEngine");
                return true;
            } catch (ClassNotFoundException e) {
                return false;
            }
        }
        
        // Strategy 3: Conditional compilation with Maven profiles
        // Use different dependencies based on Java version
        
        // Strategy 4: Wrapper pattern
        public interface JavaScriptEngine {
            Object eval(String script) throws Exception;
        }
        
        public static class NashornWrapper implements JavaScriptEngine {
            private final ScriptEngine engine;
            
            public NashornWrapper() {
                ScriptEngineManager manager = new ScriptEngineManager();
                this.engine = manager.getEngineByName("nashorn");
            }
            
            @Override
            public Object eval(String script) throws Exception {
                return engine.eval(script);
            }
        }
        
        public static class GraalJSWrapper implements JavaScriptEngine {
            // Implementation for GraalVM JavaScript
            @Override
            public Object eval(String script) throws Exception {
                // Use GraalVM APIs
                return null;
            }
        }
    }
    */
}