package com.migration.java8.nashorn;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: Nashorn JavaScript engine available and works perfectly
 * JDK 11 BEHAVIOR: Nashorn deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: ClassNotFoundException (in JDK 15+), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: Warning: Nashorn engine is planned to be removed from a future JDK release
 * 
 * MIGRATION FIX: Use GraalVM JavaScript or alternative JavaScript engines
 * EFFORT LEVEL: Moderate
 */
public class Example21_NashornScriptEngine {
    
    public static void main(String[] args) {
        try {
            // Get Nashorn engine - will show deprecation warning in JDK 11
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("nashorn");
            
            if (engine == null) {
                System.out.println("Nashorn engine not available!");
                return;
            }
            
            System.out.println("Nashorn engine: " + engine.getClass().getName());
            
            // Basic JavaScript execution
            engine.eval("print('Hello from Nashorn JavaScript!')");
            
            // JavaScript variables and functions
            engine.eval("var message = 'Nashorn is working'");
            engine.eval("function greet(name) { return 'Hello, ' + name + '!'; }");
            
            // Get values from JavaScript
            Object message = engine.eval("message");
            Object greeting = engine.eval("greet('Java Developer')");
            
            System.out.println("Message from JS: " + message);
            System.out.println("Greeting from JS: " + greeting);
            
            // JavaScript with Java integration
            engine.eval("var System = Java.type('java.lang.System')");
            engine.eval("System.out.println('Java integration working!')");
            
        } catch (ScriptException e) {
            e.printStackTrace();
        }
    }
    
    // Migration alternatives (commented out)
    /*
    // Alternative 1: GraalVM JavaScript (add dependency: org.graalvm.js:js)
    public static void useGraalJS() {
        try {
            // With GraalVM dependency
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("graal.js");
            
            if (engine != null) {
                engine.eval("print('Hello from GraalVM JavaScript!')");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Alternative 2: Embedded V8 (add dependency: com.eclipsesource.j2v8:j2v8)
    public static void useV8() {
        // Using J2V8 library
        // V8 v8 = V8.createV8Runtime();
        // v8.executeScript("print('Hello from V8!')");
        // v8.release();
    }
    
    // Alternative 3: Rhino JavaScript (add dependency: org.mozilla:rhino)
    public static void useRhino() {
        try {
            ScriptEngineManager manager = new ScriptEngineManager();
            ScriptEngine engine = manager.getEngineByName("rhino");
            
            if (engine != null) {
                engine.eval("print('Hello from Rhino JavaScript!')");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}