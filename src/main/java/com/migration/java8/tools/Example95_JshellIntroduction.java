package com.migration.java8.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * BREAKING CHANGE TYPE: New Feature
 * 
 * JAVA 8 BEHAVIOR: JShell not available
 * JDK 11 BEHAVIOR: JShell REPL available for interactive Java development
 * 
 * ERROR TYPE: CommandNotFound
 * ERROR MESSAGE: jshell: command not found
 * 
 * MIGRATION FIX: Use JShell in JDK 9+ for interactive development and learning
 * EFFORT LEVEL: Simple (new tool adoption)
 */
public class Example95_JshellIntroduction {
    
    public static void main(String[] args) {
        testJshellAvailability();
        demonstrateJshellFeatures();
        showJshellCommands();
        provideJshellBestPractices();
    }
    
    private static void testJshellAvailability() {
        System.out.println("=== JShell Availability Test ===");
        
        System.out.println("JShell introduction in JDK 9+:");
        System.out.println("1. Java 8: No interactive REPL available");
        System.out.println("2. JDK 9+: JShell provides Read-Eval-Print Loop");
        System.out.println("3. Interactive Java development and learning tool");
        
        try {
            Process process = Runtime.getRuntime().exec("jshell --version");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            System.out.println("\nJShell version:");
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
                System.out.println("✓ JShell is available");
                testJshellHelp();
            } else {
                System.out.println("✗ JShell version check failed");
            }
            
        } catch (Exception e) {
            System.out.println("✗ JShell not available: " + e.getMessage());
            System.out.println("  JShell was introduced in JDK 9");
            System.out.println("  Ensure you're running JDK 9 or later");
        }
    }
    
    private static void testJshellHelp() {
        System.out.println("\nJShell help options:");
        
        try {
            Process process = Runtime.getRuntime().exec("jshell --help");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            int lineCount = 0;
            final int MAX_LINES = 10;
            
            System.out.println("  Key options (first " + MAX_LINES + " lines):");
            while ((line = reader.readLine()) != null && lineCount < MAX_LINES) {
                if (line.trim().startsWith("--") || line.contains("Usage:") || line.contains("Options:")) {
                    System.out.println("    " + line);
                }
                lineCount++;
            }
            
            if (lineCount >= MAX_LINES) {
                System.out.println("    ... (help output truncated)");
            }
            
        } catch (Exception e) {
            System.out.println("  Error getting JShell help: " + e.getMessage());
        }
    }
    
    private static void demonstrateJshellFeatures() {
        System.out.println("\n=== JShell Features Demonstration ===");
        
        System.out.println("JShell is a Read-Eval-Print Loop (REPL) for Java:");
        
        System.out.println("\n1. Interactive Java Execution:");
        System.out.println("  • Execute Java code without compilation");
        System.out.println("  • Immediate feedback and results");
        System.out.println("  • Perfect for learning and experimentation");
        
        System.out.println("\n2. Key Features:");
        System.out.println("  • Tab completion for code");
        System.out.println("  • Built-in help system");
        System.out.println("  • History and command recall");
        System.out.println("  • Save and load sessions");
        System.out.println("  • Custom startup scripts");
        
        demonstrateJshellExamples();
    }
    
    private static void demonstrateJshellExamples() {
        System.out.println("\n=== JShell Usage Examples ===");
        
        System.out.println("Example JShell session (what you would type):");
        
        System.out.println("\n1. Basic Arithmetic:");
        System.out.println("  jshell> int x = 10");
        System.out.println("  x ==> 10");
        System.out.println("  jshell> int y = 20");
        System.out.println("  y ==> 20");
        System.out.println("  jshell> x + y");
        System.out.println("  $3 ==> 30");
        
        System.out.println("\n2. Method Definition:");
        System.out.println("  jshell> int add(int a, int b) { return a + b; }");
        System.out.println("  |  created method add(int,int)");
        System.out.println("  jshell> add(5, 3)");
        System.out.println("  $5 ==> 8");
        
        System.out.println("\n3. Class Definition:");
        System.out.println("  jshell> class Person {");
        System.out.println("     ...>   String name;");
        System.out.println("     ...>   Person(String name) { this.name = name; }");
        System.out.println("     ...>   public String toString() { return \"Person: \" + name; }");
        System.out.println("     ...> }");
        System.out.println("  |  created class Person");
        
        System.out.println("\n4. Object Creation:");
        System.out.println("  jshell> Person p = new Person(\"Alice\")");
        System.out.println("  p ==> Person: Alice");
    }
    
    private static void showJshellCommands() {
        System.out.println("\n=== JShell Commands ===");
        
        System.out.println("JShell built-in commands (start with /):");
        
        System.out.println("\n1. Help and Information:");
        System.out.println("  /help                 Show help information");
        System.out.println("  /list                 List current session snippets");
        System.out.println("  /vars                 List declared variables");
        System.out.println("  /methods              List declared methods");
        System.out.println("  /types                List declared types");
        
        System.out.println("\n2. Session Management:");
        System.out.println("  /save <file>          Save session to file");
        System.out.println("  /open <file>          Load and execute file");
        System.out.println("  /reset                Reset session state");
        System.out.println("  /exit                 Exit JShell");
        
        System.out.println("\n3. History and Editing:");
        System.out.println("  /history              Show command history");
        System.out.println("  /edit                 Edit snippets in editor");
        
        System.out.println("\n4. Imports:");
        System.out.println("  /imports              List current imports");
        System.out.println("  /env                  Show environment settings");
    }
    
    private static void provideJshellBestPractices() {
        System.out.println("\n=== JShell Best Practices ===");
        
        System.out.println("How to effectively use JShell:");
        
        System.out.println("\n1. Learning and Exploration:");
        System.out.println("  • Test new Java features interactively");
        System.out.println("  • Explore API behavior without full programs");
        System.out.println("  • Quickly verify code snippets");
        System.out.println("  • Experiment with algorithms and data structures");
        
        System.out.println("\n2. Development Workflow:");
        System.out.println("  • Prototype methods before adding to classes");
        System.out.println("  • Test regular expressions and string operations");
        System.out.println("  • Debug complex expressions step by step");
        System.out.println("  • Validate mathematical calculations");
        
        System.out.println("\n3. Educational Use:");
        System.out.println("  • Teach Java concepts interactively");
        System.out.println("  • Demonstrate language features");
        System.out.println("  • Provide immediate feedback to students");
        System.out.println("  • Create interactive coding exercises");
        
        System.out.println("\nMigration Opportunity:");
        System.out.println("  ✓ JShell is a new tool in JDK 9+");
        System.out.println("  ✓ No migration needed from Java 8");
        System.out.println("  ✓ Adds powerful interactive development capability");
        System.out.println("  ✓ Enhances learning and prototyping workflows");
        System.out.println("  ✓ Complements traditional development tools");
        
        System.out.println("\nGetting Started:");
        System.out.println("  1. Ensure JDK 9+ is installed");
        System.out.println("  2. Run 'jshell' from command line");
        System.out.println("  3. Type '/help' for built-in guidance");
        System.out.println("  4. Start with simple expressions");
        System.out.println("  5. Gradually explore advanced features");
    }
}