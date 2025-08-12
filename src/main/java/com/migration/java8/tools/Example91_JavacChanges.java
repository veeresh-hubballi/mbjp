package com.migration.java8.tools;

import javax.tools.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

/**
 * BREAKING CHANGE TYPE: Tool/Compiler
 * 
 * JAVA 8 BEHAVIOR: javac with different default settings and warnings
 * JDK 11 BEHAVIOR: Enhanced javac with stricter compilation, new warnings, updated options
 * 
 * ERROR TYPE: CompilationException, IllegalArgumentException
 * ERROR MESSAGE: Compiler option changes, new warnings, deprecated flags
 * 
 * MIGRATION FIX: Update build scripts, review compiler flags, handle new warnings
 * EFFORT LEVEL: Moderate
 */
public class Example91_JavacChanges {
    
    public static void main(String[] args) {
        testCompilerAvailability();
        demonstrateCompilerOptions();
        showWarningChanges();
        testModuleCompilation();
    }
    
    private static void testCompilerAvailability() {
        System.out.println("=== Java Compiler Availability Test ===");
        
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler != null) {
            System.out.println("✓ Java compiler available: " + compiler.getClass().getName());
            
            // Test compiler version information
            testCompilerVersion();
            
            // Test basic compilation
            testBasicCompilation(compiler);
            
        } else {
            System.out.println("✗ Java compiler not available");
            System.out.println("  This might happen in JRE-only environments");
            System.out.println("  Ensure you're running with a full JDK");
        }
    }
    
    private static void testCompilerVersion() {
        System.out.println("\nCompiler version information:");
        
        try {
            String javaVersion = System.getProperty("java.version");
            String javaVendor = System.getProperty("java.vendor");
            String javaVmVersion = System.getProperty("java.vm.version");
            
            System.out.println("  Java version: " + javaVersion);
            System.out.println("  Java vendor: " + javaVendor);
            System.out.println("  VM version: " + javaVmVersion);
            
            // Check if we're running on JDK 11+
            String[] versionParts = javaVersion.split("\\.");
            int majorVersion = Integer.parseInt(versionParts[0]);
            
            if (majorVersion >= 11) {
                System.out.println("  ✓ Running on JDK 11+ with updated javac");
            } else {
                System.out.println("  ⚠ Running on older JDK version");
            }
            
        } catch (Exception e) {
            System.out.println("  Error getting version info: " + e.getMessage());
        }
    }
    
    private static void testBasicCompilation(JavaCompiler compiler) {
        System.out.println("\nBasic compilation test:");
        
        // Create a simple Java source code
        String sourceCode = "public class TestClass {\n" +
            "public static void main(String[] args) {\n" +
            "System.out.println(\"Hello from compiled class!\");\n" +
            "}\n" +
            "}";
        
        try {
            // Create temporary directory
            Path tempDir = Files.createTempDirectory("javac-test");
            Path sourceFile = tempDir.resolve("TestClass.java");
            
            // Write source code to file
            Files.write(sourceFile, sourceCode.getBytes());
            
            // Compile the source file
            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjects(sourceFile.toFile());
            
            JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, null, null, null, compilationUnits);
            
            boolean success = task.call();
            
            if (success) {
                System.out.println("  ✓ Compilation successful");
                
                // Check if class file exists
                Path classFile = tempDir.resolve("TestClass.class");
                if (Files.exists(classFile)) {
                    System.out.println("  ✓ Class file generated: " + classFile.getFileName());
                }
            } else {
                System.out.println("  ✗ Compilation failed");
            }
            
            fileManager.close();
            
            // Clean up
            Files.deleteIfExists(tempDir.resolve("TestClass.class"));
            Files.deleteIfExists(sourceFile);
            Files.deleteIfExists(tempDir);
            
        } catch (IOException e) {
            System.out.println("  Error during compilation test: " + e.getMessage());
        }
    }
    
    private static void demonstrateCompilerOptions() {
        System.out.println("\n=== Compiler Options Demonstration ===");
        
        System.out.println("Key javac changes in JDK 11+:");
        
        System.out.println("\n1. New Compiler Options:");
        System.out.println("  --enable-preview         Enable preview language features");
        System.out.println("  --release <release>      Compile for specific Java release");
        System.out.println("  -J<flag>                 Pass <flag> directly to JVM");
        
        System.out.println("\n2. Updated Module Options:");
        System.out.println("  --module-path <path>     Specify where to find application modules");
        System.out.println("  --add-modules <module>   Root modules to resolve");
        System.out.println("  --add-exports <module/package>=<target-module>");
        System.out.println("  --add-opens <module/package>=<target-module>");
        System.out.println("  --add-reads <module>=<target-module>");
        
        System.out.println("\n3. Deprecated/Removed Options:");
        testDeprecatedOptions();
        
        System.out.println("\n4. Enhanced Warning Options:");
        testWarningOptions();
    }
    
    private static void testDeprecatedOptions() {
        System.out.println("\nDeprecated/Removed compiler options:");
        
        System.out.println("  Removed in JDK 11+:");
        System.out.println("    -Xbootclasspath/p:<path>  (use --patch-module instead)");
        System.out.println("    -Xbootclasspath/a:<path>  (use --patch-module instead)");
        System.out.println("    -Xbootclasspath:<path>    (use --patch-module instead)");
        
        System.out.println("  Deprecated warnings:");
        System.out.println("    -endorseddirs            (use --patch-module)");
        System.out.println("    -extdirs                 (use --patch-module)");
        
        // Test compilation with deprecated options
        testCompilationWithOptions();
    }
    
    private static void testCompilationWithOptions() {
        System.out.println("\nTesting compilation with various options:");
        
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.out.println("  Compiler not available for options testing");
            return;
        }
        
        String sourceCode = "public class OptionsTest {\n" +
            "@Deprecated\n" +
            "public void deprecatedMethod() {\n" +
            "System.out.println(\"Deprecated method\");\n" +
            "}\n" +
            "\n" +
            "public static void main(String[] args) {\n" +
            "new OptionsTest().deprecatedMethod();\n" +
            "}\n" +
            "}";
        
        try {
            Path tempDir = Files.createTempDirectory("options-test");
            Path sourceFile = tempDir.resolve("OptionsTest.java");
            Files.write(sourceFile, sourceCode.getBytes());
            
            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjects(sourceFile.toFile());
            
            // Test with deprecation warnings
            List<String> options = Arrays.asList("-Xlint:deprecation", "-Xlint:unchecked");
            
            System.out.println("  Compiling with options: " + options);
            
            CompilationDiagnosticCollector diagnosticCollector = new CompilationDiagnosticCollector();
            
            JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, diagnosticCollector, options, null, compilationUnits);
            
            boolean success = task.call();
            
            System.out.println("  Compilation result: " + (success ? "SUCCESS" : "FAILED"));
            
            // Show diagnostics
            diagnosticCollector.showDiagnostics();
            
            fileManager.close();
            
            // Clean up
            Files.deleteIfExists(tempDir.resolve("OptionsTest.class"));
            Files.deleteIfExists(sourceFile);
            Files.deleteIfExists(tempDir);
            
        } catch (Exception e) {
            System.out.println("  Error testing compilation options: " + e.getMessage());
        }
    }
    
    private static class CompilationDiagnosticCollector implements DiagnosticListener<JavaFileObject> {
        private int warningCount = 0;
        private int errorCount = 0;
        
        @Override
        public void report(Diagnostic<? extends JavaFileObject> diagnostic) {
            switch (diagnostic.getKind()) {
                case ERROR:
                    errorCount++;
                    System.out.println("    ERROR: " + diagnostic.getMessage(null));
                    break;
                case WARNING:
                case MANDATORY_WARNING:
                    warningCount++;
                    System.out.println("    WARNING: " + diagnostic.getMessage(null));
                    break;
                case NOTE:
                    System.out.println("    NOTE: " + diagnostic.getMessage(null));
                    break;
            }
        }
        
        public void showDiagnostics() {
            System.out.println("  Compilation diagnostics:");
            System.out.println("    Errors: " + errorCount);
            System.out.println("    Warnings: " + warningCount);
        }
    }
    
    private static void testWarningOptions() {
        System.out.println("\nEnhanced warning options in JDK 11+:");
        
        String[] lintOptions = {
            "all",           // Enable all warnings",
            "deprecation",   // Warn about deprecated API usage",
            "unchecked",     // Warn about unchecked operations",
            "rawtypes",      // Warn about raw type usage",
            "cast",          // Warn about unnecessary casts",
            "serial",        // Warn about serialization issues",
            "fallthrough",   // Warn about switch fallthrough",
            "finally",       // Warn about finally block issues",
            "overrides",     // Warn about method override issues",
            "varargs",       // Warn about varargs usage",
            "try",           // Warn about try-with-resources issues",
            "processing",    // Warn about annotation processing issues"
        };
        
        System.out.println("  Available -Xlint options:");
        for (String option : lintOptions) {
            System.out.println("    -Xlint:" + option);
        }
        
        System.out.println("\n  New in JDK 11+:");
        System.out.println("    Enhanced deprecation warnings with forRemoval info");
        System.out.println("    Better unchecked operation reporting");
        System.out.println("    Improved module-related warnings");
    }
    
    private static void showWarningChanges() {
        System.out.println("\n=== Warning Changes in JDK 11+ ===");
        
        System.out.println("Key warning behavior changes:");
        
        System.out.println("\n1. Enhanced Deprecation Warnings:");
        System.out.println("  • @Deprecated(forRemoval=true) generates stronger warnings");
        System.out.println("  • More detailed deprecation messages");
        System.out.println("  • Version information in deprecation warnings");
        
        System.out.println("\n2. Module System Warnings:");
        System.out.println("  • Illegal access warnings for internal API usage");
        System.out.println("  • Module path vs classpath conflicts");
        System.out.println("  • Missing module dependencies");
        
        System.out.println("\n3. API Evolution Warnings:");
        System.out.println("  • Preview feature usage warnings");
        System.out.println("  • Incubator module warnings");
        System.out.println("  • Experimental API usage");
        
        testSpecificWarnings();
    }
    
    private static void testSpecificWarnings() {
        System.out.println("\nTesting specific warning scenarios:");
        
        // Test deprecation warnings
        testDeprecationWarnings();
        
        // Test unchecked warnings
        testUncheckedWarnings();
        
        // Test module warnings
        testModuleWarnings();
    }
    
    private static void testDeprecationWarnings() {
        System.out.println("\nDeprecation warning test:");
        
        String deprecationCode = "import java.util.Date;\n" +
            "\n" +
            "public class DeprecationTest {\n" +
            "public void testDeprecated() {\n" +
            "// This uses deprecated constructor\n" +
            "Date date = new Date(2023, 11, 25);\n" +
            "System.out.println(date);\n" +
            "}\n" +
            "}";
        
        compileAndCheckWarnings("DeprecationTest", deprecationCode, Arrays.asList("-Xlint:deprecation"));
    }
    
    private static void testUncheckedWarnings() {
        System.out.println("\nUnchecked operation warning test:");
        
        String uncheckedCode = "import java.util.ArrayList;\n" +
            "import java.util.List;\n" +
            "\n" +
            "public class UncheckedTest {\n" +
            "public void testUnchecked() {\n" +
            "// Raw type usage\n" +
            "List rawList = new ArrayList();\n" +
            "rawList.add(\"string\");\n" +
            "\n" +
            "// Unchecked cast\n" +
            "List<String> stringList = (List<String>) rawList;\n" +
            "System.out.println(stringList.get(0));\n" +
            "}\n" +
            "}";
        
        compileAndCheckWarnings("UncheckedTest", uncheckedCode, Arrays.asList("-Xlint:unchecked"));
    }
    
    private static void testModuleWarnings() {
        System.out.println("\nModule system warning test:");
        
        String moduleCode = "// This would generate warnings if accessing internal APIs\n" +
            "public class ModuleTest {\n" +
            "public void testInternalAPI() {\n" +
            "try {\n" +
            "// Accessing internal API (example)\n" +
            "sun.misc.BASE64Encoder encoder = new sun.misc.BASE64Encoder();\n" +
            "String encoded = encoder.encode(\"test\".getBytes());\n" +
            "System.out.println(encoded);\n" +
            "} catch (Exception e) {\n" +
            "System.out.println(\"Internal API access failed: \" + e.getMessage());\n" +
            "}\n" +
            "}\n" +
            "}";
        
        compileAndCheckWarnings("ModuleTest", moduleCode, Arrays.asList("-Xlint:all"));
    }
    
    private static void compileAndCheckWarnings(String className, String sourceCode, List<String> options) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.out.println("  Compiler not available for warning test");
            return;
        }
        
        try {
            Path tempDir = Files.createTempDirectory("warning-test");
            Path sourceFile = tempDir.resolve(className + ".java");
            Files.write(sourceFile, sourceCode.getBytes());
            
            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjects(sourceFile.toFile());
            
            CompilationDiagnosticCollector diagnosticCollector = new CompilationDiagnosticCollector();
            
            JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, diagnosticCollector, options, null, compilationUnits);
            
            boolean success = task.call();
            
            System.out.println("  Compilation: " + (success ? "SUCCESS" : "FAILED"));
            diagnosticCollector.showDiagnostics();
            
            fileManager.close();
            
            // Clean up
            Files.deleteIfExists(tempDir.resolve(className + ".class"));
            Files.deleteIfExists(sourceFile);
            Files.deleteIfExists(tempDir);
            
        } catch (Exception e) {
            System.out.println("  Error in warning test: " + e.getMessage());
        }
    }
    
    private static void testModuleCompilation() {
        System.out.println("\n=== Module Compilation Test ===");
        
        System.out.println("Testing module system compilation features:");
        
        System.out.println("\n1. Module Path Compilation:");
        System.out.println("  javac --module-path <path> --add-modules <modules> <sources>");
        
        System.out.println("\n2. Module Source Path:");
        System.out.println("  javac --module-source-path <path> <module>/<source>");
        
        System.out.println("\n3. Patch Module:");
        System.out.println("  javac --patch-module <module>=<path> <sources>");
        
        // Test simple module compilation
        testSimpleModuleCompilation();
        
        System.out.println("\nMigration recommendations:");
        System.out.println("  • Update build scripts for new compiler options");
        System.out.println("  • Review and fix deprecation warnings");
        System.out.println("  • Test compilation with -Xlint:all");
        System.out.println("  • Update IDE compiler settings");
        System.out.println("  • Use --release flag for cross-compilation");
        System.out.println("  • Handle module system warnings appropriately");
        System.out.println("  • Test with both module path and classpath scenarios");
        System.out.println("  • Update CI/CD pipeline compiler configurations");
    }
    
    private static void testSimpleModuleCompilation() {
        System.out.println("\nSimple module compilation test:");
        
        String moduleInfo = "module test.module {\n" +
            "exports test.api;\n" +
            "}";
        
        String apiClass = "package test.api;\n" +
            "\n" +
            "public class TestAPI {\n" +
            "public static void hello() {\n" +
            "System.out.println(\"Hello from module!\");\n" +
            "}\n" +
            "}";
        
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.out.println("  Compiler not available for module test");
            return;
        }
        
        try {
            Path tempDir = Files.createTempDirectory("module-test");
            Path moduleDir = tempDir.resolve("test.module");
            Path apiDir = moduleDir.resolve("test").resolve("api");
            Files.createDirectories(apiDir);
            
            // Create module-info.java
            Path moduleInfoFile = moduleDir.resolve("module-info.java");
            Files.write(moduleInfoFile, moduleInfo.getBytes());
            
            // Create API class
            Path apiFile = apiDir.resolve("TestAPI.java");
            Files.write(apiFile, apiClass.getBytes());
            
            // Compile module
            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjects(
                moduleInfoFile.toFile(), apiFile.toFile());
            
            List<String> options = Arrays.asList(
                "-d", tempDir.toString(),
                "--module-source-path", tempDir.toString()
            );
            
            JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, null, options, null, compilationUnits);
            
            boolean success = task.call();
            
            if (success) {
                System.out.println("  ✓ Module compilation successful");
                
                // Check if module class files exist
                Path moduleInfoClass = tempDir.resolve("test.module").resolve("module-info.class");
                Path apiClass = tempDir.resolve("test.module").resolve("test").resolve("api").resolve("TestAPI.class");
                
                if (Files.exists(moduleInfoClass) && Files.exists(apiClass)) {
                    System.out.println("  ✓ Module class files generated");
                }
            } else {
                System.out.println("  ✗ Module compilation failed");
            }
            
            fileManager.close();
            
            // Clean up (recursive directory deletion)
            Files.walk(tempDir)
                .sorted((a, b) -> b.compareTo(a)) // reverse order for proper deletion
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        // Ignore cleanup errors
                    }
                });
            
        } catch (Exception e) {
            System.out.println("  Error in module compilation test: " + e.getMessage());
        }
    }
}