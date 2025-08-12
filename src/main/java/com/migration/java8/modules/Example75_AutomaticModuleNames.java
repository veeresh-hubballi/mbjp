package com.migration.java8.modules;

import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.jar.Attributes;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: JAR files have simple names based on filename
 * JDK 11 BEHAVIOR: JARs on module path become automatic modules with derived names
 * 
 * ERROR TYPE: ModuleNotFoundException
 * ERROR MESSAGE: Module X not found, required by Y
 * 
 * MIGRATION FIX: Understand automatic module naming rules, use Automatic-Module-Name manifest entry
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example75_AutomaticModuleNames {
    
    public static void main(String[] args) {
        explainAutomaticModules();
        demonstrateNamingRules();
        showManifestControl();
        analyzeCommonLibraries();
    }
    
    private static void explainAutomaticModules() {
        System.out.println("=== Automatic Modules Explanation ===");
        
        System.out.println("What are automatic modules?");
        System.out.println("  • JAR files placed on module path without module-info.class");
        System.out.println("  • JVM automatically creates module descriptor");
        System.out.println("  • Module name derived from JAR filename or manifest");
        System.out.println("  • Can read all other modules on module path and classpath");
        
        System.out.println("\nAutomatic vs Named Modules:");
        System.out.printf("%-20s %-25s %-25s%n", "Aspect", "Named Module", "Automatic Module");
        System.out.println("─".repeat(70));
        System.out.printf("%-20s %-25s %-25s%n", "module-info.class", "Required", "Not present");
        System.out.printf("%-20s %-25s %-25s%n", "Module name", "Explicit", "Derived from JAR");
        System.out.printf("%-20s %-25s %-25s%n", "Dependencies", "Explicit requires", "Reads all modules");
        System.out.printf("%-20s %-25s %-25s%n", "Exports", "Explicit", "All packages");
        System.out.printf("%-20s %-25s %-25s%n", "Encapsulation", "Strong", "Limited");
        
        System.out.println("\nBenefits:");
        System.out.println("  ✓ Easy migration path for existing JARs");
        System.out.println("  ✓ No code changes required");
        System.out.println("  ✓ Automatic dependency resolution");
        
        System.out.println("\nLimitations:");
        System.out.println("  ✗ Weaker encapsulation than named modules");
        System.out.println("  ✗ Cannot control exports precisely");
        System.out.println("  ✗ Name derivation can be unpredictable");
    }
    
    private static void demonstrateNamingRules() {
        System.out.println("\n=== Automatic Module Naming Rules ===");
        
        System.out.println("Module name derivation priority:");
        System.out.println("  1. Automatic-Module-Name from MANIFEST.MF");
        System.out.println("  2. Derived from JAR filename");
        
        System.out.println("\nFilename-based naming rules:");
        String[][] examples = {
            {"spring-core-5.3.0.jar", "spring.core"},
            {"commons-lang3-3.12.0.jar", "commons.lang3"},
            {"jackson-databind-2.12.0.jar", "jackson.databind"},
            {"slf4j-api-1.7.30.jar", "slf4j.api"},
            {"my-app-utils-1.0-SNAPSHOT.jar", "my.app.utils"},
            {"lib_with_underscores_2.0.jar", "lib.with.underscores"},
            {"app@special#chars$1.0.jar", "app.special.chars"},
            {"UPPERCASE-Library-3.0.jar", "uppercase.library"}
        };
        
        System.out.printf("%-35s %-25s%n", "JAR Filename", "Automatic Module Name");
        System.out.println("─".repeat(60));
        
        for (String[] example : examples) {
            String jarName = example[0];
            String expectedModuleName = example[1];
            String derivedName = deriveModuleName(jarName);
            
            System.out.printf("%-35s %-25s", jarName, derivedName);
            if (!derivedName.equals(expectedModuleName)) {
                System.out.print(" (expected: " + expectedModuleName + ")");
            }
            System.out.println();
        }
        
        System.out.println("\nNaming transformation rules:");
        System.out.println("  • Remove file extension (.jar)");
        System.out.println("  • Remove version numbers (digits, dots after non-letter)");
        System.out.println("  • Replace non-alphanumeric chars with dots");
        System.out.println("  • Remove consecutive dots");
        System.out.println("  • Remove leading/trailing dots");
        System.out.println("  • Convert to lowercase");
    }
    
    private static String deriveModuleName(String jarFileName) {
        // Simplified implementation of module name derivation
        String name = jarFileName;
        
        // Remove .jar extension
        if (name.endsWith(".jar")) {
            name = name.substring(0, name.length() - 4);
        }
        
        // Remove version numbers (simplified pattern)
        name = name.replaceAll("-\\d+(\\.\\d+)*(-SNAPSHOT)?$", "");
        name = name.replaceAll("_\\d+(\\.\\d+)*$", "");
        
        // Replace non-alphanumeric with dots
        name = name.replaceAll("[^a-zA-Z0-9]", ".");
        
        // Remove consecutive dots
        name = name.replaceAll("\\.+", ".");
        
        // Remove leading/trailing dots
        name = name.replaceAll("^\\.|\\.$", "");
        
        // Convert to lowercase
        name = name.toLowerCase();
        
        return name;
    }
    
    private static void showManifestControl() {
        System.out.println("\n=== Manifest-Based Module Name Control ===");
        
        System.out.println("Using Automatic-Module-Name in MANIFEST.MF:");
        System.out.println("```");
        System.out.println("Manifest-Version: 1.0");
        System.out.println("Automatic-Module-Name: com.mycompany.mylib");
        System.out.println("```");
        
        System.out.println("\nBenefits of explicit naming:");
        System.out.println("  ✓ Predictable module names");
        System.out.println("  ✓ Follow reverse domain naming convention");
        System.out.println("  ✓ Avoid conflicts with derived names");
        System.out.println("  ✓ Better for library authors");
        
        System.out.println("\nMaven configuration:");
        System.out.println("```xml");
        System.out.println("<plugin>");
        System.out.println("    <groupId>org.apache.maven.plugins</groupId>");
        System.out.println("    <artifactId>maven-jar-plugin</artifactId>");
        System.out.println("    <configuration>");
        System.out.println("        <archive>");
        System.out.println("            <manifestEntries>");
        System.out.println("                <Automatic-Module-Name>com.mycompany.mylib</Automatic-Module-Name>");
        System.out.println("            </manifestEntries>");
        System.out.println("        </archive>");
        System.out.println("    </configuration>");
        System.out.println("</plugin>");
        System.out.println("```");
        
        System.out.println("\nGradle configuration:");
        System.out.println("```gradle");
        System.out.println("jar {");
        System.out.println("    manifest {");
        System.out.println("        attributes(");
        System.out.println("            'Automatic-Module-Name': 'com.mycompany.mylib'");
        System.out.println("        )");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
        
        // Try to demonstrate manifest reading
        demonstrateManifestReading();
    }
    
    private static void demonstrateManifestReading() {
        System.out.println("\n=== Manifest Reading Example ===");
        
        try {
            // Try to read manifest from current JAR (if running from JAR)
            String classPath = System.getProperty("java.class.path");
            String[] pathEntries = classPath.split(System.getProperty("path.separator"));
            
            System.out.println("Checking manifests in classpath entries:");
            
            for (String entry : pathEntries) {
                if (entry.endsWith(".jar")) {
                    analyzeJarManifest(entry);
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error reading manifests: " + e.getMessage());
        }
    }
    
    private static void analyzeJarManifest(String jarPath) {
        try (JarFile jarFile = new JarFile(jarPath)) {
            Manifest manifest = jarFile.getManifest();
            
            String jarName = jarPath.substring(jarPath.lastIndexOf('/') + 1);
            System.out.println("\nJAR: " + jarName);
            
            if (manifest != null) {
                Attributes mainAttributes = manifest.getMainAttributes();
                String automaticModuleName = mainAttributes.getValue("Automatic-Module-Name");
                
                if (automaticModuleName != null) {
                    System.out.println("  Automatic-Module-Name: " + automaticModuleName);
                } else {
                    String derivedName = deriveModuleName(jarName);
                    System.out.println("  Derived module name: " + derivedName);
                }
                
                // Show other relevant manifest entries
                String implementationTitle = mainAttributes.getValue("Implementation-Title");
                String implementationVersion = mainAttributes.getValue("Implementation-Version");
                
                if (implementationTitle != null) {
                    System.out.println("  Implementation-Title: " + implementationTitle);
                }
                if (implementationVersion != null) {
                    System.out.println("  Implementation-Version: " + implementationVersion);
                }
            } else {
                System.out.println("  No manifest found");
                String derivedName = deriveModuleName(jarName);
                System.out.println("  Derived module name: " + derivedName);
            }
            
        } catch (Exception e) {
            System.out.println("  Error reading JAR: " + e.getMessage());
        }
    }
    
    private static void analyzeCommonLibraries() {
        System.out.println("\n=== Common Libraries Analysis ===");
        
        System.out.println("Popular libraries and their automatic module names:");
        
        String[][] libraries = {
            {"Apache Commons Lang", "commons-lang3-3.12.0.jar", "org.apache.commons.lang3"},
            {"Google Guava", "guava-30.1-jre.jar", "com.google.common"},
            {"Jackson Core", "jackson-core-2.12.0.jar", "com.fasterxml.jackson.core"},
            {"SLF4J API", "slf4j-api-1.7.30.jar", "org.slf4j"},
            {"JUnit 4", "junit-4.13.2.jar", "junit"},
            {"Spring Core", "spring-core-5.3.0.jar", "spring.core"},
            {"Hibernate Core", "hibernate-core-5.4.0.Final.jar", "org.hibernate.orm.core"},
            {"Log4j Core", "log4j-core-2.14.0.jar", "org.apache.logging.log4j.core"}
        };
        
        System.out.printf("%-20s %-30s %-35s%n", "Library", "JAR Name", "Module Name");
        System.out.println("─".repeat(85));
        
        for (String[] lib : libraries) {
            System.out.printf("%-20s %-30s %-35s%n", lib[0], lib[1], lib[2]);
        }
        
        System.out.println("\nNotes:");
        System.out.println("  • Names shown are typical but may vary by version");
        System.out.println("  • Some libraries now provide explicit Automatic-Module-Name");
        System.out.println("  • Check actual JAR manifest for definitive name");
        System.out.println("  • Module names are case-sensitive");
        
        showMigrationConsiderations();
    }
    
    private static void showMigrationConsiderations() {
        System.out.println("\n=== Migration Considerations ===");
        
        System.out.println("When migrating to module path:");
        
        System.out.println("\n1. Dependency Declaration:");
        System.out.println("   // In module-info.java");
        System.out.println("   requires commons.lang3;  // Not commons-lang3-3.12.0");
        System.out.println("   requires slf4j.api;      // Not slf4j-api-1.7.30");
        
        System.out.println("\n2. Version Conflicts:");
        System.out.println("   • Multiple versions of same library on module path will conflict");
        System.out.println("   • Module system sees commons.lang3 twice, not different versions");
        System.out.println("   • Solution: Use only one version per module path");
        
        System.out.println("\n3. Testing Strategy:");
        System.out.println("   • Test with actual library versions you use");
        System.out.println("   • Verify automatic module names don't change between versions");
        System.out.println("   • Use jdeps to analyze module dependencies");
        
        System.out.println("\n4. Build Tool Integration:");
        System.out.println("   • Maven: Use maven-compiler-plugin with module path");
        System.out.println("   • Gradle: Use java-library plugin with module support");
        System.out.println("   • IDE: Configure module path in project settings");
        
        System.out.println("\n5. Best Practices:");
        System.out.println("   • Library authors should provide Automatic-Module-Name");
        System.out.println("   • Application developers should verify module names");
        System.out.println("   • Use stable, predictable module names");
        System.out.println("   • Document module dependencies clearly");
        System.out.println("   • Test both classpath and module path scenarios");
        
        System.out.println("\nChecking tools:");
        System.out.println("  jdeps --list-deps myapp.jar");
        System.out.println("  jdeps --module-path libs --check myapp.jar");
        System.out.println("  jar --describe-module --file=library.jar");
    }
}