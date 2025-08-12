package com.migration.java8.tools;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * BREAKING CHANGE TYPE: Tool
 * 
 * JAVA 8 BEHAVIOR: javap with different output format and options
 * JDK 11 BEHAVIOR: Enhanced javap with module support, improved output, new options
 * 
 * ERROR TYPE: IllegalArgumentException, ClassNotFoundException
 * ERROR MESSAGE: javap option changes, module-related output differences
 * 
 * MIGRATION FIX: Update javap usage, review output parsing, handle module information
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example92_JavapChanges {
    
    public static void main(String[] args) {
        testJavapAvailability();
        demonstrateBasicDisassembly();
        showNewModuleFeatures();
        testOutputFormatChanges();
    }
    
    private static void testJavapAvailability() {
        System.out.println("=== javap Tool Availability Test ===");
        
        // Test if javap is available in the system
        try {
            Process process = Runtime.getRuntime().exec("javap -version");
            
            // Read the output
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            System.out.println("javap version output:");
            while ((line = reader.readLine()) != null) {
                System.out.println("  " + line);
            }
            
            // Check for errors
            while ((line = errorReader.readLine()) != null) {
                System.out.println("  Error: " + line);
            }
            
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("✓ javap tool is available");
            } else {
                System.out.println("✗ javap tool returned exit code: " + exitCode);
            }
            
        } catch (Exception e) {
            System.out.println("✗ javap tool not available or error occurred: " + e.getMessage());
            System.out.println("  This might happen in JRE-only environments");
        }
    }
    
    private static void demonstrateBasicDisassembly() {
        System.out.println("\n=== Basic Disassembly Demonstration ===");
        
        // Use a built-in class for demonstration
        String[] testClasses = {
            "java.lang.String",
            "java.util.ArrayList",
            "java.lang.Object"
        };
        
        for (String className : testClasses) {
            System.out.println("\nDisassembling: " + className);
            runJavapCommand(className, "-p"); // Show all members including private
        }
        
        // Test with different verbosity levels
        testVerbosityLevels();
    }
    
    private static void testVerbosityLevels() {
        System.out.println("\n=== javap Verbosity Levels Test ===");
        
        String testClass = "java.lang.StringBuilder";
        
        System.out.println("\n1. Basic output (no flags):");
        runJavapCommand(testClass);
        
        System.out.println("\n2. Verbose output (-v):");
        runJavapCommand(testClass, "-v");
        
        System.out.println("\n3. Line numbers (-l):");
        runJavapCommand(testClass, "-l");
        
        System.out.println("\n4. Local variables (-l -v):");
        runJavapCommand(testClass, "-l", "-v");
        
        System.out.println("\n5. Constants (-c):");
        runJavapCommand(testClass, "-c");
    }
    
    private static void runJavapCommand(String className, String... options) {
        try {
            // Build command
            StringBuilder commandBuilder = new StringBuilder("javap");
            for (String option : options) {
                commandBuilder.append(" ").append(option);
            }
            commandBuilder.append(" ").append(className);
            
            String command = commandBuilder.toString();
            System.out.println("Running: " + command);
            
            Process process = Runtime.getRuntime().exec(command);
            
            // Capture output with limited lines to avoid flooding
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            int lineCount = 0;
            final int MAX_LINES = 20; // Limit output for readability
            
            while ((line = reader.readLine()) != null && lineCount < MAX_LINES) {
                System.out.println("  " + line);
                lineCount++;
            }
            
            if (lineCount >= MAX_LINES) {
                System.out.println("  ... (output truncated after " + MAX_LINES + " lines)");
            }
            
            // Check for errors
            while ((line = errorReader.readLine()) != null) {
                System.out.println("  Error: " + line);
            }
            
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.out.println("  Command failed with exit code: " + exitCode);
            }
            
        } catch (Exception e) {
            System.out.println("  Error running javap: " + e.getMessage());
        }
    }
    
    private static void showNewModuleFeatures() {
        System.out.println("\n=== javap Module Features (JDK 11+) ===");
        
        System.out.println("New module-related javap features:");
        
        System.out.println("\n1. Module Information Display:");
        System.out.println("  javap --module-path <path> --add-modules <module> <class>");
        System.out.println("  Example: javap --add-modules java.base java.lang.String");
        
        System.out.println("\n2. System Module Classes:");
        System.out.println("  Enhanced display of system module information");
        
        // Test module information display
        testModuleInformation();
        
        System.out.println("\n3. Module Descriptor Analysis:");
        testModuleDescriptor();
    }
    
    private static void testModuleInformation() {
        System.out.println("\nTesting module information display:");
        
        // Test with a system module class
        System.out.println("\nModule information for java.base classes:");
        runJavapCommand("java.lang.Module", "-v");
        
        // Test module path usage
        System.out.println("\nTesting with module path (if available):");
        try {
            Process process = Runtime.getRuntime().exec("javap --help");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            boolean foundModuleOptions = false;
            System.out.println("  Available module-related options:");
            
            while ((line = reader.readLine()) != null) {
                if (line.contains("--module-path") || line.contains("--add-modules") || 
                    line.contains("--add-exports") || line.contains("--add-opens")) {
                    System.out.println("    " + line.trim());
                    foundModuleOptions = true;
                }
            }
            
            if (!foundModuleOptions) {
                System.out.println("    No module-specific options found in javap help");
            }
            
        } catch (Exception e) {
            System.out.println("  Error checking module options: " + e.getMessage());
        }
    }
    
    private static void testModuleDescriptor() {
        System.out.println("\nModule descriptor analysis:");
        
        // Try to disassemble module-info class if available
        System.out.println("Attempting to analyze module-info.class files:");
        
        // Check common system modules
        String[] systemModules = {
            "java.base/module-info",
            "java.logging/module-info",
            "java.desktop/module-info"
        };
        
        for (String moduleClass : systemModules) {
            System.out.println("\nTrying to disassemble: " + moduleClass);
            try {
                Process process = Runtime.getRuntime().exec("javap " + moduleClass);
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                
                String line;
                int lineCount = 0;
                boolean hasOutput = false;
                
                while ((line = reader.readLine()) != null && lineCount < 10) {
                    System.out.println("  " + line);
                    hasOutput = true;
                    lineCount++;
                }
                
                // Check errors
                while ((line = errorReader.readLine()) != null) {
                    System.out.println("  Error: " + line);
                }
                
                if (!hasOutput) {
                    System.out.println("  Module descriptor not accessible or found");
                }
                
            } catch (Exception e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }
    
    private static void testOutputFormatChanges() {
        System.out.println("\n=== javap Output Format Changes ===");
        
        System.out.println("Key output format changes in JDK 11+:");
        
        System.out.println("\n1. Enhanced Bytecode Display:");
        System.out.println("  • Better formatting of constant pool entries");
        System.out.println("  • Improved method signature display");
        System.out.println("  • Enhanced generic type information");
        
        System.out.println("\n2. Module Information:");
        System.out.println("  • Module membership information");
        System.out.println("  • Package export information");
        System.out.println("  • Module dependency information");
        
        System.out.println("\n3. Annotation Display:");
        System.out.println("  • Better runtime annotation formatting");
        System.out.println("  • Enhanced parameter annotation display");
        System.out.println("  • Improved type annotation support");
        
        // Test specific output format differences
        testAnnotationDisplay();
        testGenericTypeDisplay();
        testConstantPoolDisplay();
    }
    
    private static void testAnnotationDisplay() {
        System.out.println("\nAnnotation display test:");
        
        // Test with a class that has annotations
        System.out.println("Analyzing annotations on java.lang.Deprecated:");
        runJavapCommand("java.lang.Deprecated", "-v");
        
        System.out.println("\nAnalyzing annotations on java.lang.Override:");
        runJavapCommand("java.lang.Override", "-v");
    }
    
    private static void testGenericTypeDisplay() {
        System.out.println("\nGeneric type display test:");
        
        // Test with generic classes
        System.out.println("Analyzing generic signatures on java.util.ArrayList:");
        runJavapCommand("java.util.ArrayList", "-s", "-v");
        
        System.out.println("\nAnalyzing generic signatures on java.util.HashMap:");
        runJavapCommand("java.util.HashMap", "-s");
    }
    
    private static void testConstantPoolDisplay() {
        System.out.println("\nConstant pool display test:");
        
        System.out.println("Analyzing constant pool of java.lang.String:");
        runJavapCommand("java.lang.String", "-v", "-constants");
        
        // Test with different constant pool options
        testConstantPoolOptions();
    }
    
    private static void testConstantPoolOptions() {
        System.out.println("\nConstant pool options test:");
        
        System.out.println("Available javap options:");
        try {
            Process process = Runtime.getRuntime().exec("javap -help");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            System.out.println("  javap options summary:");
            
            while ((line = reader.readLine()) != null) {
                if (line.trim().startsWith("-")) {
                    System.out.println("    " + line.trim());
                }
            }
            
        } catch (Exception e) {
            System.out.println("  Error getting javap help: " + e.getMessage());
        }
        
        // Demonstrate key options
        demonstrateKeyOptions();
    }
    
    private static void demonstrateKeyOptions() {
        System.out.println("\nDemonstrating key javap options:");
        
        String testClass = "java.lang.Integer";
        
        System.out.println("\n1. Show signatures (-s):");
        runJavapCommand(testClass, "-s");
        
        System.out.println("\n2. Show system info (-sysinfo):");
        runJavapCommand(testClass, "-sysinfo");
        
        System.out.println("\n3. Show constants (-constants):");
        runJavapCommand(testClass, "-constants");
        
        provideMigrationGuidance();
    }
    
    private static void provideMigrationGuidance() {
        System.out.println("\n=== Migration Guidance for javap ===");
        
        System.out.println("Key considerations when migrating javap usage:");
        
        System.out.println("\n1. Command Line Changes:");
        System.out.println("  • New module-related options available");
        System.out.println("  • Enhanced help output with better organization");
        System.out.println("  • Improved error messages and diagnostics");
        
        System.out.println("\n2. Output Format Changes:");
        System.out.println("  • Enhanced constant pool display");
        System.out.println("  • Better generic type information");
        System.out.println("  • Improved annotation formatting");
        System.out.println("  • Module information in class output");
        
        System.out.println("\n3. Parsing Considerations:");
        System.out.println("  • Update any scripts that parse javap output");
        System.out.println("  • Review regex patterns for output parsing");
        System.out.println("  • Test with both modular and non-modular classes");
        System.out.println("  • Handle new module-related information");
        
        System.out.println("\n4. Common Use Cases:");
        System.out.println("  Development and debugging:");
        System.out.println("    javap -v -p com.example.MyClass");
        System.out.println("  ");
        System.out.println("  Bytecode analysis:");
        System.out.println("    javap -c -v com.example.MyClass");
        System.out.println("  ");
        System.out.println("  Module information:");
        System.out.println("    javap --module-path <path> --add-modules <module> <class>");
        System.out.println("  ");
        System.out.println("  Signature analysis:");
        System.out.println("    javap -s -v com.example.GenericClass");
        
        System.out.println("\n5. Best Practices:");
        System.out.println("  • Use -v flag for comprehensive information");
        System.out.println("  • Combine -l and -v for debugging information");
        System.out.println("  • Use -p to see private members");
        System.out.println("  • Test with both system and application classes");
        System.out.println("  • Consider output size when scripting");
        System.out.println("  • Handle module path scenarios");
        
        System.out.println("\n6. Integration with Build Tools:");
        System.out.println("  • Maven exec plugin can run javap");
        System.out.println("  • Gradle can execute javap tasks");
        System.out.println("  • IDE integration may use javap internally");
        System.out.println("  • CI/CD pipelines can include javap analysis");
        
        System.out.println("\n7. Troubleshooting:");
        System.out.println("  • Ensure target class is in classpath");
        System.out.println("  • Check module path configuration");
        System.out.println("  • Verify JDK installation includes tools");
        System.out.println("  • Handle class loading and security issues");
        System.out.println("  • Test with different JDK versions");
        
        System.out.println("\nMigration Checklist:");
        System.out.println("  ☐ Test javap with existing classes");
        System.out.println("  ☐ Update build scripts using javap");
        System.out.println("  ☐ Review output parsing logic");
        System.out.println("  ☐ Test module-related functionality");
        System.out.println("  ☐ Verify IDE integrations work correctly");
        System.out.println("  ☐ Update documentation and examples");
    }
}