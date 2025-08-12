package com.migration.java8.modules;

/**
 * BREAKING CHANGE TYPE: Structural
 * 
 * JAVA 8 BEHAVIOR: No module-info.java required, packages freely accessible
 * JDK 11 BEHAVIOR: module-info.java required for named modules, explicit dependencies needed
 * 
 * ERROR TYPE: CompilationError, ModuleResolutionException
 * ERROR MESSAGE: module not found, package not visible, requires directive missing
 * 
 * MIGRATION FIX: Create module-info.java with proper requires, exports, and opens declarations
 * EFFORT LEVEL: Moderate to Complex
 */
public class Example80_ModuleInfoRequirements {
    
    public static void main(String[] args) {
        explainModuleInfoBasics();
        showModuleInfoStructure();
        demonstrateCommonPatterns();
        provideMigrationGuidance();
    }
    
    private static void explainModuleInfoBasics() {
        System.out.println("=== module-info.java Basics ===");
        
        System.out.println("Purpose of module-info.java:");
        System.out.println("  • Declares module name and version");
        System.out.println("  • Specifies dependencies (requires)");
        System.out.println("  • Controls API visibility (exports)");
        System.out.println("  • Enables reflection access (opens)");
        System.out.println("  • Declares service usage and provision");
        
        System.out.println("\nLocation and naming:");
        System.out.println("  • Must be in source root directory");
        System.out.println("  • Must be named exactly 'module-info.java'");
        System.out.println("  • Compiles to 'module-info.class'");
        System.out.println("  • One per module/JAR");
        
        System.out.println("\nBasic syntax:");
        System.out.println("```java");
        System.out.println("module com.mycompany.myapp {");
        System.out.println("    // Module declarations");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nAutomatic vs Named modules:");
        System.out.println("  Automatic: JAR on module path without module-info.java");
        System.out.println("  Named: JAR with explicit module-info.java");
        System.out.println("  Unnamed: JAR on classpath (traditional behavior)");
    }
    
    private static void showModuleInfoStructure() {
        System.out.println("\n=== module-info.java Structure ===");
        
        System.out.println("Complete example:");
        System.out.println("```java");
        System.out.println("/**");
        System.out.println(" * My Application Module");
        System.out.println(" * @author John Doe");
        System.out.println(" * @version 1.0");
        System.out.println(" */");
        System.out.println("module com.mycompany.myapp {");
        System.out.println("    // JDK modules");
        System.out.println("    requires java.base;          // Implicit, don't need to declare");
        System.out.println("    requires java.logging;");
        System.out.println("    requires java.sql;");
        System.out.println("    ");
        System.out.println("    // External library modules");
        System.out.println("    requires com.fasterxml.jackson.core;");
        System.out.println("    requires org.apache.commons.lang3;");
        System.out.println("    ");
        System.out.println("    // Transitive dependencies (re-exported)");
        System.out.println("    requires transitive com.mycompany.api;");
        System.out.println("    ");
        System.out.println("    // Optional dependencies");
        System.out.println("    requires static com.mycompany.optional;");
        System.out.println("    ");
        System.out.println("    // Exported packages (API)");
        System.out.println("    exports com.mycompany.myapp.api;");
        System.out.println("    exports com.mycompany.myapp.util;");
        System.out.println("    ");
        System.out.println("    // Qualified exports (specific modules only)");
        System.out.println("    exports com.mycompany.myapp.internal to");
        System.out.println("        com.mycompany.myapp.tests,");
        System.out.println("        com.mycompany.myapp.plugins;");
        System.out.println("    ");
        System.out.println("    // Opens for reflection");
        System.out.println("    opens com.mycompany.myapp.entity;");
        System.out.println("    opens com.mycompany.myapp.config to");
        System.out.println("        spring.core,");
        System.out.println("        spring.beans;");
        System.out.println("    ");
        System.out.println("    // Service usage");
        System.out.println("    uses com.mycompany.api.Plugin;");
        System.out.println("    uses java.util.spi.ToolProvider;");
        System.out.println("    ");
        System.out.println("    // Service provision");
        System.out.println("    provides com.mycompany.api.Plugin");
        System.out.println("        with com.mycompany.myapp.plugins.DefaultPlugin;");
        System.out.println("}");
        System.out.println("```");
        
        explainEachDirective();
    }
    
    private static void explainEachDirective() {
        System.out.println("\n=== Directive Explanations ===");
        
        System.out.println("requires:");
        System.out.println("  • Declares dependency on another module");
        System.out.println("  • Module must be present at compile and runtime");
        System.out.println("  • Can read exported packages from required module");
        
        System.out.println("\nrequires transitive:");
        System.out.println("  • Re-exports the dependency to consumers");
        System.out.println("  • Modules requiring this module also get transitive dependency");
        System.out.println("  • Use for API modules that expose types from dependencies");
        
        System.out.println("\nrequires static:");
        System.out.println("  • Optional dependency (compile-time only)");
        System.out.println("  • Module can function without it at runtime");
        System.out.println("  • Use for optional features or development tools");
        
        System.out.println("\nexports:");
        System.out.println("  • Makes package accessible to all other modules");
        System.out.println("  • Only public types in exported packages are accessible");
        System.out.println("  • Fundamental to module API design");
        
        System.out.println("\nexports...to:");
        System.out.println("  • Qualified export to specific modules only");
        System.out.println("  • More restrictive than open exports");
        System.out.println("  • Use for friend/internal APIs");
        
        System.out.println("\nopens:");
        System.out.println("  • Allows deep reflection access to package");
        System.out.println("  • Permits setAccessible() calls");
        System.out.println("  • Required by frameworks like Spring, Hibernate");
        
        System.out.println("\nopens...to:");
        System.out.println("  • Qualified opens to specific modules only");
        System.out.println("  • More secure than open reflection access");
        System.out.println("  • Specify exactly which frameworks need access");
        
        System.out.println("\nuses:");
        System.out.println("  • Declares consumption of a service");
        System.out.println("  • Enables ServiceLoader.load() to find implementations");
        System.out.println("  • Required for service discovery");
        
        System.out.println("\nprovides...with:");
        System.out.println("  • Declares service implementation");
        System.out.println("  • Implementation class must be accessible");
        System.out.println("  • Can provide multiple implementations");
    }
    
    private static void demonstrateCommonPatterns() {
        System.out.println("\n=== Common module-info.java Patterns ===");
        
        System.out.println("1. Simple Application Module:");
        System.out.println("```java");
        System.out.println("module com.myapp {");
        System.out.println("    requires java.logging;");
        System.out.println("    requires java.sql;");
        System.out.println("    requires com.fasterxml.jackson.core;");
        System.out.println("    ");
        System.out.println("    exports com.myapp.api;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n2. Library Module (API):");
        System.out.println("```java");
        System.out.println("module com.mylib.api {");
        System.out.println("    requires transitive java.sql;  // Expose JDBC types");
        System.out.println("    ");
        System.out.println("    exports com.mylib.api;");
        System.out.println("    exports com.mylib.api.exceptions;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n3. Implementation Module:");
        System.out.println("```java");
        System.out.println("module com.mylib.impl {");
        System.out.println("    requires com.mylib.api;");
        System.out.println("    requires java.sql;");
        System.out.println("    ");
        System.out.println("    // Don't export implementation packages");
        System.out.println("    ");
        System.out.println("    provides com.mylib.api.Service");
        System.out.println("        with com.mylib.impl.ServiceImpl;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n4. Framework Integration Module:");
        System.out.println("```java");
        System.out.println("module com.myapp.web {");
        System.out.println("    requires com.myapp.core;");
        System.out.println("    requires spring.web;");
        System.out.println("    requires spring.context;");
        System.out.println("    ");
        System.out.println("    exports com.myapp.web.controllers;");
        System.out.println("    ");
        System.out.println("    // Open for Spring framework");
        System.out.println("    opens com.myapp.web.controllers to");
        System.out.println("        spring.core,");
        System.out.println("        spring.beans;");
        System.out.println("    opens com.myapp.web.config to");
        System.out.println("        spring.core;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\n5. Test Module:");
        System.out.println("```java");
        System.out.println("module com.myapp.tests {");
        System.out.println("    requires com.myapp;");
        System.out.println("    requires junit;");
        System.out.println("    requires org.mockito;");
        System.out.println("    ");
        System.out.println("    // Tests usually don't export anything");
        System.out.println("    ");
        System.out.println("    // May need access to internal packages for testing");
        System.out.println("    opens com.myapp.tests to");
        System.out.println("        junit,");
        System.out.println("        org.mockito;");
        System.out.println("}");
        System.out.println("```");
    }
    
    private static void provideMigrationGuidance() {
        System.out.println("\n=== Migration Guidance ===");
        
        System.out.println("Step 1: Analyze Dependencies");
        System.out.println("  • Use jdeps to analyze existing JAR:");
        System.out.println("    jdeps --generate-module-info out myapp.jar");
        System.out.println("  • Review generated module-info.java");
        System.out.println("  • Identify all external dependencies");
        
        System.out.println("\nStep 2: Create Basic module-info.java");
        System.out.println("  • Start with module name (reverse domain)");
        System.out.println("  • Add requires for all dependencies");
        System.out.println("  • Export public API packages");
        System.out.println("  • Compile and test");
        
        System.out.println("\nStep 3: Handle Compilation Errors");
        System.out.println("  • Add missing requires directives");
        System.out.println("  • Export packages needed by other modules");
        System.out.println("  • Open packages for framework access");
        
        System.out.println("\nStep 4: Handle Runtime Issues");
        System.out.println("  • Add opens for reflection-heavy frameworks");
        System.out.println("  • Declare service usage with 'uses'");
        System.out.println("  • Provide service implementations");
        
        System.out.println("\nStep 5: Refine and Optimize");
        System.out.println("  • Use qualified exports where appropriate");
        System.out.println("  • Add transitive requires for API modules");
        System.out.println("  • Consider static requires for optional deps");
        
        showCommonIssues();
    }
    
    private static void showCommonIssues() {
        System.out.println("\n=== Common Issues and Solutions ===");
        
        System.out.println("1. \"package is not visible\"");
        System.out.println("   Problem: Required module doesn't export the package");
        System.out.println("   Solution: Add exports directive to dependency module");
        System.out.println("   Or: Use --add-exports flag temporarily");
        
        System.out.println("\n2. \"module not found\"");
        System.out.println("   Problem: Required module not on module path");
        System.out.println("   Solution: Ensure module is on --module-path");
        System.out.println("   Or: Check module name matches JAR's module name");
        
        System.out.println("\n3. \"does not read module\"");
        System.out.println("   Problem: Missing requires directive");
        System.out.println("   Solution: Add requires for the needed module");
        
        System.out.println("\n4. Framework reflection failures");
        System.out.println("   Problem: Framework cannot access classes via reflection");
        System.out.println("   Solution: Add opens directive for framework packages");
        System.out.println("   Example: opens com.myapp.entities to hibernate.core;");
        
        System.out.println("\n5. Split package errors");
        System.out.println("   Problem: Same package in multiple modules");
        System.out.println("   Solution: Reorganize packages or use --patch-module");
        
        System.out.println("\n6. Circular dependencies");
        System.out.println("   Problem: Module A requires B, B requires A");
        System.out.println("   Solution: Extract common API to separate module");
        
        System.out.println("\nBest Practices:");
        System.out.println("  • Use reverse domain notation for module names");
        System.out.println("  • Keep module-info.java minimal and focused");
        System.out.println("  • Export only what's needed by consumers");
        System.out.println("  • Use qualified exports for internal APIs");
        System.out.println("  • Document module design decisions");
        System.out.println("  • Test with strict module enforcement");
        System.out.println("  • Consider module boundaries during design");
        
        System.out.println("\nValidation commands:");
        System.out.println("  jdeps --module-path mods --check mymodule");
        System.out.println("  java --describe-module com.myapp");
        System.out.println("  java --show-module-resolution --module com.myapp");
    }
}