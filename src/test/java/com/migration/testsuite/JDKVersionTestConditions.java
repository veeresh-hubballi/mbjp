package com.migration.testsuite;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.lang.annotation.*;

/**
 * Custom test conditions for JDK version-specific testing.
 * Provides fine-grained control over test execution based on JDK features.
 */
public class JDKVersionTestConditions {
    
    /**
     * Annotation to enable tests only when module system is available (JDK 9+)
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @org.junit.jupiter.api.extension.ExtendWith(ModuleSystemCondition.class)
    public @interface EnabledOnModuleSystem {
    }
    
    /**
     * Annotation to enable tests only on Java 8 (for legacy compatibility)
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @org.junit.jupiter.api.extension.ExtendWith(Java8OnlyCondition.class)
    public @interface EnabledOnJava8Only {
    }
    
    /**
     * Annotation to enable tests only when specific tools are available
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @org.junit.jupiter.api.extension.ExtendWith(ToolAvailabilityCondition.class)
    public @interface RequiresTool {
        String[] value(); // Tool names like "jshell", "jlink", "jdeps"
    }
    
    /**
     * Annotation to enable tests only when Nashorn is available (removed in JDK 15+)
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @org.junit.jupiter.api.extension.ExtendWith(NashornAvailabilityCondition.class)
    public @interface RequiresNashorn {
    }
    
    // Condition implementations
    
    public static class ModuleSystemCondition implements ExecutionCondition {
        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            try {
                // Try to access Module class (available in JDK 9+)
                Class.forName("java.lang.Module");
                return ConditionEvaluationResult.enabled("Module system is available");
            } catch (ClassNotFoundException e) {
                return ConditionEvaluationResult.disabled("Module system not available (requires JDK 9+)");
            }
        }
    }
    
    public static class Java8OnlyCondition implements ExecutionCondition {
        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            String version = System.getProperty("java.version");
            if (version.startsWith("1.8")) {
                return ConditionEvaluationResult.enabled("Running on Java 8");
            } else {
                return ConditionEvaluationResult.disabled("Not running on Java 8 (version: " + version + ")");
            }
        }
    }
    
    public static class ToolAvailabilityCondition implements ExecutionCondition {
        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            RequiresTool annotation = context.getElement()
                .map(element -> element.getAnnotation(RequiresTool.class))
                .orElse(null);
            
            if (annotation == null) {
                return ConditionEvaluationResult.enabled("No tool requirements specified");
            }
            
            String[] requiredTools = annotation.value();
            StringBuilder missingTools = new StringBuilder();
            
            for (String tool : requiredTools) {
                if (!isToolAvailable(tool)) {
                    if (missingTools.length() > 0) {
                        missingTools.append(", ");
                    }
                    missingTools.append(tool);
                }
            }
            
            if (missingTools.length() > 0) {
                return ConditionEvaluationResult.disabled("Required tools not available: " + missingTools);
            } else {
                return ConditionEvaluationResult.enabled("All required tools are available");
            }
        }
        
        private boolean isToolAvailable(String tool) {
            try {
                Process process = Runtime.getRuntime().exec(tool + " --version");
                process.waitFor();
                return process.exitValue() == 0;
            } catch (Exception e) {
                // Try alternative version command
                try {
                    Process process = Runtime.getRuntime().exec(tool + " -version");
                    process.waitFor();
                    return process.exitValue() == 0;
                } catch (Exception e2) {
                    return false;
                }
            }
        }
    }
    
    public static class NashornAvailabilityCondition implements ExecutionCondition {
        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            try {
                // Try to create Nashorn engine
                javax.script.ScriptEngineManager manager = new javax.script.ScriptEngineManager();
                javax.script.ScriptEngine engine = manager.getEngineByName("nashorn");
                
                if (engine != null) {
                    return ConditionEvaluationResult.enabled("Nashorn JavaScript engine is available");
                } else {
                    return ConditionEvaluationResult.disabled("Nashorn JavaScript engine not available");
                }
            } catch (Exception e) {
                return ConditionEvaluationResult.disabled("Error checking Nashorn availability: " + e.getMessage());
            }
        }
    }
}