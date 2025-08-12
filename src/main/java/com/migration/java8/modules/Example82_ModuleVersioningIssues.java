package com.migration.java8.modules;

/**
 * BREAKING CHANGE TYPE: Behavioral  
 * 
 * JAVA 8 BEHAVIOR: Multiple versions of same library can coexist on classpath
 * JDK 11 BEHAVIOR: Module system prevents multiple versions, only one module name allowed
 * 
 * ERROR TYPE: FindException, LayerInstantiationException
 * ERROR MESSAGE: Module X found in multiple locations, duplicate module
 * 
 * MIGRATION FIX: Use single version per module, dependency management, or stay on classpath
 * EFFORT LEVEL: Moderate to Complex
 */
public class Example82_ModuleVersioningIssues {
    
    public static void main(String[] args) {
        explainVersioningProblem();
        demonstrateVersionConflicts();
        showDetectionMethods();
        provideSolutions();
    }
    
    private static void explainVersioningProblem() {
        System.out.println("=== Module Versioning Problem ===");
        
        System.out.println("Java 8 behavior (classpath):");
        System.out.println("  • Multiple versions of same library can coexist");
        System.out.println("  • First found version is loaded (classloader order)");
        System.out.println("  • Different parts of application can use different versions");
        System.out.println("  • Version conflicts resolved by classloader hierarchy");
        
        System.out.println("\nJDK 11+ behavior (module system):");
        System.out.println("  • Only one module with given name allowed");
        System.out.println("  • Module system checks for duplicates at startup");
        System.out.println("  • Fails fast if duplicate modules found");
        System.out.println("  • Version information in module-info.java is ignored");
        
        System.out.println("\nWhy this is breaking:");
        System.out.println("  • Common to have multiple versions in enterprise apps");
        System.out.println("  • Transitive dependencies can bring different versions");
        System.out.println("  • Legacy code may depend on specific version behaviors");
        System.out.println("  • Build tools may not catch version conflicts");
        
        demonstrateVersionConflictScenario();
    }
    
    private static void demonstrateVersionConflictScenario() {
        System.out.println("\n=== Version Conflict Scenario ===");
        
        System.out.println("Example dependency tree:");
        System.out.println("  my-app-1.0.jar");
        System.out.println("  ├── commons-lang3-3.12.0.jar → commons.lang3 (module)");
        System.out.println("  ├── library-a-2.0.jar");
        System.out.println("  │   └── commons-lang3-3.10.0.jar → commons.lang3 (module)");
        System.out.println("  └── library-b-1.5.jar");
        System.out.println("      └── commons-lang3-3.11.0.jar → commons.lang3 (module)");
        
        System.out.println("\nClasspath behavior (Java 8):");
        System.out.println("  ✓ All JARs loaded, first commons-lang3 version wins");
        System.out.println("  ✓ Application runs (may have subtle version issues)");
        System.out.println("  ⚠ Version conflicts hidden, may cause runtime issues");
        
        System.out.println("\nModule path behavior (JDK 11+):");
        System.out.println("  ✗ Module system detects duplicate 'commons.lang3' modules");
        System.out.println("  ✗ Application fails to start");
        System.out.println("  ✗ Error: Module commons.lang3 found in multiple locations");
        
        analyzeCurrentClasspath();
    }
    
    private static void analyzeCurrentClasspath() {
        System.out.println("\n=== Current Classpath Analysis ===");
        
        String classpath = System.getProperty("java.class.path");
        if (classpath != null && !classpath.isEmpty()) {
            String[] entries = classpath.split(System.getProperty("path.separator"));
            
            System.out.println("Analyzing " + entries.length + " classpath entries for potential conflicts:");
            
            java.util.Map<String, java.util.List<String>> moduleNames = new java.util.HashMap<>();
            
            for (String entry : entries) {
                if (entry.endsWith(".jar")) {
                    String jarName = entry.substring(entry.lastIndexOf('/') + 1);
                    String potentialModuleName = deriveModuleName(jarName);
                    
                    moduleNames.computeIfAbsent(potentialModuleName, k -> new java.util.ArrayList<>()).add(jarName);
                }
            }
            
            // Look for potential conflicts
            boolean foundConflicts = false;
            for (java.util.Map.Entry<String, java.util.List<String>> entry : moduleNames.entrySet()) {
                if (entry.getValue().size() > 1) {
                    foundConflicts = true;
                    System.out.println("  ⚠ Potential conflict for module '" + entry.getKey() + "':");
                    for (String jar : entry.getValue()) {
                        System.out.println("    - " + jar);
                    }
                }
            }
            
            if (!foundConflicts) {
                System.out.println("  ✓ No obvious module name conflicts detected");
            }
            
        } else {
            System.out.println("No classpath information available");
        }
    }
    
    private static String deriveModuleName(String jarFileName) {
        // Simplified automatic module name derivation
        String name = jarFileName;
        
        if (name.endsWith(".jar")) {
            name = name.substring(0, name.length() - 4);
        }
        
        // Remove version numbers
        name = name.replaceAll("-\\d+(\\.\\d+)*(-SNAPSHOT|-RELEASE)?$", "");
        name = name.replaceAll("_\\d+(\\.\\d+)*$", "");
        
        // Replace non-alphanumeric with dots
        name = name.replaceAll("[^a-zA-Z0-9]", ".");
        name = name.replaceAll("\\.+", ".");
        name = name.replaceAll("^\\.|\\.$", "");
        name = name.toLowerCase();
        
        return name;
    }
    
    private static void demonstrateVersionConflicts() {
        System.out.println("\n=== Common Version Conflict Patterns ===");
        
        System.out.println("1. Transitive Dependency Conflicts:");
        System.out.println("   Your app → library-a → commons-lang3-3.10.0.jar");
        System.out.println("   Your app → library-b → commons-lang3-3.12.0.jar");
        System.out.println("   Both become automatic module 'commons.lang3'");
        System.out.println("   Result: Module system error");
        
        System.out.println("\n2. Direct vs Transitive Conflicts:");
        System.out.println("   Your app directly includes: jackson-core-2.12.0.jar");
        System.out.println("   Framework brings: jackson-core-2.10.5.jar");
        System.out.println("   Both have module name 'com.fasterxml.jackson.core'");
        System.out.println("   Result: Duplicate module error");
        
        System.out.println("\n3. Different Artifact Same Module:");
        System.out.println("   commons-lang-2.6.jar → commons.lang (automatic module)");
        System.out.println("   commons-lang3-3.12.0.jar → commons.lang3 (automatic module)");
        System.out.println("   These are OK - different module names");
        
        System.out.println("\n4. Snapshot vs Release Conflicts:");
        System.out.println("   my-library-1.0-SNAPSHOT.jar → my.library");
        System.out.println("   my-library-1.0.jar → my.library");
        System.out.println("   Same module name, different versions");
        System.out.println("   Result: Duplicate module error");
        
        showRealWorldExamples();
    }
    
    private static void showRealWorldExamples() {
        System.out.println("\n=== Real-World Conflict Examples ===");
        
        String[][] conflictExamples = {
            {"Spring Framework", "spring-core-5.2.0.jar", "spring-core-5.3.0.jar", "spring.core"},
            {"Jackson", "jackson-databind-2.10.0.jar", "jackson-databind-2.12.0.jar", "com.fasterxml.jackson.databind"},
            {"SLF4J", "slf4j-api-1.7.25.jar", "slf4j-api-1.7.30.jar", "org.slf4j"},
            {"Guava", "guava-28.0-jre.jar", "guava-30.1-jre.jar", "com.google.common"},
            {"Apache Commons", "commons-collections-3.2.2.jar", "commons-collections4-4.4.jar", "Different modules (OK)"}
        };
        
        System.out.printf("%-15s %-25s %-25s %-30s%n", "Library", "Version 1", "Version 2", "Module Name");
        System.out.println("─".repeat(95));
        
        for (String[] example : conflictExamples) {
            System.out.printf("%-15s %-25s %-25s %-30s%n", 
                example[0], example[1], example[2], example[3]);
        }
        
        System.out.println("\nNotes:");
        System.out.println("  • Most conflicts occur with popular libraries");
        System.out.println("  • Automatic module names derived from JAR filename");
        System.out.println("  • Version numbers are stripped from module names");
        System.out.println("  • Different major versions may have different module names");
    }
    
    private static void showDetectionMethods() {
        System.out.println("\n=== Conflict Detection Methods ===");
        
        System.out.println("1. Build-time Detection:");
        System.out.println("   Maven:");
        System.out.println("   mvn dependency:tree -Dverbose");
        System.out.println("   mvn enforcer:enforce (with DependencyConvergence rule)");
        System.out.println("   ");
        System.out.println("   Gradle:");
        System.out.println("   ./gradlew dependencies --configuration runtimeClasspath");
        System.out.println("   ./gradlew dependencyInsight --dependency commons-lang3");
        
        System.out.println("\n2. Runtime Detection:");
        System.out.println("   java --module-path mods --dry-run --module com.myapp");
        System.out.println("   java --show-module-resolution --module com.myapp");
        
        System.out.println("\n3. Static Analysis:");
        System.out.println("   jdeps --module-path mods --check com.myapp");
        System.out.println("   jdeps --list-deps myapp.jar");
        
        System.out.println("\n4. Custom Detection Script:");
        System.out.println("```bash");
        System.out.println("#!/bin/bash");
        System.out.println("# Find potential module name conflicts");
        System.out.println("find . -name '*.jar' | while read jar; do");
        System.out.println("    basename=\"$(basename \"$jar\" .jar)\"");
        System.out.println("    # Strip version numbers");
        System.out.println("    module_name=$(echo \"$basename\" | sed 's/-[0-9].*//' | tr '-_' '.' | tr '[:upper:]' '[:lower:]')");
        System.out.println("    echo \"$module_name $jar\"");
        System.out.println("done | sort | uniq -c | awk '$1 > 1'");
        System.out.println("```");
        
        demonstrateDetectionExample();
    }
    
    private static void demonstrateDetectionExample() {
        System.out.println("\n=== Detection Example ===");
        
        System.out.println("Sample dependency analysis output:");
        System.out.println("```");
        System.out.println("[INFO] com.myapp:myapp:jar:1.0");
        System.out.println("[INFO] +- org.apache.commons:commons-lang3:jar:3.12.0:compile");
        System.out.println("[INFO] +- com.library:library-a:jar:2.0:compile");
        System.out.println("[INFO] |  \\- org.apache.commons:commons-lang3:jar:3.10.0:compile (version managed from 3.12.0)");
        System.out.println("[INFO] \\- com.library:library-b:jar:1.5:compile");
        System.out.println("[INFO]    \\- org.apache.commons:commons-lang3:jar:3.11.0:compile (version managed from 3.12.0)");
        System.out.println("```");
        
        System.out.println("\nInterpretation:");
        System.out.println("  • Direct dependency: commons-lang3:3.12.0");
        System.out.println("  • Transitive from library-a: commons-lang3:3.10.0 (managed to 3.12.0)");
        System.out.println("  • Transitive from library-b: commons-lang3:3.11.0 (managed to 3.12.0)");
        System.out.println("  • Result: Only 3.12.0 on classpath (dependency management working)");
        System.out.println("  • Module path: Would have same module name 'commons.lang3'");
    }
    
    private static void provideSolutions() {
        System.out.println("\n=== Version Conflict Solutions ===");
        
        System.out.println("1. Dependency Management (Preferred):");
        System.out.println("   Maven:");
        System.out.println("   ```xml");
        System.out.println("   <dependencyManagement>");
        System.out.println("       <dependencies>");
        System.out.println("           <dependency>");
        System.out.println("               <groupId>org.apache.commons</groupId>");
        System.out.println("               <artifactId>commons-lang3</artifactId>");
        System.out.println("               <version>3.12.0</version>");
        System.out.println("           </dependency>");
        System.out.println("       </dependencies>");
        System.out.println("   </dependencyManagement>");
        System.out.println("   ```");
        
        System.out.println("\n   Gradle:");
        System.out.println("   ```gradle");
        System.out.println("   configurations.all {");
        System.out.println("       resolutionStrategy {");
        System.out.println("           force 'org.apache.commons:commons-lang3:3.12.0'");
        System.out.println("       }");
        System.out.println("   }");
        System.out.println("   ```");
        
        System.out.println("\n2. Exclusions:");
        System.out.println("   ```xml");
        System.out.println("   <dependency>");
        System.out.println("       <groupId>com.library</groupId>");
        System.out.println("       <artifactId>library-a</artifactId>");
        System.out.println("       <version>2.0</version>");
        System.out.println("       <exclusions>");
        System.out.println("           <exclusion>");
        System.out.println("               <groupId>org.apache.commons</groupId>");
        System.out.println("               <artifactId>commons-lang3</artifactId>");
        System.out.println("           </exclusion>");
        System.out.println("       </exclusions>");
        System.out.println("   </dependency>");
        System.out.println("   ```");
        
        System.out.println("\n3. Stay on Classpath:");
        System.out.println("   • Keep using traditional classpath deployment");
        System.out.println("   • Avoid module path until conflicts resolved");
        System.out.println("   • Use --illegal-access=permit for compatibility");
        
        System.out.println("\n4. Fat JAR/Uber JAR:");
        System.out.println("   • Merge all dependencies into single JAR");
        System.out.println("   • Eliminates version conflicts through merging");
        System.out.println("   • May cause resource file conflicts");
        
        System.out.println("\n5. Module Patches (Emergency):");
        System.out.println("   java --patch-module commons.lang3=commons-lang3-alt.jar \\");
        System.out.println("        --module-path mods \\");
        System.out.println("        --module com.myapp");
        System.out.println("   Note: Not recommended for production");
        
        showMigrationStrategy();
    }
    
    private static void showMigrationStrategy() {
        System.out.println("\n=== Migration Strategy ===");
        
        System.out.println("Phase 1: Analysis");
        System.out.println("  • Audit all dependencies for version conflicts");
        System.out.println("  • Use dependency convergence rules");
        System.out.println("  • Document required versions and reasons");
        
        System.out.println("\nPhase 2: Consolidation");
        System.out.println("  • Upgrade/downgrade to single versions");
        System.out.println("  • Test compatibility across entire application");
        System.out.println("  • Use BOM (Bill of Materials) for related libraries");
        
        System.out.println("\nPhase 3: Validation");
        System.out.println("  • Test with module path deployment");
        System.out.println("  • Verify no duplicate modules");
        System.out.println("  • Check for runtime compatibility issues");
        
        System.out.println("\nPhase 4: Monitoring");
        System.out.println("  • Set up CI/CD checks for version conflicts");
        System.out.println("  • Regular dependency updates and testing");
        System.out.println("  • Monitor for new transitive dependency conflicts");
        
        System.out.println("\nBest Practices:");
        System.out.println("  • Use dependency management from start of project");
        System.out.println("  • Regular dependency updates and conflict resolution");
        System.out.println("  • Test both classpath and module path deployments");
        System.out.println("  • Document version choices and compatibility requirements");
        System.out.println("  • Use tools like Dependabot for automated updates");
        System.out.println("  • Consider library compatibility matrices");
        
        System.out.println("\nLong-term Solutions:");
        System.out.println("  • Library ecosystem standardization");
        System.out.println("  • Better semantic versioning practices");
        System.out.println("  • Module system tooling improvements");
        System.out.println("  • Framework-specific dependency management");
    }
}