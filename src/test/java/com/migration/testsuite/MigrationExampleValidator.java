package com.migration.testsuite;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Validates individual migration examples for correctness and completeness.
 * Performs deep validation of example behavior and output.
 */
public class MigrationExampleValidator {
    
    private static final Pattern SECTION_HEADER_PATTERN = Pattern.compile("=== .+ ===");
    private static final Pattern TEST_PATTERN = Pattern.compile("(?i)(test|testing|demonstration|example)");
    private static final Pattern VERSION_PATTERN = Pattern.compile("(?i)(java\\s*[89]|jdk\\s*(8|9|1[0-9]|2[0-9]))");
    private static final Pattern ERROR_PATTERN = Pattern.compile("(?i)(error|exception|fail|warning)");
    private static final Pattern SUCCESS_PATTERN = Pattern.compile("(?i)(success|✓|passed|completed|available)");
    
    /**
     * Validates a migration example class comprehensively
     */
    public ValidationResult validateExample(String className, Class<?> exampleClass) {
        ValidationResult result = new ValidationResult(className);
        
        try {
            // 1. Validate class structure
            validateClassStructure(exampleClass, result);
            
            // 2. Execute and capture output
            String output = executeExample(exampleClass);
            result.setOutput(output);
            
            // 3. Validate output content
            validateOutputContent(className, output, result);
            
            // 4. Validate expected behaviors
            validateExpectedBehaviors(className, output, result);
            
            // 5. Check for common issues
            checkCommonIssues(output, result);
            
        } catch (Exception e) {
            result.addError("Validation failed: " + e.getMessage());
        }
        
        return result;
    }
    
    private void validateClassStructure(Class<?> clazz, ValidationResult result) {
        // Check for main method
        try {
            Method mainMethod = clazz.getMethod("main", String[].class);
            if (!java.lang.reflect.Modifier.isStatic(mainMethod.getModifiers())) {
                result.addWarning("Main method should be static");
            }
            if (!java.lang.reflect.Modifier.isPublic(mainMethod.getModifiers())) {
                result.addWarning("Main method should be public");
            }
        } catch (NoSuchMethodException e) {
            result.addError("Missing main method");
        }
        
        // Check class documentation
        if (clazz.getAnnotation(Deprecated.class) == null) {
            // Look for JavaDoc comments (this is a simplified check)
            String className = clazz.getSimpleName();
            if (!className.startsWith("Example")) {
                result.addWarning("Class should follow Example naming convention");
            }
        }
        
        // Check package structure
        String packageName = clazz.getPackage().getName();
        if (!packageName.startsWith("com.migration.java8")) {
            result.addWarning("Class should be in com.migration.java8 package hierarchy");
        }
    }
    
    private String executeExample(Class<?> clazz) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        
        try {
            System.setOut(new PrintStream(baos));
            System.setErr(new PrintStream(baos));
            
            Method mainMethod = clazz.getMethod("main", String[].class);
            mainMethod.invoke(null, (Object) new String[0]);
            
            return baos.toString();
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
    
    private void validateOutputContent(String className, String output, ValidationResult result) {
        if (output == null || output.trim().isEmpty()) {
            result.addError("Example produces no output");
            return;
        }
        
        // Check for section headers
        if (!SECTION_HEADER_PATTERN.matcher(output).find()) {
            result.addWarning("Output should contain section headers (=== ... ===)");
        }
        
        // Check for test sections
        if (!TEST_PATTERN.matcher(output).find()) {
            result.addWarning("Output should contain test/demonstration sections");
        }
        
        // Check for version references
        if (!VERSION_PATTERN.matcher(output).find()) {
            result.addWarning("Output should reference Java/JDK versions");
        }
        
        // Check output length (should be substantial)
        if (output.length() < 500) {
            result.addWarning("Output seems too short for a comprehensive example");
        }
        
        // Check for balanced content
        long lineCount = output.lines().count();
        if (lineCount < 20) {
            result.addWarning("Example should produce more detailed output");
        }
    }
    
    private void validateExpectedBehaviors(String className, String output, ValidationResult result) {
        // Category-specific validations
        CategoryType category = determineCategoryType(className);
        
        switch (category) {
            case REMOVED_APIS -> validateRemovedAPIs(output, result);
            case NASHORN -> validateNashorn(output, result);
            case CLASS_LOADING -> validateClassLoading(output, result);
            case SECURITY -> validateSecurity(output, result);
            case GC_MEMORY -> validateGCMemory(output, result);
            case STRINGS -> validateStrings(output, result);
            case MODULES -> validateModules(output, result);
            case XML -> validateXML(output, result);
            case TOOLS -> validateTools(output, result);
            default -> result.addWarning("Unknown category type");
        }
    }
    
    private CategoryType determineCategoryType(String className) {
        String lowerClassName = className.toLowerCase();
        
        if (lowerClassName.contains("removed")) return CategoryType.REMOVED_APIS;
        if (lowerClassName.contains("nashorn")) return CategoryType.NASHORN;
        if (lowerClassName.contains("classloading")) return CategoryType.CLASS_LOADING;
        if (lowerClassName.contains("security")) return CategoryType.SECURITY;
        if (lowerClassName.contains("gc")) return CategoryType.GC_MEMORY;
        if (lowerClassName.contains("strings")) return CategoryType.STRINGS;
        if (lowerClassName.contains("modules")) return CategoryType.MODULES;
        if (lowerClassName.contains("xml")) return CategoryType.XML;
        if (lowerClassName.contains("tools")) return CategoryType.TOOLS;
        
        return CategoryType.UNKNOWN;
    }
    
    private void validateRemovedAPIs(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        if (!lowerOutput.contains("deprecated") && !lowerOutput.contains("removed") && 
            !lowerOutput.contains("not available") && !lowerOutput.contains("not found")) {
            result.addWarning("Removed API example should mention deprecation/removal");
        }
        
        if (!lowerOutput.contains("alternative") && !lowerOutput.contains("replacement") &&
            !lowerOutput.contains("migration")) {
            result.addWarning("Should provide migration guidance or alternatives");
        }
    }
    
    private void validateNashorn(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        if (!lowerOutput.contains("javascript") && !lowerOutput.contains("script") &&
            !lowerOutput.contains("nashorn")) {
            result.addWarning("Nashorn example should mention JavaScript/scripting");
        }
        
        if (!lowerOutput.contains("graalvm") && !lowerOutput.contains("alternative")) {
            result.addWarning("Should mention GraalVM or alternatives to Nashorn");
        }
    }
    
    private void validateClassLoading(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        if (!lowerOutput.contains("classloader") && !lowerOutput.contains("class") &&
            !lowerOutput.contains("loading") && !lowerOutput.contains("reflection")) {
            result.addWarning("Class loading example should mention ClassLoader/reflection concepts");
        }
        
        if (!lowerOutput.contains("module") && !lowerOutput.contains("access")) {
            result.addWarning("Should discuss module system impact on class loading");
        }
    }
    
    private void validateSecurity(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        List<String> securityKeywords = Arrays.asList("security", "tls", "ssl", "certificate", 
                                                     "cipher", "crypto", "algorithm", "key");
        
        boolean hasSecurityContent = securityKeywords.stream()
            .anyMatch(lowerOutput::contains);
        
        if (!hasSecurityContent) {
            result.addWarning("Security example should mention security-related concepts");
        }
    }
    
    private void validateGCMemory(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        List<String> gcKeywords = Arrays.asList("gc", "garbage", "memory", "heap", "metaspace", 
                                               "collector", "g1", "parallel", "cms");
        
        boolean hasGCContent = gcKeywords.stream()
            .anyMatch(lowerOutput::contains);
        
        if (!hasGCContent) {
            result.addWarning("GC example should mention garbage collection/memory concepts");
        }
    }
    
    private void validateStrings(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        if (!lowerOutput.contains("string") && !lowerOutput.contains("character") &&
            !lowerOutput.contains("encoding") && !lowerOutput.contains("compact")) {
            result.addWarning("String example should mention string/character handling");
        }
    }
    
    private void validateModules(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        if (!lowerOutput.contains("module") && !lowerOutput.contains("export") &&
            !lowerOutput.contains("requires") && !lowerOutput.contains("access")) {
            result.addWarning("Module example should mention module system concepts");
        }
        
        // Check for specific module concepts
        boolean hasModuleConcepts = lowerOutput.contains("module-info") ||
                                   lowerOutput.contains("exports") ||
                                   lowerOutput.contains("requires") ||
                                   lowerOutput.contains("opens");
        
        if (!hasModuleConcepts) {
            result.addWarning("Should demonstrate specific module system features");
        }
    }
    
    private void validateXML(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        if (!lowerOutput.contains("xml") && !lowerOutput.contains("parser") &&
            !lowerOutput.contains("xpath") && !lowerOutput.contains("xslt") &&
            !lowerOutput.contains("dom") && !lowerOutput.contains("sax")) {
            result.addWarning("XML example should mention XML processing concepts");
        }
    }
    
    private void validateTools(String output, ValidationResult result) {
        String lowerOutput = output.toLowerCase();
        
        List<String> toolKeywords = Arrays.asList("tool", "command", "javac", "javap", "jar", 
                                                 "javadoc", "jshell", "jlink", "jdeps");
        
        boolean hasToolContent = toolKeywords.stream()
            .anyMatch(lowerOutput::contains);
        
        if (!hasToolContent) {
            result.addWarning("Tool example should mention tools/commands");
        }
    }
    
    private void checkCommonIssues(String output, ValidationResult result) {
        // Check for stack traces (might indicate unhandled exceptions)
        if (output.contains("at java.") || output.contains("at sun.") || output.contains("at com.")) {
            result.addWarning("Output contains stack trace - may indicate unhandled exception");
        }
        
        // Check for error patterns
        long errorCount = ERROR_PATTERN.matcher(output).results().count();
        long successCount = SUCCESS_PATTERN.matcher(output).results().count();
        
        if (errorCount > successCount * 2) {
            result.addWarning("Output contains many error messages - verify expected behavior");
        }
        
        // Check for incomplete output (common patterns)
        if (output.contains("...") && output.contains("truncated")) {
            result.addInfo("Output appears to be truncated for readability");
        }
        
        // Check for proper formatting
        if (!output.contains("\n")) {
            result.addWarning("Output should be multi-line for better readability");
        }
    }
    
    // Enums and data classes
    
    private enum CategoryType {
        REMOVED_APIS, NASHORN, CLASS_LOADING, SECURITY, GC_MEMORY,
        STRINGS, MODULES, XML, TOOLS, UNKNOWN
    }
    
    public static class ValidationResult {
        private final String className;
        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();
        private final List<String> info = new ArrayList<>();
        private String output;
        
        public ValidationResult(String className) {
            this.className = className;
        }
        
        public void addError(String error) { errors.add(error); }
        public void addWarning(String warning) { warnings.add(warning); }
        public void addInfo(String info) { this.info.add(info); }
        
        public void setOutput(String output) { this.output = output; }
        
        public boolean hasErrors() { return !errors.isEmpty(); }
        public boolean hasWarnings() { return !warnings.isEmpty(); }
        public boolean isValid() { return errors.isEmpty(); }
        
        public String getClassName() { return className; }
        public List<String> getErrors() { return errors; }
        public List<String> getWarnings() { return warnings; }
        public List<String> getInfo() { return info; }
        public String getOutput() { return output; }
        
        public String generateReport() {
            StringBuilder report = new StringBuilder();
            
            report.append("=== Validation Report: ").append(getSimpleClassName()).append(" ===\n");
            
            if (isValid()) {
                report.append("✅ PASSED - No validation errors\n");
            } else {
                report.append("❌ FAILED - Validation errors found\n");
            }
            
            if (!errors.isEmpty()) {
                report.append("\nErrors:\n");
                errors.forEach(error -> report.append("  ❌ ").append(error).append("\n"));
            }
            
            if (!warnings.isEmpty()) {
                report.append("\nWarnings:\n");
                warnings.forEach(warning -> report.append("  ⚠️  ").append(warning).append("\n"));
            }
            
            if (!info.isEmpty()) {
                report.append("\nInfo:\n");
                info.forEach(infoItem -> report.append("  ℹ️  ").append(infoItem).append("\n"));
            }
            
            if (output != null) {
                report.append("\nOutput length: ").append(output.length()).append(" characters\n");
                report.append("Output lines: ").append(output.lines().count()).append("\n");
            }
            
            return report.toString();
        }
        
        private String getSimpleClassName() {
            return className.substring(className.lastIndexOf('.') + 1);
        }
    }
}