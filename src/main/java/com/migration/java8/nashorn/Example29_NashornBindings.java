package com.migration.java8.nashorn;

import javax.script.*;
import java.util.Map;
import java.util.HashMap;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: Nashorn provides specific binding behaviors and global object access
 * JDK 11 BEHAVIOR: Deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: BehavioralChange (in alternative engines), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: Different binding behavior in alternative JavaScript engines
 * 
 * MIGRATION FIX: Adapt to alternative engine binding mechanisms
 * EFFORT LEVEL: Moderate
 */
public class Example29_NashornBindings {
    
    public static void main(String[] args) {
        try {
            demonstrateBasicBindings();
            demonstrateGlobalBindings();
            demonstrateEngineBindings();
            demonstrateBindingScopes();
            demonstrateDynamicBindings();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void demonstrateBasicBindings() throws ScriptException {
        System.out.println("=== Basic Bindings ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Set simple bindings
        engine.put("javaString", "Hello from Java");
        engine.put("javaNumber", 42);
        engine.put("javaBoolean", true);
        
        // Access from JavaScript
        engine.eval("print('Java string: ' + javaString)");
        engine.eval("print('Java number: ' + javaNumber)");
        engine.eval("print('Java boolean: ' + javaBoolean)");
        
        // Set JavaScript variables
        engine.eval("var jsString = 'Hello from JavaScript'");
        engine.eval("var jsNumber = 123");
        engine.eval("var jsObject = {name: 'JS Object', value: 456}");
        
        // Get values back to Java
        Object jsStringValue = engine.get("jsString");
        Object jsNumberValue = engine.get("jsNumber");
        Object jsObjectValue = engine.get("jsObject");
        
        System.out.println("From JS - String: " + jsStringValue);
        System.out.println("From JS - Number: " + jsNumberValue);
        System.out.println("From JS - Object: " + jsObjectValue);
    }
    
    private static void demonstrateGlobalBindings() throws ScriptException {
        System.out.println("\n=== Global Bindings ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Get global bindings
        Bindings globalBindings = engine.getBindings(ScriptContext.GLOBAL_SCOPE);
        if (globalBindings == null) {
            globalBindings = engine.createBindings();
            engine.setBindings(globalBindings, ScriptContext.GLOBAL_SCOPE);
        }
        
        // Set global variables
        globalBindings.put("globalVar", "I am global");
        globalBindings.put("globalConfig", createConfigMap());
        
        // Access global variables from JavaScript
        engine.eval("print('Global variable: ' + globalVar)");
        engine.eval("print('Global config name: ' + globalConfig.get('appName'))");
        engine.eval("print('Global config version: ' + globalConfig.get('version'))");
        
        // Modify global variables from JavaScript
        engine.eval("globalVar = 'Modified from JavaScript'");
        engine.eval("globalConfig.put('modified', true)");
        
        // Check modifications from Java
        System.out.println("Modified global var: " + globalBindings.get("globalVar"));
        @SuppressWarnings("unchecked")
        Map<String, Object> config = (Map<String, Object>) globalBindings.get("globalConfig");
        System.out.println("Config modified flag: " + config.get("modified"));
    }
    
    private static void demonstrateEngineBindings() throws ScriptException {
        System.out.println("\n=== Engine Bindings ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Get engine bindings
        Bindings engineBindings = engine.getBindings(ScriptContext.ENGINE_SCOPE);
        
        // Set engine-specific variables
        engineBindings.put("engineVar", "Engine scope variable");
        engineBindings.put("engineData", createDataMap());
        
        // Access engine variables
        engine.eval("print('Engine variable: ' + engineVar)");
        engine.eval("print('Engine data size: ' + engineData.size())");
        
        // List all bindings
        System.out.println("Engine bindings:");
        for (Map.Entry<String, Object> entry : engineBindings.entrySet()) {
            System.out.println("  " + entry.getKey() + " = " + entry.getValue());
        }
    }
    
    private static void demonstrateBindingScopes() throws ScriptException {
        System.out.println("\n=== Binding Scopes ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Set variables in different scopes
        Bindings globalBindings = engine.createBindings();
        globalBindings.put("scopeTest", "Global scope");
        engine.setBindings(globalBindings, ScriptContext.GLOBAL_SCOPE);
        
        Bindings engineBindings = engine.getBindings(ScriptContext.ENGINE_SCOPE);
        engineBindings.put("scopeTest", "Engine scope");
        
        // Engine scope takes precedence
        engine.eval("print('Scope test (should be engine): ' + scopeTest)");
        
        // Access specific scope
        engine.eval("print('Engine binding keys: ' + Object.keys(this))");
        
        // Create new bindings for evaluation
        Bindings customBindings = engine.createBindings();
        customBindings.put("scopeTest", "Custom scope");
        customBindings.put("customVar", "Only in custom");
        
        // Evaluate with custom bindings
        Object result = engine.eval("scopeTest + ' - ' + customVar", customBindings);
        System.out.println("Custom bindings result: " + result);
    }
    
    private static void demonstrateDynamicBindings() throws ScriptException {
        System.out.println("\n=== Dynamic Bindings ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Create dynamic object
        DynamicObject dynamicObj = new DynamicObject();
        engine.put("dynamicObj", dynamicObj);
        
        // Use dynamic object from JavaScript
        engine.eval("print('Dynamic object name: ' + dynamicObj.getName())");
        engine.eval("dynamicObj.setName('Modified from JS')");
        engine.eval("print('Modified name: ' + dynamicObj.getName())");
        
        // Add dynamic properties
        engine.eval("dynamicObj.dynamicProperty = 'Added from JavaScript'");
        engine.eval("print('Dynamic property: ' + dynamicObj.dynamicProperty)");
        
        // Function binding
        engine.put("javaFunction", (Runnable) () -> System.out.println("Java function executed"));
        engine.eval("javaFunction.run()");
        
        // Functional interface binding
        engine.put("calculator", (java.util.function.BiFunction<Integer, Integer, Integer>) 
            (a, b) -> a + b);
        engine.eval("var result = calculator.apply(10, 20)");
        engine.eval("print('Calculator result: ' + result)");
    }
    
    private static Map<String, Object> createConfigMap() {
        Map<String, Object> config = new HashMap<>();
        config.put("appName", "Nashorn Demo");
        config.put("version", "1.0");
        config.put("debug", true);
        return config;
    }
    
    private static Map<String, Object> createDataMap() {
        Map<String, Object> data = new HashMap<>();
        data.put("item1", "value1");
        data.put("item2", "value2");
        data.put("count", 100);
        return data;
    }
    
    // Dynamic object for demonstration
    public static class DynamicObject {
        private String name = "Dynamic Object";
        private Map<String, Object> properties = new HashMap<>();
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        // Allow dynamic property access (simplified)
        public void put(String key, Object value) {
            properties.put(key, value);
        }
        
        public Object get(String key) {
            return properties.get(key);
        }
    }
    
    // Migration strategies (commented out)
    /*
    public static void migrationStrategies() {
        // Strategy 1: Test engine capabilities
        public static boolean supportsBindings(ScriptEngine engine) {
            try {
                engine.put("test", "value");
                Object result = engine.get("test");
                return "value".equals(result);
            } catch (Exception e) {
                return false;
            }
        }
        
        // Strategy 2: Wrapper for consistent binding behavior
        public static class BindingWrapper {
            private final ScriptEngine engine;
            private final Map<String, Object> bindings = new HashMap<>();
            
            public BindingWrapper(ScriptEngine engine) {
                this.engine = engine;
            }
            
            public void put(String key, Object value) {
                bindings.put(key, value);
                try {
                    engine.put(key, value);
                } catch (Exception e) {
                    // Handle engine-specific issues
                }
            }
            
            public Object get(String key) {
                try {
                    return engine.get(key);
                } catch (Exception e) {
                    return bindings.get(key);
                }
            }
        }
        
        // Strategy 3: Engine abstraction
        public interface JavaScriptEngine {
            void setVariable(String name, Object value);
            Object getVariable(String name);
            Object eval(String script) throws Exception;
        }
        
        public static class NashornEngineAdapter implements JavaScriptEngine {
            private final ScriptEngine engine;
            
            public NashornEngineAdapter(ScriptEngine engine) {
                this.engine = engine;
            }
            
            @Override
            public void setVariable(String name, Object value) {
                engine.put(name, value);
            }
            
            @Override
            public Object getVariable(String name) {
                return engine.get(name);
            }
            
            @Override
            public Object eval(String script) throws Exception {
                return engine.eval(script);
            }
        }
    }
    */
}