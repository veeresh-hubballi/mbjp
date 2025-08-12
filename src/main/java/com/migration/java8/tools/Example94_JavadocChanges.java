package com.migration.java8.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: javadoc generates HTML4 output with frames
 * JDK 11 BEHAVIOR: javadoc generates HTML5 output by default, frames deprecated
 * 
 * ERROR TYPE: OutputFormat, DeprecationWarning
 * ERROR MESSAGE: HTML format and options differences
 * 
 * MIGRATION FIX: Update javadoc generation scripts, review HTML output
 * EFFORT LEVEL: Moderate
 */
public class Example94_JavadocChanges {
    
    public static void main(String[] args) {
        testJavadocAvailability();
        demonstrateJavadocChanges();
        showHTML5Changes();
        testModuleDocumentation();
    }
    
    private static void testJavadocAvailability() {
        System.out.println("=== javadoc Tool Changes Test ===");
        
        System.out.println("javadoc evolution from Java 8 to JDK 11+:");
        System.out.println("1. Java 8: HTML4 output with frames by default");
        System.out.println("2. JDK 9+: HTML5 output, new doclet API");
        System.out.println("3. JDK 11+: Frames deprecated, modern HTML5");
        
        try {
            Process process = Runtime.getRuntime().exec("javadoc --version");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            System.out.println("\njavadoc version:");
            boolean hasOutput = false;
            
            while ((line = reader.readLine()) != null) {
                System.out.println("  " + line);
                hasOutput = true;
            }
            
            if (!hasOutput) {
                while ((line = errorReader.readLine()) != null) {
                    System.out.println("  " + line);
                    hasOutput = true;
                }
            }
            
            boolean completed = process.waitFor(5, TimeUnit.SECONDS);
            int exitCode = completed ? process.exitValue() : -1;
            
            if (hasOutput || exitCode == 0) {
                System.out.println("✓ javadoc is available");
                testJavadocHelp();
            } else {
                System.out.println("✗ javadoc version check failed");
            }
            
        } catch (Exception e) {
            System.out.println("✗ javadoc error: " + e.getMessage());
            System.out.println("  javadoc is included with all JDK versions");
        }
    }
    
    private static void testJavadocHelp() {
        System.out.println("\njavadoc help options:");
        
        try {
            Process process = Runtime.getRuntime().exec("javadoc --help");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            int lineCount = 0;
            final int MAX_LINES = 15;
            
            System.out.println("  Key options (first " + MAX_LINES + " lines):");
            while ((line = reader.readLine()) != null && lineCount < MAX_LINES) {
                if (line.trim().startsWith("-") || line.contains("Usage:") || line.contains("Options:")) {
                    System.out.println("    " + line);
                }
                lineCount++;
            }
            
            if (lineCount >= MAX_LINES) {
                System.out.println("    ... (help output truncated)");
            }
            
        } catch (Exception e) {
            System.out.println("  Error getting javadoc help: " + e.getMessage());
        }
    }
    
    private static void demonstrateJavadocChanges() {
        System.out.println("\n=== javadoc Changes Demonstration ===");
        
        System.out.println("Key changes in javadoc from Java 8 to JDK 11+:");
        
        System.out.println("\n1. HTML Output Format:");
        System.out.println("  • Java 8: HTML4 with frames");
        System.out.println("  • JDK 11+: HTML5 without frames (default)");
        System.out.println("  • Modern responsive design");
        System.out.println("  • Built-in search functionality");
        
        System.out.println("\n2. Doclet API Changes:");
        System.out.println("  • Completely new doclet API in JDK 9+");
        System.out.println("  • Old doclets are incompatible");
        System.out.println("  • New jdk.javadoc.doclet package");
        System.out.println("  • Enhanced tree API for documentation");
        
        System.out.println("\n3. Module Support:");
        System.out.println("  • Module documentation generation");
        System.out.println("  • --module-source-path option");
        System.out.println("  • Module summary pages");
        System.out.println("  • Enhanced navigation for modules");
        
        // Try to create and document a test class
        try {
            createTestJavaClass();
        } catch (Exception e) {
            System.out.println("Error in javadoc demonstration: " + e.getMessage());
        }
    }
    
    private static void createTestJavaClass() throws IOException {
        System.out.println("\nCreating test Java class for documentation:");
        
        Path tempDir = Files.createTempDirectory("javadoc-test");
        Path packageDir = tempDir.resolve("com").resolve("example").resolve("test");
        Files.createDirectories(packageDir);
        
        // Create comprehensive Java class with JavaDoc
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "/**\n" +
            " * A comprehensive example class for testing javadoc changes.\n" +
            " * <p>\n" +
            " * This class demonstrates various JavaDoc features including:\n" +
            " * <ul>\n" +
            " *   <li>Method documentation</li>\n" +
            " *   <li>Parameter and return documentation</li>\n" +
            " *   <li>Exception documentation</li>\n" +
            " *   <li>HTML formatting</li>\n" +
            " * </ul>\n" +
            " * \n" +
            " * @author Migration Test\n" +
            " * @version 1.0\n" +
            " * @since JDK 8\n" +
            " * @see java.lang.String\n" +
            " */\n" +
            "public class TestDocumentation {\n" +
            "    \n" +
            "    /**\n" +
            "     * A constant field for demonstration.\n" +
            "     */\n" +
            "    public static final String CONSTANT = \"test-value\";\n" +
            "    \n" +
            "    /**\n" +
            "     * Private field for internal state.\n" +
            "     */\n" +
            "    private int internalValue;\n" +
            "    \n" +
            "    /**\n" +
            "     * Default constructor.\n" +
            "     */\n" +
            "    public TestDocumentation() {\n" +
            "        this.internalValue = 0;\n" +
            "    }\n" +
            "    \n" +
            "    /**\n" +
            "     * Constructor with initial value.\n" +
            "     * \n" +
            "     * @param initialValue the initial value to set\n" +
            "     * @throws IllegalArgumentException if initialValue is negative\n" +
            "     */\n" +
            "    public TestDocumentation(int initialValue) {\n" +
            "        if (initialValue < 0) {\n" +
            "            throw new IllegalArgumentException(\"Initial value cannot be negative\");\n" +
            "        }\n" +
            "        this.internalValue = initialValue;\n" +
            "    }\n" +
            "    \n" +
            "    /**\n" +
            "     * Gets the current value.\n" +
            "     * \n" +
            "     * @return the current value\n" +
            "     * @see #setValue(int)\n" +
            "     */\n" +
            "    public int getValue() {\n" +
            "        return internalValue;\n" +
            "    }\n" +
            "    \n" +
            "    /**\n" +
            "     * Sets a new value.\n" +
            "     * \n" +
            "     * @param value the new value to set\n" +
            "     * @throws IllegalArgumentException if value is negative\n" +
            "     * @see #getValue()\n" +
            "     */\n" +
            "    public void setValue(int value) {\n" +
            "        if (value < 0) {\n" +
            "            throw new IllegalArgumentException(\"Value cannot be negative\");\n" +
            "        }\n" +
            "        this.internalValue = value;\n" +
            "    }\n" +
            "}\n";
        
        Path javaFile = packageDir.resolve("TestDocumentation.java");
        Files.write(javaFile, javaCode.getBytes());
        
        System.out.println("  ✓ Test class created: " + javaFile);
        
        // Generate javadoc
        generateJavadoc(tempDir, javaFile);
        
        // Clean up
        cleanupDirectory(tempDir);
    }
    
    private static void generateJavadoc(Path baseDir, Path javaFile) {
        System.out.println("\nGenerating javadoc:");
        
        try {
            Path outputDir = baseDir.resolve("docs");
            Files.createDirectories(outputDir);
            
            // Build javadoc command
            String javadocCommand = String.format(
                "javadoc -d %s -sourcepath %s -subpackages com",
                outputDir.toString(),
                baseDir.toString()
            );
            
            System.out.println("  Running: " + javadocCommand);
            
            Process process = Runtime.getRuntime().exec(javadocCommand);
            
            // Capture output
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            System.out.println("  javadoc output:");
            while ((line = reader.readLine()) != null) {
                System.out.println("    " + line);
            }
            
            // Show any errors/warnings
            while ((line = errorReader.readLine()) != null) {
                System.out.println("    Warning/Error: " + line);
            }
            
            boolean completed = process.waitFor(30, TimeUnit.SECONDS);
            int exitCode = completed ? process.exitValue() : -1;
            
            if (exitCode == 0) {
                System.out.println("  ✓ javadoc generation completed successfully");
                analyzeGeneratedDocs(outputDir);
            } else {
                System.out.println("  ✗ javadoc generation failed with exit code: " + exitCode);
            }
            
        } catch (Exception e) {
            System.out.println("  Error generating javadoc: " + e.getMessage());
        }
    }
    
    private static void analyzeGeneratedDocs(Path docsDir) {
        System.out.println("\n  Analyzing generated documentation:");
        
        try {
            // Check for key files
            Path indexFile = docsDir.resolve("index.html");
            Path packageListFile = docsDir.resolve("package-list");
            Path elementListFile = docsDir.resolve("element-list");
            
            if (Files.exists(indexFile)) {
                System.out.println("    ✓ index.html generated");
                
                // Read first few lines to check HTML version
                String content = Files.readString(indexFile);
                if (content.contains("<!DOCTYPE html>")) {
                    System.out.println("    ✓ HTML5 DOCTYPE detected");
                } else if (content.contains("<!DOCTYPE HTML")) {
                    System.out.println("    ⚠ HTML4 DOCTYPE detected (older javadoc)");
                }
                
                if (content.contains("<meta charset=")) {
                    System.out.println("    ✓ Modern charset declaration");
                }
                
                if (content.contains("<nav")) {
                    System.out.println("    ✓ HTML5 nav elements detected");
                }
            } else {
                System.out.println("    ✗ index.html not found");
            }
            
            if (Files.exists(packageListFile)) {
                System.out.println("    ✓ package-list generated (legacy)");
            }
            
            if (Files.exists(elementListFile)) {
                System.out.println("    ✓ element-list generated (JDK 10+)");
            }
            
            // Check for CSS files
            Path stylesheetFile = docsDir.resolve("stylesheet.css");
            if (Files.exists(stylesheetFile)) {
                System.out.println("    ✓ stylesheet.css generated");
            }
            
        } catch (Exception e) {
            System.out.println("    Error analyzing docs: " + e.getMessage());
        }
    }
    
    private static void showHTML5Changes() {
        System.out.println("\n=== HTML5 Changes in JDK 11+ javadoc ===");
        
        System.out.println("Key HTML5 improvements:");
        
        System.out.println("\n1. DOCTYPE and Structure:");
        System.out.println("  Before (JDK 8): <!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 4.01...\">");
        System.out.println("  After (JDK 11+): <!DOCTYPE html>");
        
        System.out.println("\n2. Semantic Elements:");
        System.out.println("  • <nav> for navigation");
        System.out.println("  • <main> for main content");
        System.out.println("  • <section> for content sections");
        System.out.println("  • <header> and <footer> elements");
        
        System.out.println("\n3. Charset Declaration:");
        System.out.println("  Before: <meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\">");
        System.out.println("  After: <meta charset=\"UTF-8\">");
        
        System.out.println("\n4. CSS and JavaScript:");
        System.out.println("  • Modern CSS3 features");
        System.out.println("  • Responsive design elements");
        System.out.println("  • Improved JavaScript for search");
        System.out.println("  • Better accessibility features");
        
        System.out.println("\n5. New Options:");
        demonstrateNewOptions();
    }
    
    private static void demonstrateNewOptions() {
        System.out.println("\nNew javadoc options in JDK 11+:");
        
        System.out.println("\n  HTML Output Options:");
        System.out.println("    -html5              Generate HTML5 output (default in JDK 11+)");
        System.out.println("    --frames / --no-frames    Control frame generation");
        System.out.println("    --allow-script-in-comments Allow JavaScript in comments");
        
        System.out.println("\n  Module Options:");
        System.out.println("    --module <module>          Document specified modules");
        System.out.println("    --module-path <path>       Location of modules");
        System.out.println("    --module-source-path <path> Location of module source");
        System.out.println("    --add-modules <modules>    Additional modules to document");
        
        System.out.println("\n  Search Options:");
        System.out.println("    --enable-preview           Enable preview language features");
        System.out.println("    --show-module-contents     Show module contents in overview");
        System.out.println("    --show-packages <value>    Control package visibility");
        System.out.println("    --show-types <value>       Control type visibility");
        System.out.println("    --show-members <value>     Control member visibility");
        
        testNewOptionsAvailability();
    }
    
    private static void testNewOptionsAvailability() {
        System.out.println("\nTesting new options availability:");
        
        // Test a few key new options
        String[] testOptions = {
            "-html5",
            "--no-frames",
            "--module-path",
            "--show-module-contents"
        };
        
        for (String option : testOptions) {
            testOptionAvailability(option);
        }
    }
    
    private static void testOptionAvailability(String option) {
        try {
            // Try to run javadoc with the option and --help to see if it's recognized
            Process process = Runtime.getRuntime().exec("javadoc " + option + " --help");
            
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String line;
            boolean optionError = false;
            
            while ((line = errorReader.readLine()) != null) {
                if (line.contains("invalid flag") || line.contains("unrecognized option")) {
                    optionError = true;
                    break;
                }
            }
            
            boolean completed = process.waitFor(5, TimeUnit.SECONDS);
            
            if (!optionError && completed) {
                System.out.println("  ✓ " + option + " - Available");
            } else {
                System.out.println("  ✗ " + option + " - Not available (older JDK)");
            }
            
        } catch (Exception e) {
            System.out.println("  ? " + option + " - Could not test: " + e.getMessage());
        }
    }
    
    private static void testModuleDocumentation() {
        System.out.println("\n=== Module Documentation Test ===");
        
        System.out.println("Testing module documentation features:");
        
        try {
            createModularExample();
        } catch (Exception e) {
            System.out.println("Error in module documentation test: " + e.getMessage());
        }
        
        provideMigrationGuidance();
    }
    
    private static void createModularExample() throws IOException {
        System.out.println("\nCreating modular example for documentation:");
        
        Path tempDir = Files.createTempDirectory("javadoc-module-test");
        Path moduleDir = tempDir.resolve("com.example.api");
        Files.createDirectories(moduleDir);
        
        // Create module-info.java
        String moduleInfo = "/**\n" +
            " * Example module for testing javadoc module support.\n" +
            " * \n" +
            " * @author Migration Test\n" +
            " * @version 1.0\n" +
            " * @since JDK 11\n" +
            " */\n" +
            "module com.example.api {\n" +
            "    exports com.example.api.public;\n" +
            "    exports com.example.api.service;\n" +
            "    uses com.example.api.service.PluginService;\n" +
            "}\n";
        
        Path moduleInfoFile = moduleDir.resolve("module-info.java");
        Files.write(moduleInfoFile, moduleInfo.getBytes());
        
        System.out.println("  ✓ Modular example created");
        
        // Generate module documentation
        generateModuleDocumentation(tempDir);
        
        // Clean up
        cleanupDirectory(tempDir);
    }
    
    private static void generateModuleDocumentation(Path baseDir) {
        System.out.println("\n  Generating module documentation:");
        
        try {
            Path outputDir = baseDir.resolve("module-docs");
            Files.createDirectories(outputDir);
            
            // Build module javadoc command
            String javadocCommand = String.format(
                "javadoc -d %s --module-source-path %s --module com.example.api",
                outputDir.toString(),
                baseDir.toString()
            );
            
            System.out.println("    Running: " + javadocCommand);
            
            Process process = Runtime.getRuntime().exec(javadocCommand);
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("      " + line);
            }
            
            while ((line = errorReader.readLine()) != null) {
                System.out.println("      Error: " + line);
            }
            
            boolean completed = process.waitFor(30, TimeUnit.SECONDS);
            int exitCode = completed ? process.exitValue() : -1;
            
            if (exitCode == 0) {
                System.out.println("    ✓ Module documentation generated successfully");
            } else {
                System.out.println("    ✗ Module documentation failed (may require JDK 11+)");
                System.out.println("      This is expected on older JDK versions");
            }
            
        } catch (Exception e) {
            System.out.println("    Error generating module docs: " + e.getMessage());
        }
    }
    
    private static void provideMigrationGuidance() {
        System.out.println("\n=== javadoc Migration Guidance ===");
        
        System.out.println("Key considerations for javadoc migration:");
        
        System.out.println("\n1. HTML Output Changes:");
        System.out.println("  • HTML5 is now the default (use -html4 for legacy)");
        System.out.println("  • Frames are deprecated (use --no-frames)");
        System.out.println("  • Modern CSS and responsive design");
        System.out.println("  • Improved accessibility features");
        
        System.out.println("\n2. Doclet API Changes:");
        System.out.println("  • New doclet API in JDK 9+ (incompatible with old API)");
        System.out.println("  • Custom doclets need to be rewritten");
        System.out.println("  • Use jdk.javadoc.doclet.Doclet interface");
        
        System.out.println("\n3. Module Support:");
        System.out.println("  • --module-source-path for modular projects");
        System.out.println("  • --module to specify modules to document");
        System.out.println("  • Module documentation in module-info.java");
        System.out.println("  • Enhanced module summaries and navigation");
        
        System.out.println("\n4. Migration Checklist:");
        System.out.println("  ☐ Update build scripts to use new options");
        System.out.println("  ☐ Test HTML5 output with existing CSS");
        System.out.println("  ☐ Migrate custom doclets to new API");
        System.out.println("  ☐ Add module documentation if using modules");
        System.out.println("  ☐ Update CI/CD javadoc generation");
        System.out.println("  ☐ Test with different browsers and devices");
        
        System.out.println("\nMigration Benefits:");
        System.out.println("  ✓ javadoc improvements available in JDK 9+");
        System.out.println("  ✓ Better HTML5 output and accessibility");
        System.out.println("  ✓ Built-in search functionality");
        System.out.println("  ✓ Enhanced module support");
        System.out.println("  ✓ Modern responsive design");
        System.out.println("  ✓ Improved navigation and usability");
    }
    
    private static void cleanupDirectory(Path directory) {
        try {
            Files.walk(directory)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        // Ignore cleanup errors
                    }
                });
        } catch (IOException e) {
            // Ignore cleanup errors
        }
    }
}