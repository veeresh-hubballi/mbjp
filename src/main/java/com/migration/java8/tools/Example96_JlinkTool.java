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
 * JAVA 8 BEHAVIOR: jlink tool not available
 * JDK 11 BEHAVIOR: jlink tool available for creating custom runtime images
 * 
 * ERROR TYPE: CommandNotFound
 * ERROR MESSAGE: jlink: command not found
 * 
 * MIGRATION FIX: Use jlink in JDK 9+ for creating optimized runtime images
 * EFFORT LEVEL: Simple (new tool adoption)
 */
public class Example96_JlinkTool {
    
    public static void main(String[] args) {
        testJlinkAvailability();
        demonstrateJlinkFeatures();
        showJlinkOptions();
        provideJlinkBestPractices();
    }
    
    private static void testJlinkAvailability() {
        System.out.println("=== jlink Tool Availability Test ===");
        
        System.out.println("jlink introduction in JDK 9+:");
        System.out.println("1. Java 8: No jlink tool available");
        System.out.println("2. JDK 9+: jlink creates custom runtime images");
        System.out.println("3. Reduces application size and startup time");
        
        try {
            Process process = Runtime.getRuntime().exec("jlink --version");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            System.out.println("\njlink version:");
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
                System.out.println("✓ jlink is available");
                testJlinkHelp();
            } else {
                System.out.println("✗ jlink version check failed");
            }
            
        } catch (Exception e) {
            System.out.println("✗ jlink not available: " + e.getMessage());
            System.out.println("  jlink was introduced in JDK 9");
            System.out.println("  Ensure you're running JDK 9 or later");
        }
    }
    
    private static void testJlinkHelp() {
        System.out.println("\njlink help options:");
        
        try {
            Process process = Runtime.getRuntime().exec("jlink --help");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            int lineCount = 0;
            final int MAX_LINES = 15;
            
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
            System.out.println("  Error getting jlink help: " + e.getMessage());
        }
    }
    
    private static void demonstrateJlinkFeatures() {
        System.out.println("\n=== jlink Features Demonstration ===");
        
        System.out.println("jlink creates custom Java runtime images:");
        
        System.out.println("\n1. Custom Runtime Creation:");
        System.out.println("  • Includes only required modules");
        System.out.println("  • Reduces overall application size");
        System.out.println("  • Improves startup performance");
        System.out.println("  • Self-contained deployment");
        
        System.out.println("\n2. Key Benefits:");
        System.out.println("  • Smaller distribution size");
        System.out.println("  • Faster application startup");
        System.out.println("  • Reduced memory footprint");
        System.out.println("  • Better security (fewer unused components)");
        System.out.println("  • Platform-specific optimization");
        
        demonstrateJlinkExamples();
    }
    
    private static void demonstrateJlinkExamples() {
        System.out.println("\n=== jlink Usage Examples ===");
        
        System.out.println("Common jlink command patterns:");
        
        System.out.println("\n1. Basic Runtime Creation:");
        System.out.println("  jlink --module-path $JAVA_HOME/jmods \\");
        System.out.println("        --add-modules java.base \\");
        System.out.println("        --output minimal-runtime");
        
        System.out.println("\n2. Application-Specific Runtime:");
        System.out.println("  jlink --module-path $JAVA_HOME/jmods:mods \\");
        System.out.println("        --add-modules com.myapp \\");
        System.out.println("        --launcher myapp=com.myapp/com.myapp.Main \\");
        System.out.println("        --output myapp-runtime");
        
        System.out.println("\n3. Optimized Runtime:");
        System.out.println("  jlink --module-path $JAVA_HOME/jmods:mods \\");
        System.out.println("        --add-modules com.myapp \\");
        System.out.println("        --compress=2 \\");
        System.out.println("        --strip-debug \\");
        System.out.println("        --no-man-pages \\");
        System.out.println("        --no-header-files \\");
        System.out.println("        --output optimized-runtime");
        
        System.out.println("\n4. Service-Based Runtime:");
        System.out.println("  jlink --module-path $JAVA_HOME/jmods:mods \\");
        System.out.println("        --add-modules java.base,java.net.http \\");
        System.out.println("        --bind-services \\");
        System.out.println("        --output service-runtime");
    }
    
    private static void showJlinkOptions() {
        System.out.println("\n=== jlink Command Options ===");
        
        System.out.println("Essential jlink options:");
        
        System.out.println("\n1. Module Management:");
        System.out.println("  --module-path <path>      Module search path");
        System.out.println("  --add-modules <modules>   Modules to include");
        System.out.println("  --limit-modules <modules> Limit observable modules");
        System.out.println("  --suggest-providers       Suggest service providers");
        
        System.out.println("\n2. Output Configuration:");
        System.out.println("  --output <path>           Output directory");
        System.out.println("  --launcher <name>=<module>/<main-class>  Create launcher");
        System.out.println("  --bind-services           Include service providers");
        
        System.out.println("\n3. Optimization Options:");
        System.out.println("  --compress=<level>        Compression (0=none, 1=strings, 2=zip)");
        System.out.println("  --strip-debug             Remove debug information");
        System.out.println("  --no-man-pages            Exclude manual pages");
        System.out.println("  --no-header-files         Exclude header files");
        System.out.println("  --dedup-legal-notices     Deduplicate legal notices");
        
        System.out.println("\n4. Advanced Options:");
        System.out.println("  --ignore-signing-information  Ignore signed JARs");
        System.out.println("  --exclude-files <pattern>      Exclude file patterns");
        System.out.println("  --include-locales <locales>    Include specific locales");
        System.out.println("  --order-resources              Order resources");
        
        System.out.println("\n5. Validation Options:");
        System.out.println("  --list-plugins            List available plugins");
        System.out.println("  --verbose                 Verbose output");
        System.out.println("  --help                    Show help");
        System.out.println("  --version                 Show version");
    }
    
    private static void provideJlinkBestPractices() {
        System.out.println("\n=== jlink Best Practices ===");
        
        System.out.println("Effective jlink usage strategies:");
        
        System.out.println("\n1. Module Selection Strategy:");
        System.out.println("  • Start with minimal modules (java.base)");
        System.out.println("  • Add modules incrementally as needed");
        System.out.println("  • Use --suggest-providers to find service providers");
        System.out.println("  • Test runtime thoroughly after module changes");
        
        System.out.println("\n2. Optimization Techniques:");
        System.out.println("  • Use --compress=2 for maximum size reduction");
        System.out.println("  • Enable --strip-debug for production builds");
        System.out.println("  • Exclude unnecessary files (--no-man-pages, --no-header-files)");
        System.out.println("  • Use --dedup-legal-notices to reduce duplication");
        
        System.out.println("\n3. Development Workflow:");
        System.out.println("  • Create development runtime with debug info");
        System.out.println("  • Build optimized runtime for production");
        System.out.println("  • Test on target platforms");
        System.out.println("  • Automate runtime creation in build process");
        
        System.out.println("\nSize Comparison Examples:");
        System.out.println("  Full JDK:           ~300MB");
        System.out.println("  Minimal runtime:    ~20MB");
        System.out.println("  Web app runtime:    ~40MB");
        System.out.println("  Desktop runtime:    ~80MB");
        
        System.out.println("\nCommon Module Combinations:");
        System.out.println("  Console/CLI:        java.base,java.logging");
        System.out.println("  Network Client:     java.base,java.net.http,java.logging");
        System.out.println("  Desktop App:        java.base,java.desktop,java.logging");
        System.out.println("  Database App:       java.base,java.sql,java.logging");
        System.out.println("  XML Processing:     java.base,java.xml,java.logging");
        
        System.out.println("\nMigration Opportunity:");
        System.out.println("  ✓ jlink is a new tool in JDK 9+");
        System.out.println("  ✓ No migration needed from Java 8");
        System.out.println("  ✓ Enables smaller, faster application deployment");
        System.out.println("  ✓ Perfect for cloud and container environments");
        System.out.println("  ✓ Improves startup performance significantly");
        System.out.println("  ✓ Reduces runtime dependencies and attack surface");
        
        System.out.println("\nGetting Started:");
        System.out.println("  1. Ensure JDK 9+ is installed");
        System.out.println("  2. Convert application to modules");
        System.out.println("  3. Run 'jlink --help' for options");
        System.out.println("  4. Start with basic runtime");
        System.out.println("  5. Gradually optimize for size and performance");
    }
}