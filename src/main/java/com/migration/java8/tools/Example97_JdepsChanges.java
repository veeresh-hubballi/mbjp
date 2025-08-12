package com.migration.java8.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * BREAKING CHANGE TYPE: Feature Enhancement
 * 
 * JAVA 8 BEHAVIOR: jdeps with basic dependency analysis
 * JDK 11 BEHAVIOR: Enhanced jdeps with module analysis and better reporting
 * 
 * ERROR TYPE: Feature, Enhancement
 * ERROR MESSAGE: New options and enhanced functionality
 * 
 * MIGRATION FIX: Learn new jdeps features for better dependency analysis
 * EFFORT LEVEL: Simple (tool enhancement)
 */
public class Example97_JdepsChanges {
    
    public static void main(String[] args) {
        testJdepsAvailability();
        demonstrateJdepsEvolution();
        showModuleAnalysisFeatures();
        provideMigrationAnalysis();
    }
    
    private static void testJdepsAvailability() {
        System.out.println("=== jdeps Tool Evolution Test ===");
        
        System.out.println("jdeps evolution from Java 8 to JDK 11+:");
        System.out.println("1. Java 8: Basic dependency analysis");
        System.out.println("2. JDK 9+: Module analysis and enhanced reporting");
        System.out.println("3. JDK 11+: Improved migration support and suggestions");
        
        try {
            Process process = Runtime.getRuntime().exec("jdeps --version");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            System.out.println("\njdeps version:");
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
                System.out.println("✓ jdeps is available");
                testJdepsHelp();
            } else {
                System.out.println("✗ jdeps version check failed");
            }
            
        } catch (Exception e) {
            System.out.println("✗ jdeps error: " + e.getMessage());
            System.out.println("  jdeps is included with all JDK versions");
        }
    }
    
    private static void testJdepsHelp() {
        System.out.println("\njdeps help options:");
        
        try {
            Process process = Runtime.getRuntime().exec("jdeps --help");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            int lineCount = 0;
            final int MAX_LINES = 20;
            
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
            System.out.println("  Error getting jdeps help: " + e.getMessage());
        }
    }
    
    private static void demonstrateJdepsEvolution() {
        System.out.println("\n=== jdeps Evolution Demonstration ===");
        
        System.out.println("Key improvements in jdeps from Java 8 to JDK 11+:");
        
        System.out.println("\n1. Enhanced Analysis Options:");
        System.out.println("  • Module dependency analysis");
        System.out.println("  • JDK internal API detection with suggestions");
        System.out.println("  • Automatic module-info.java generation");
        System.out.println("  • Multi-release JAR support");
        
        System.out.println("\n2. Improved Output Formats:");
        System.out.println("  • Better structured dependency reports");
        System.out.println("  • GraphViz DOT output for visualization");
        System.out.println("  • Module-specific filtering");
        System.out.println("  • Enhanced error reporting");
        
        System.out.println("\n3. Migration Support:");
        System.out.println("  • Internal API replacement suggestions");
        System.out.println("  • Module migration planning");
        System.out.println("  • Dependency validation");
        System.out.println("  • Platform module usage analysis");
        
        // Demonstrate with system classes
        demonstrateSystemClassAnalysis();
        
        // Show different output formats
        showOutputFormats();
    }
    
    private static void demonstrateSystemClassAnalysis() {
        System.out.println("\n=== System Class Analysis Examples ===");
        
        System.out.println("\nAnalyzing system classes (examples):");
        
        // Find a system jar to analyze
        String javaHome = System.getProperty("java.home");
        
        System.out.println("\n1. Summary Analysis:");
        System.out.println("  Command: jdeps -s rt.jar");
        System.out.println("  Purpose: Show high-level module dependencies");
        
        System.out.println("\n2. Package Analysis:");
        System.out.println("  Command: jdeps -p java.util.ArrayList");
        System.out.println("  Purpose: Show package-level dependencies");
        
        System.out.println("\n3. JDK Internal API Detection:");
        System.out.println("  Command: jdeps -jdkinternals myapp.jar");
        System.out.println("  Purpose: Find usage of internal JDK APIs");
        
        System.out.println("\n4. Module Analysis:");
        System.out.println("  Command: jdeps --module-path . --analyze-modules myapp.jar");
        System.out.println("  Purpose: Analyze module dependencies");
        
        // Try to run actual jdeps on a built-in class if possible
        trySystemClassAnalysis();
    }
    
    private static void trySystemClassAnalysis() {
        System.out.println("\nAttempting real jdeps analysis:");
        
        try {
            // Try to analyze a built-in module or jar
            String[] testCommands = {
                "jdeps -summary java.base",
                "jdeps --list-deps java.logging"
            };
            
            for (String command : testCommands) {
                System.out.println("\n  Trying: " + command);
                
                try {
                    Process process = Runtime.getRuntime().exec(command);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                    BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                    
                    String line;
                    boolean hasOutput = false;
                    int lineCount = 0;
                    final int MAX_OUTPUT = 10;
                    
                    while ((line = reader.readLine()) != null && lineCount < MAX_OUTPUT) {
                        System.out.println("    " + line);
                        hasOutput = true;
                        lineCount++;
                    }
                    
                    if (lineCount >= MAX_OUTPUT) {
                        System.out.println("    ... (output truncated)");
                    }
                    
                    // Check for errors
                    while ((line = errorReader.readLine()) != null && lineCount < MAX_OUTPUT) {
                        System.out.println("    Error: " + line);
                        lineCount++;
                    }
                    
                    boolean completed = process.waitFor(5, TimeUnit.SECONDS);
                    if (completed && hasOutput) {
                        System.out.println("    ✓ Command executed successfully");
                        break; // Stop after first successful command
                    }
                    
                } catch (Exception e) {
                    System.out.println("    Failed: " + e.getMessage());
                }
            }
            
        } catch (Exception e) {
            System.out.println("  Error in system class analysis: " + e.getMessage());
        }
    }
    
    private static void showOutputFormats() {
        System.out.println("\n=== jdeps Output Formats ===");
        
        System.out.println("Different output formats and their use cases:");
        
        System.out.println("\n1. Summary Format (-s):");
        System.out.println("  Example output:");
        System.out.println("    myapp.jar -> java.base");
        System.out.println("    myapp.jar -> java.logging");
        System.out.println("    myapp.jar -> java.net.http");
        System.out.println("  Use case: High-level module planning");
        
        System.out.println("\n2. Package Format (-p):");
        System.out.println("  Example output:");
        System.out.println("    com.example.myapp -> java.lang (java.base)");
        System.out.println("    com.example.myapp -> java.util (java.base)");
        System.out.println("    com.example.myapp -> java.net.http (java.net.http)");
        System.out.println("  Use case: Package dependency mapping");
        
        System.out.println("\n3. Verbose Format (-v):");
        System.out.println("  Example output:");
        System.out.println("    com.example.MyClass -> java.lang.String (java.base)");
        System.out.println("    com.example.MyClass -> java.util.List (java.base)");
        System.out.println("    com.example.MyClass -> java.net.http.HttpClient (java.net.http)");
        System.out.println("  Use case: Detailed class-level analysis");
        
        System.out.println("\n4. JDK Internals Format (-jdkinternals):");
        System.out.println("  Example output:");
        System.out.println("    com.example.MyClass -> sun.misc.Unsafe (JDK internal API)");
        System.out.println("    Suggested replacement: Use VarHandle (java.lang.invoke)");
        System.out.println("  Use case: Migration planning");
        
        System.out.println("\n5. DOT Format (--dot-output):");
        System.out.println("  Generates GraphViz DOT files for visualization");
        System.out.println("  Use case: Dependency graphs and documentation");
    }
    
    private static void showModuleAnalysisFeatures() {
        System.out.println("\n=== Module Analysis Features (JDK 9+) ===");
        
        System.out.println("Enhanced module analysis capabilities:");
        
        System.out.println("\n1. Module Dependency Analysis:");
        System.out.println("  --analyze-modules <path>      Analyze module dependencies");
        System.out.println("  --generate-module-info <dir>  Generate module-info.java");
        System.out.println("  --list-deps                   List module dependencies");
        
        System.out.println("\n2. Migration Support:");
        System.out.println("  --jdk-internals               Find JDK internal API usage");
        System.out.println("  --check <module-name>         Check module dependencies");
        System.out.println("  --ignore-missing-deps         Ignore missing dependencies");
        
        System.out.println("\n3. Module Path Options:");
        System.out.println("  --module-path <path>          Module path for analysis");
        System.out.println("  --add-modules <modules>       Additional modules to analyze");
        System.out.println("  --multi-release <version>     Multi-release JAR analysis");
        
        demonstrateModuleAnalysis();
        showModuleInfoGeneration();
    }
    
    private static void demonstrateModuleAnalysis() {
        System.out.println("\n=== Module Analysis Examples ===");
        
        System.out.println("Practical module analysis scenarios:");
        
        System.out.println("\n1. Analyze Existing JAR for Module Migration:");
        System.out.println("  jdeps --generate-module-info . myapp.jar");
        System.out.println("  # Creates module-info.java based on dependencies");
        
        System.out.println("\n2. Check Module Dependencies:");
        System.out.println("  jdeps --check com.example.mymodule --module-path libs");
        System.out.println("  # Verifies all dependencies are satisfied");
        
        System.out.println("\n3. Find JDK Internal API Usage:");
        System.out.println("  jdeps --jdk-internals --class-path libs/*.jar myapp.jar");
        System.out.println("  # Lists internal APIs and suggests replacements");
        
        System.out.println("\n4. Multi-Release JAR Analysis:");
        System.out.println("  jdeps --multi-release 11 myapp.jar");
        System.out.println("  # Analyzes version-specific code");
        
        System.out.println("\n5. Transitive Dependency Analysis:");
        System.out.println("  jdeps -R --class-path libs/*.jar myapp.jar");
        System.out.println("  # Includes transitive dependencies");
        
        // Try to demonstrate actual module analysis
        tryModuleAnalysis();
    }
    
    private static void tryModuleAnalysis() {
        System.out.println("\nTrying module analysis commands:");
        
        String[] moduleCommands = {
            "jdeps --list-deps java.base",
            "jdeps --list-deps java.logging"
        };
        
        for (String command : moduleCommands) {
            System.out.println("\n  Testing: " + command);
            
            try {
                Process process = Runtime.getRuntime().exec(command);
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                
                String line;
                int lineCount = 0;
                final int MAX_LINES = 8;
                
                while ((line = reader.readLine()) != null && lineCount < MAX_LINES) {
                    System.out.println("    " + line);
                    lineCount++;
                }
                
                if (lineCount >= MAX_LINES) {
                    System.out.println("    ... (output truncated)");
                }
                
                // Check for errors
                while ((line = errorReader.readLine()) != null && lineCount < MAX_LINES) {
                    System.out.println("    Error: " + line);
                    lineCount++;
                }
                
                boolean completed = process.waitFor(5, TimeUnit.SECONDS);
                if (completed) {
                    System.out.println("    ✓ Command completed");
                    break; // Stop after first successful command
                }
                
            } catch (Exception e) {
                System.out.println("    Failed: " + e.getMessage());
            }
        }
    }
    
    private static void showModuleInfoGeneration() {
        System.out.println("\n=== Module-Info Generation ===");
        
        System.out.println("Automatic module-info.java generation:");
        
        try {
            createSampleForModuleInfo();
        } catch (Exception e) {
            System.out.println("Error in module-info demonstration: " + e.getMessage());
        }
    }
    
    private static void createSampleForModuleInfo() throws IOException {
        System.out.println("\nCreating sample JAR for module-info generation:");
        
        Path tempDir = Files.createTempDirectory("jdeps-module-demo");
        
        // Create sample Java class that uses various JDK APIs
        String sampleClass = "package com.example.sample;\n" +
            "\n" +
            "import java.util.List;\n" +
            "import java.util.concurrent.CompletableFuture;\n" +
            "import java.net.http.HttpClient;\n" +
            "import java.nio.file.Files;\n" +
            "import java.time.LocalDateTime;\n" +
            "import java.util.logging.Logger;\n" +
            "\n" +
            "/**\n" +
            " * Sample class demonstrating various JDK API usage\n" +
            " * for jdeps analysis and module-info generation.\n" +
            " */\n" +
            "public class SampleApplication {\n" +
            "    \n" +
            "    private static final Logger logger = Logger.getLogger(SampleApplication.class.getName());\n" +
            "    \n" +
            "    public void demonstrateAPIs() {\n" +
            "        // java.base APIs\n" +
            "        List<String> items = List.of(\"item1\", \"item2\", \"item3\");\n" +
            "        LocalDateTime now = LocalDateTime.now();\n" +
            "        \n" +
            "        // java.net.http APIs\n" +
            "        HttpClient client = HttpClient.newHttpClient();\n" +
            "        \n" +
            "        // java.logging APIs\n" +
            "        logger.info(\"Sample application running at: \" + now);\n" +
            "        \n" +
            "        // Concurrent APIs\n" +
            "        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> \"async result\");\n" +
            "    }\n" +
            "    \n" +
            "    public static void main(String[] args) {\n" +
            "        new SampleApplication().demonstrateAPIs();\n" +
            "        System.out.println(\"Sample application completed\");\n" +
            "    }\n" +
            "}\n";
        
        // Create package directory
        Path packageDir = tempDir.resolve("com").resolve("example").resolve("sample");
        Files.createDirectories(packageDir);
        
        Path javaFile = packageDir.resolve("SampleApplication.java");
        Files.write(javaFile, sampleClass.getBytes());
        
        System.out.println("  ✓ Sample class created for analysis");
        
        // Show the jdeps commands that would be used
        showModuleInfoCommands(tempDir);
        
        // Show expected module-info.java content
        showExpectedModuleInfo();
        
        // Clean up
        cleanupDirectory(tempDir);
    }
    
    private static void showModuleInfoCommands(Path projectDir) {
        System.out.println("\n  Commands for module-info generation:");
        
        System.out.println("\n  1. Compile the source:");
        System.out.println("    javac -d classes com/example/sample/*.java");
        
        System.out.println("\n  2. Create JAR:");
        System.out.println("    jar cf sample-app.jar -C classes .");
        
        System.out.println("\n  3. Analyze dependencies:");
        System.out.println("    jdeps --generate-module-info . sample-app.jar");
        
        System.out.println("\n  4. Check generated module-info:");
        System.out.println("    cat sample.app/module-info.java");
        
        System.out.println("\n  5. Verify module structure:");
        System.out.println("    jdeps --check sample.app --module-path .");
    }
    
    private static void showExpectedModuleInfo() {
        System.out.println("\n  Expected generated module-info.java:");
        
        String expectedModuleInfo = "\n" +
            "module sample.app {\n" +
            "    requires java.base;          // For List, LocalDateTime, etc.\n" +
            "    requires java.net.http;      // For HttpClient\n" +
            "    requires java.logging;       // For Logger\n" +
            "    \n" +
            "    exports com.example.sample;  // Export main package\n" +
            "}\n";
        
        System.out.println(expectedModuleInfo);
        
        System.out.println("\n  Analysis would show:");
        System.out.println("    • Required platform modules");
        System.out.println("    • Exported packages");
        System.out.println("    • Potential JDK internal API usage");
        System.out.println("    • Suggested module structure");
    }
    
    private static void provideMigrationAnalysis() {
        System.out.println("\n=== Migration Analysis with jdeps ===");
        
        System.out.println("Using jdeps for Java 8 to JDK 11+ migration:");
        
        System.out.println("\n1. Pre-Migration Analysis:");
        System.out.println("  Goal: Identify potential issues before migration");
        System.out.println("  Commands:");
        System.out.println("    jdeps --jdk-internals myapp.jar                    # Find internal API usage");
        System.out.println("    jdeps -s myapp.jar                                # Summary dependencies");
        System.out.println("    jdeps --multi-release 8 myapp.jar                 # Analyze Java 8 code");
        
        System.out.println("\n2. Module Migration Planning:");
        System.out.println("  Goal: Plan transition to module system");
        System.out.println("  Commands:");
        System.out.println("    jdeps --generate-module-info . myapp.jar          # Generate module descriptor");
        System.out.println("    jdeps --list-deps myapp.jar                       # List required modules");
        System.out.println("    jdeps -R myapp.jar                                # Recursive analysis");
        
        System.out.println("\n3. Post-Migration Validation:");
        System.out.println("  Goal: Verify migration success");
        System.out.println("  Commands:");
        System.out.println("    jdeps --check mymodule --module-path libs         # Verify module deps");
        System.out.println("    jdeps --analyze-modules mymodule.jar              # Analyze structure");
        System.out.println("    jdeps --multi-release 11 myapp.jar                # Check JDK 11 code");
        
        showCommonMigrationIssues();
        provideMigrationWorkflow();
    }
    
    private static void showCommonMigrationIssues() {
        System.out.println("\n=== Common Migration Issues Detected by jdeps ===");
        
        System.out.println("\n1. JDK Internal API Usage:");
        System.out.println("  Issue: sun.misc.Unsafe usage");
        System.out.println("  jdeps output: 'Use VarHandle (java.lang.invoke)'");
        System.out.println("  Action: Replace with VarHandle or MethodHandle");
        
        System.out.println("\n2. Removed Modules:");
        System.out.println("  Issue: java.xml.ws module removed");
        System.out.println("  jdeps output: 'module not found'");
        System.out.println("  Action: Add external JAX-WS dependency");
        
        System.out.println("\n3. Split Packages:");
        System.out.println("  Issue: Same package in multiple modules");
        System.out.println("  jdeps output: 'package exists in multiple modules'");
        System.out.println("  Action: Reorganize packages or use patches");
        
        System.out.println("\n4. Circular Dependencies:");
        System.out.println("  Issue: Module dependency cycles");
        System.out.println("  jdeps output: 'circular dependency detected'");
        System.out.println("  Action: Refactor module structure");
        
        System.out.println("\n5. Missing Dependencies:");
        System.out.println("  Issue: Runtime dependencies not declared");
        System.out.println("  jdeps output: 'module not found in module path'");
        System.out.println("  Action: Add missing modules or JARs");
    }
    
    private static void provideMigrationWorkflow() {
        System.out.println("\n=== jdeps Migration Workflow ===");
        
        System.out.println("Step-by-step migration process:");
        
        System.out.println("\n1. Initial Assessment:");
        System.out.println("  a) Run: jdeps --jdk-internals --class-path libs/*.jar myapp.jar");
        System.out.println("     → Identify internal API usage");
        System.out.println("  b) Run: jdeps -s myapp.jar");
        System.out.println("     → Understand high-level dependencies");
        System.out.println("  c) Document findings and create remediation plan");
        
        System.out.println("\n2. Dependency Analysis:");
        System.out.println("  a) Run: jdeps -R --class-path libs/*.jar myapp.jar");
        System.out.println("     → Analyze transitive dependencies");
        System.out.println("  b) Run: jdeps --list-deps myapp.jar");
        System.out.println("     → List all required modules");
        System.out.println("  c) Identify third-party library compatibility");
        
        System.out.println("\n3. Module Planning:");
        System.out.println("  a) Run: jdeps --generate-module-info . myapp.jar");
        System.out.println("     → Generate initial module descriptor");
        System.out.println("  b) Review and customize module-info.java");
        System.out.println("  c) Plan package structure and exports");
        
        System.out.println("\n4. Implementation:");
        System.out.println("  a) Fix internal API usage (guided by jdeps suggestions)");
        System.out.println("  b) Add module-info.java to source");
        System.out.println("  c) Update build scripts for module compilation");
        
        System.out.println("\n5. Validation:");
        System.out.println("  a) Run: jdeps --check mymodule --module-path libs");
        System.out.println("     → Verify module dependencies");
        System.out.println("  b) Run: jdeps --analyze-modules mymodule.jar");
        System.out.println("     → Analyze final module structure");
        System.out.println("  c) Test application functionality");
        
        showBestPractices();
    }
    
    private static void showBestPractices() {
        System.out.println("\n=== jdeps Best Practices ===");
        
        System.out.println("Effective jdeps usage strategies:");
        
        System.out.println("\n1. Regular Analysis:");
        System.out.println("  • Run jdeps on every major dependency update");
        System.out.println("  • Include in CI/CD pipeline for early detection");
        System.out.println("  • Monitor for new JDK internal API usage");
        
        System.out.println("\n2. Comprehensive Scanning:");
        System.out.println("  • Analyze all JARs including dependencies");
        System.out.println("  • Use -R for transitive dependency analysis");
        System.out.println("  • Check multi-release JARs with --multi-release");
        
        System.out.println("\n3. Output Management:");
        System.out.println("  • Use --dot-output for dependency visualization");
        System.out.println("  • Save analysis results for comparison");
        System.out.println("  • Generate reports for stakeholders");
        
        System.out.println("\n4. Integration Examples:");
        System.out.println("  Maven:");
        System.out.println("    <plugin>");
        System.out.println("      <groupId>org.apache.maven.plugins</groupId>");
        System.out.println("      <artifactId>maven-jdeps-plugin</artifactId>");
        System.out.println("    </plugin>");
        
        System.out.println("\n  Gradle:");
        System.out.println("    task analyzeDependencies(type: Exec) {");
        System.out.println("      commandLine 'jdeps', '--jdk-internals', 'build/libs/myapp.jar'");
        System.out.println("    }");
        
        System.out.println("\nMigration Benefits:");
        System.out.println("  ✓ Enhanced jdeps in JDK 9+ provides better module support");
        System.out.println("  ✓ Automated module-info.java generation");
        System.out.println("  ✓ Better internal API detection and suggestions");
        System.out.println("  ✓ Improved analysis for large applications");
        System.out.println("  ✓ Essential tool for module system migration");
        System.out.println("  ✓ Helps create maintainable modular applications");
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