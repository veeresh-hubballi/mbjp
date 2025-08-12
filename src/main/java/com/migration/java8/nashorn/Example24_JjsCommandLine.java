package com.migration.java8.nashorn;

import java.io.IOException;
import java.io.File;
import java.io.FileWriter;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: jjs command line tool available for running JavaScript
 * JDK 11 BEHAVIOR: jjs deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: CommandNotFound (in JDK 15+), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: jjs: command not found (in JDK 15+)
 * 
 * MIGRATION FIX: Use alternative JavaScript engines or Node.js
 * EFFORT LEVEL: Moderate
 */
public class Example24_JjsCommandLine {
    
    public static void main(String[] args) {
        try {
            demonstrateJjsUsage();
            demonstrateJjsWithJavaCode();
            demonstrateJjsScriptExecution();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void demonstrateJjsUsage() throws IOException, InterruptedException {
        System.out.println("=== JJS Command Line Usage ===");
        
        // Create a simple JavaScript file
        File jsFile = new File("test_script.js");
        try (FileWriter writer = new FileWriter(jsFile)) {
            writer.write("print('Hello from jjs command line tool!');\n");
            writer.write("var message = 'JavaScript executed via jjs';\n");
            writer.write("print(message);\n");
            writer.write("\n");
            writer.write("// Java integration in jjs\n");
            writer.write("var System = Java.type('java.lang.System');\n");
            writer.write("System.out.println('Java integration in jjs works!');\n");
            writer.write("\n");
            writer.write("// Environment access\n");
            writer.write("print('Java version: ' + System.getProperty('java.version'));\n");
        }
        
        // Try to execute with jjs (will fail in JDK 15+)
        try {
            ProcessBuilder pb = new ProcessBuilder("jjs", "test_script.js");
            pb.directory(new File("."));
            pb.inheritIO();
            
            System.out.println("Executing: jjs test_script.js");
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                System.out.println("jjs executed successfully");
            } else {
                System.out.println("jjs execution failed with exit code: " + exitCode);
            }
            
        } catch (IOException e) {
            System.out.println("jjs command not found or failed: " + e.getMessage());
        } finally {
            // Cleanup
            if (jsFile.exists()) {
                jsFile.delete();
            }
        }
    }
    
    private static void demonstrateJjsWithJavaCode() throws IOException {
        System.out.println("\n=== JJS with Java Integration ===");
        
        File jsFile = new File("java_integration.js");
        try (FileWriter writer = new FileWriter(jsFile)) {
            writer.write("// Complex Java integration example for jjs\n");
            writer.write("var ArrayList = Java.type('java.util.ArrayList');\n");
            writer.write("var HashMap = Java.type('java.util.HashMap');\n");
            writer.write("var File = Java.type('java.io.File');\n");
            writer.write("var System = Java.type('java.lang.System');\n");
            writer.write("\n");
            writer.write("// Create and populate collections\n");
            writer.write("var list = new ArrayList();\n");
            writer.write("list.add('First item');\n");
            writer.write("list.add('Second item');\n");
            writer.write("list.add('Third item');\n");
            writer.write("\n");
            writer.write("var map = new HashMap();\n");
            writer.write("map.put('name', 'Nashorn Script');\n");
            writer.write("map.put('version', '1.0');\n");
            writer.write("map.put('engine', 'jjs');\n");
            writer.write("\n");
            writer.write("// Output results\n");
            writer.write("print('List contents:');\n");
            writer.write("for (var i = 0; i < list.size(); i++) {\n");
            writer.write("  print('  ' + (i + 1) + ': ' + list.get(i));\n");
            writer.write("}\n");
            writer.write("\n");
            writer.write("print('\\nMap contents:');\n");
            writer.write("map.entrySet().forEach(function(entry) {\n");
            writer.write("  print('  ' + entry.getKey() + ': ' + entry.getValue());\n");
            writer.write("});\n");
            writer.write("\n");
            writer.write("// File operations\n");
            writer.write("var currentDir = new File('.');\n");
            writer.write("print('\\nCurrent directory: ' + currentDir.getAbsolutePath());\n");
            writer.write("print('Files in current directory:');\n");
            writer.write("var files = currentDir.listFiles();\n");
            writer.write("if (files) {\n");
            writer.write("  for (var i = 0; i < Math.min(5, files.length); i++) {\n");
            writer.write("    print('  ' + files[i].getName());\n");
            writer.write("  }\n");
            writer.write("}\n");
        }
        
        try {
            ProcessBuilder pb = new ProcessBuilder("jjs", "java_integration.js");
            pb.inheritIO();
            
            System.out.println("Executing complex Java integration script...");
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            System.out.println("Script execution " + (exitCode == 0 ? "successful" : "failed"));
            
        } catch (IOException | InterruptedException e) {
            System.out.println("Failed to execute jjs: " + e.getMessage());
        } finally {
            if (jsFile.exists()) {
                jsFile.delete();
            }
        }
    }
    
    private static void demonstrateJjsScriptExecution() throws IOException {
        System.out.println("\n=== JJS Interactive Mode ===");
        
        // Create script that demonstrates jjs interactive features
        File jsFile = new File("interactive_demo.js");
        try (FileWriter writer = new FileWriter(jsFile)) {
            writer.write("// Interactive jjs features\n");
            writer.write("print('Starting interactive demo...');\n");
            writer.write("\n");
            writer.write("// Command line arguments access\n");
            writer.write("if (typeof arguments !== 'undefined' && arguments.length > 0) {\n");
            writer.write("  print('Command line arguments:');\n");
            writer.write("  for (var i = 0; i < arguments.length; i++) {\n");
            writer.write("    print('  arg[' + i + ']: ' + arguments[i]);\n");
            writer.write("  }\n");
            writer.write("} else {\n");
            writer.write("  print('No command line arguments provided');\n");
            writer.write("}\n");
            writer.write("\n");
            writer.write("// Environment variables\n");
            writer.write("var System = Java.type('java.lang.System');\n");
            writer.write("var env = System.getenv();\n");
            writer.write("print('\\nSome environment variables:');\n");
            writer.write("print('JAVA_HOME: ' + env.get('JAVA_HOME'));\n");
            writer.write("print('PATH: ' + (env.get('PATH') ? env.get('PATH').substring(0, 100) + '...' : 'not set'));\n");
            writer.write("\n");
            writer.write("// System properties\n");
            writer.write("print('\\nSystem properties:');\n");
            writer.write("print('Java version: ' + System.getProperty('java.version'));\n");
            writer.write("print('OS name: ' + System.getProperty('os.name'));\n");
            writer.write("print('User name: ' + System.getProperty('user.name'));\n");
        }
        
        try {
            ProcessBuilder pb = new ProcessBuilder("jjs", "interactive_demo.js", "--", "arg1", "arg2", "arg3");
            pb.inheritIO();
            
            System.out.println("Executing interactive demo...");
            Process process = pb.start();
            process.waitFor();
            
        } catch (IOException | InterruptedException e) {
            System.out.println("Failed to execute interactive demo: " + e.getMessage());
        } finally {
            if (jsFile.exists()) {
                jsFile.delete();
            }
        }
    }
    
    // Migration alternatives (commented out)
    /*
    // Alternative 1: Use Node.js instead of jjs
    public static void useNodeJS() throws IOException, InterruptedException {
        // Create JavaScript file for Node.js
        File jsFile = new File("node_script.js");
        try (FileWriter writer = new FileWriter(jsFile)) {
            writer.write("console.log('Hello from Node.js!');\n");
            writer.write("console.log('Node.js version:', process.version);\n");
            writer.write("console.log('Arguments:', process.argv.slice(2));\n");
        }
        
        ProcessBuilder pb = new ProcessBuilder("node", "node_script.js", "arg1", "arg2");
        pb.inheritIO();
        Process process = pb.start();
        process.waitFor();
        
        jsFile.delete();
    }
    
    // Alternative 2: Use Rhino command line
    public static void useRhinoCommandLine() throws IOException, InterruptedException {
        // Requires Rhino JAR in classpath
        ProcessBuilder pb = new ProcessBuilder("java", "-cp", "rhino.jar", 
            "org.mozilla.javascript.tools.shell.Main", "script.js");
        pb.inheritIO();
        Process process = pb.start();
        process.waitFor();
    }
    
    // Alternative 3: Use GraalVM js command
    public static void useGraalJS() throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("js", "script.js");
        pb.inheritIO();
        Process process = pb.start();
        process.waitFor();
    }
    */
}