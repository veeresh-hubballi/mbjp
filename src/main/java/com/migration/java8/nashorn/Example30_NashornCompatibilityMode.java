package com.migration.java8.nashorn;

import jdk.nashorn.api.scripting.NashornScriptEngineFactory;
import javax.script.ScriptEngine;
import javax.script.ScriptException;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: Nashorn compatibility modes and options available
 * JDK 11 BEHAVIOR: Deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: CompilationError (in JDK 15+), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: package jdk.nashorn.api.scripting does not exist
 * 
 * MIGRATION FIX: Configure alternative engines with similar compatibility options
 * EFFORT LEVEL: Complex
 */
public class Example30_NashornCompatibilityMode {
    
    public static void main(String[] args) {
        try {
            demonstrateStrictMode();
            demonstrateES6Features();
            demonstrateCompatibilityOptions();
            demonstrateOptimizationLevels();
            demonstrateSecurityOptions();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void demonstrateStrictMode() throws ScriptException {
        System.out.println("=== Strict Mode ===");
        
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        
        // Create engine without strict mode
        ScriptEngine normalEngine = factory.getScriptEngine();
        
        // Create engine with strict mode
        String[] strictOptions = {"--strict"};
        ScriptEngine strictEngine = factory.getScriptEngine(strictOptions);
        
        // Test code that works in normal mode but fails in strict
        String testCode = "var x = 010; print('Octal literal: ' + x);"; // Octal literal
        
        System.out.println("Normal mode:");
        try {
            normalEngine.eval(testCode);
        } catch (ScriptException e) {
            System.out.println("Normal mode error: " + e.getMessage());
        }
        
        System.out.println("Strict mode:");
        try {
            strictEngine.eval(testCode);
        } catch (ScriptException e) {
            System.out.println("Strict mode error: " + e.getMessage());
        }
        
        // Test undefined variable access
        String undefinedTest = "print('Undefined variable: ' + undefinedVar);";
        
        System.out.println("\nUndefined variable test:");
        try {
            normalEngine.eval(undefinedTest);
        } catch (ScriptException e) {
            System.out.println("Normal mode: " + e.getMessage());
        }
        
        try {
            strictEngine.eval(undefinedTest);
        } catch (ScriptException e) {
            System.out.println("Strict mode: " + e.getMessage());
        }
    }
    
    private static void demonstrateES6Features() throws ScriptException {
        System.out.println("\n=== ES6 Features ===");
        
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        
        // Create engine with ES6 support
        String[] es6Options = {"--language=es6"};
        ScriptEngine es6Engine = factory.getScriptEngine(es6Options);
        
        // Test let/const declarations
        try {
            es6Engine.eval("let es6Variable = 'ES6 let variable'");
            es6Engine.eval("const ES6_CONSTANT = 'ES6 constant'");
            es6Engine.eval("print('ES6 let: ' + es6Variable)");
            es6Engine.eval("print('ES6 const: ' + ES6_CONSTANT)");
        } catch (ScriptException e) {
            System.out.println("ES6 let/const not supported: " + e.getMessage());
        }
        
        // Test arrow functions
        try {
            es6Engine.eval("var arrow = (x) => x * 2");
            es6Engine.eval("print('Arrow function result: ' + arrow(5))");
        } catch (ScriptException e) {
            System.out.println("Arrow functions not supported: " + e.getMessage());
        }
        
        // Test template literals
        try {
            es6Engine.eval("var name = 'World'");
            es6Engine.eval("var message = `Hello, ${name}!`");
            es6Engine.eval("print('Template literal: ' + message)");
        } catch (ScriptException e) {
            System.out.println("Template literals not supported: " + e.getMessage());
        }
        
        // Test for-of loops
        try {
            es6Engine.eval("var arr = [1, 2, 3]");
            es6Engine.eval("for (let item of arr) { print('For-of item: ' + item); }");
        } catch (ScriptException e) {
            System.out.println("For-of loops not supported: " + e.getMessage());
        }
    }
    
    private static void demonstrateCompatibilityOptions() throws ScriptException {
        System.out.println("\n=== Compatibility Options ===");
        
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        
        // Different compatibility configurations
        String[][] configurations = {
            {"--no-deprecation-warning"},
            {"--no-java"},
            {"--no-syntax-extensions"},
            {"--scripting"},
            {"--dump-on-error"}
        };
        
        for (String[] options : configurations) {
            System.out.println("\nTesting options: " + String.join(", ", options));
            try {
                ScriptEngine engine = factory.getScriptEngine(options);
                
                // Test basic functionality
                engine.eval("print('Engine created with options: " + String.join(", ", options) + "')");
                
                // Test Java access (will fail with --no-java)
                if (!String.join(",", options).contains("--no-java")) {
                    engine.eval("var System = Java.type('java.lang.System')");
                    engine.eval("System.out.println('Java access works')");
                } else {
                    try {
                        engine.eval("var System = Java.type('java.lang.System')");
                    } catch (ScriptException e) {
                        System.out.println("Java access blocked as expected");
                    }
                }
                
            } catch (Exception e) {
                System.out.println("Failed to create engine: " + e.getMessage());
            }
        }
    }
    
    private static void demonstrateOptimizationLevels() throws ScriptException {
        System.out.println("\n=== Optimization Levels ===");
        
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        
        // Test different optimization levels
        String[] optimizationOptions = {
            "--optimistic-types",
            "--lazy-compilation",
            "--persistent-code-cache"
        };
        
        for (String option : optimizationOptions) {
            System.out.println("\nTesting optimization: " + option);
            try {
                String[] options = {option};
                ScriptEngine engine = factory.getScriptEngine(options);
                
                // Run performance-sensitive code
                long startTime = System.currentTimeMillis();
                
                engine.eval("function fibonacci(n) {" +
                           "  if (n <= 1) return n;" +
                           "  return fibonacci(n - 1) + fibonacci(n - 2);" +
                           "}");
                
                engine.eval("var result = fibonacci(20)");
                Object result = engine.get("result");
                
                long endTime = System.currentTimeMillis();
                
                System.out.println("Result: " + result + ", Time: " + (endTime - startTime) + "ms");
                
            } catch (Exception e) {
                System.out.println("Optimization option not supported: " + e.getMessage());
            }
        }
    }
    
    private static void demonstrateSecurityOptions() throws ScriptException {
        System.out.println("\n=== Security Options ===");
        
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        
        // Test security-related options
        String[] securityOptions = {"--no-java", "--no-syntax-extensions"};
        ScriptEngine secureEngine = factory.getScriptEngine(securityOptions);
        
        // Test restricted operations
        System.out.println("Testing security restrictions:");
        
        // Java access should be blocked
        try {
            secureEngine.eval("var File = Java.type('java.io.File')");
            System.out.println("Java access allowed (unexpected)");
        } catch (ScriptException e) {
            System.out.println("Java access blocked: " + e.getMessage());
        }
        
        // Basic JavaScript should still work
        try {
            secureEngine.eval("var x = 10; var y = 20; var sum = x + y;");
            Object result = secureEngine.get("sum");
            System.out.println("Basic JavaScript works: " + result);
        } catch (ScriptException e) {
            System.out.println("Basic JavaScript failed: " + e.getMessage());
        }
        
        // Test with class filter (conceptual)
        System.out.println("\nClass filter concept (would be implemented in real scenario):");
        System.out.println("- Allow: java.lang.String, java.lang.Integer");
        System.out.println("- Block: java.io.File, java.lang.Process");
    }
    
    // Migration strategies (commented out)
    /*
    public static void migrationStrategies() {
        // Strategy 1: GraalVM JavaScript context configuration
        // Context context = Context.newBuilder("js")
        //     .allowAllAccess(false)
        //     .allowIO(false)
        //     .allowNativeAccess(false)
        //     .build();
        
        // Strategy 2: Rhino with custom context factory
        public static void configureRhino() {
            // org.mozilla.javascript.ContextFactory factory = new org.mozilla.javascript.ContextFactory() {
            //     @Override
            //     protected org.mozilla.javascript.Context makeContext() {
            //         org.mozilla.javascript.Context cx = super.makeContext();
            //         cx.setOptimizationLevel(-1); // Interpreted mode
            //         cx.setLanguageVersion(org.mozilla.javascript.Context.VERSION_ES6);
            //         return cx;
            //     }
            // };
        }
        
        // Strategy 3: Feature detection wrapper
        public static class EngineFeatureDetector {
            private final ScriptEngine engine;
            
            public EngineFeatureDetector(ScriptEngine engine) {
                this.engine = engine;
            }
            
            public boolean supportsES6() {
                try {
                    engine.eval("let test = 1");
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
            
            public boolean supportsJavaAccess() {
                try {
                    engine.eval("Java.type('java.lang.String')");
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
            
            public boolean supportsStrictMode() {
                try {
                    engine.eval("'use strict'; var x = 010;");
                    return false; // Should fail in strict mode
                } catch (Exception e) {
                    return true; // Exception means strict mode working
                }
            }
        }
        
        // Strategy 4: Configuration abstraction
        public static class JavaScriptEngineConfig {
            private boolean strictMode = false;
            private boolean es6Support = false;
            private boolean javaAccess = true;
            private int optimizationLevel = 0;
            
            // Getters and setters
            public boolean isStrictMode() { return strictMode; }
            public void setStrictMode(boolean strictMode) { this.strictMode = strictMode; }
            
            // Factory method
            public ScriptEngine createEngine() {
                // Create appropriate engine based on configuration
                // Handle different engine types and their specific options
                return null; // Implementation depends on available engines
            }
        }
    }
    */
}