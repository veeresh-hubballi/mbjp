package com.migration.java8.modules;

import java.io.InputStream;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;

/**
 * BREAKING CHANGE TYPE: ModuleSystemError
 * 
 * JAVA 8 BEHAVIOR: Same package can exist in multiple JARs without issues
 * JDK 11 BEHAVIOR: Split packages between modules cause module resolution failures
 * 
 * ERROR TYPE: LayerInstantiationException, FindException
 * ERROR MESSAGE: Package X in both module Y and module Z
 * 
 * MIGRATION FIX: Reorganize packages, use module patches, or stay on classpath
 * EFFORT LEVEL: Complex
 */
public class Example74_SplitPackageIssues {
    
    public static void main(String[] args) {
        demonstrateSplitPackageConcept();
        identifyCommonSplitPackages();
        showDetectionMethods();
        demonstrateWorkarounds();
    }
    
    private static void demonstrateSplitPackageConcept() {
        System.out.println("=== Split Package Concept ===");
        
        System.out.println("What is a split package?");
        System.out.println("  A package that exists in multiple modules or JARs");
        System.out.println("  Example: com.example.util in both:");
        System.out.println("    - myapp-core.jar");
        System.out.println("    - myapp-utils.jar");
        
        System.out.println("\nWhy are split packages problematic?");
        System.out.println("  • Module system requires unique package ownership");
        System.out.println("  • Prevents reliable dependency resolution");
        System.out.println("  • Causes ambiguity in class loading");
        System.out.println("  • Breaks encapsulation guarantees");
        
        System.out.println("\nJava 8 vs JDK 11 behavior:");
        System.out.println("  Java 8: Split packages work (first-found wins)");
        System.out.println("  JDK 11 Classpath: Still works (compatibility mode)");
        System.out.println("  JDK 11 Module Path: Fails with error");
        
        analyzePotentialSplitPackages();
    }
    
    private static void analyzePotentialSplitPackages() {
        System.out.println("\n=== Current Environment Analysis ===");
        
        // Get the current package and analyze its presence
        Package currentPackage = Example74_SplitPackageIssues.class.getPackage();
        if (currentPackage != null) {
            System.out.println("Current package: " + currentPackage.getName());
            
            // Try to find all resources with the same package structure
            String packagePath = currentPackage.getName().replace('.', '/');
            analyzePackageDistribution(packagePath);
        }
        
        // Check some common packages that might be split
        String[] commonPackages = {
            "org/apache/commons",
            "com/google/common", 
            "org/springframework",
            "javax/xml"
        };
        
        for (String pkg : commonPackages) {
            analyzePackageDistribution(pkg);
        }
    }
    
    private static void analyzePackageDistribution(String packagePath) {
        System.out.println("\nAnalyzing package: " + packagePath.replace('/', '.'));
        
        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            if (classLoader == null) {
                classLoader = ClassLoader.getSystemClassLoader();
            }
            
            Enumeration<URL> resources = classLoader.getResources(packagePath);
            
            if (resources != null) {
                java.util.List<URL> urlList = Collections.list(resources);
                System.out.println("  Found in " + urlList.size() + " location(s):");
                
                for (URL url : urlList) {
                    System.out.println("    " + url);
                    analyzeResourceLocation(url);
                }
                
                if (urlList.size() > 1) {
                    System.out.println("  ⚠ WARNING: Potential split package detected!");
                    System.out.println("    This package exists in multiple locations");
                    System.out.println("    May cause issues when using module path");
                }
            } else {
                System.out.println("  Not found on classpath");
            }
            
        } catch (Exception e) {
            System.out.println("  Error analyzing package: " + e.getMessage());
        }
    }
    
    private static void analyzeResourceLocation(URL url) {
        String urlString = url.toString();
        
        if (urlString.startsWith("jar:file:")) {
            // Extract JAR file name
            String jarPath = urlString.substring(9); // Remove "jar:file:"
            int exclamationIndex = jarPath.indexOf('!');
            if (exclamationIndex != -1) {
                jarPath = jarPath.substring(0, exclamationIndex);
            }
            
            // Get just the JAR filename
            String jarName = jarPath.substring(jarPath.lastIndexOf('/') + 1);
            System.out.println("      JAR: " + jarName);
        } else if (urlString.startsWith("file:")) {
            System.out.println("      Directory: " + urlString.substring(5));
        } else if (urlString.startsWith("jrt:")) {
            System.out.println("      JDK Module: " + urlString);
        } else {
            System.out.println("      Other: " + urlString);
        }
    }
    
    private static void identifyCommonSplitPackages() {
        System.out.println("\n=== Common Split Package Scenarios ===");
        
        System.out.println("1. XML Processing (javax.xml):");
        System.out.println("   • JDK provides javax.xml.* packages");
        System.out.println("   • External libraries also provide javax.xml.* packages");
        System.out.println("   • Common with older XML processing libraries");
        
        System.out.println("\n2. Apache Commons:");
        System.out.println("   • commons-lang and commons-lang3 both provide org.apache.commons");
        System.out.println("   • Different versions of same library");
        System.out.println("   • Solution: Use only one version or rename packages");
        
        System.out.println("\n3. Spring Framework:");
        System.out.println("   • Multiple Spring JARs provide org.springframework.* packages");
        System.out.println("   • Designed to work together but creates split packages");
        System.out.println("   • Solution: Use Spring's BOM or aggregate modules");
        
        System.out.println("\n4. Logging Frameworks:");
        System.out.println("   • slf4j-api and slf4j-impl both provide org.slf4j");
        System.out.println("   • log4j and log4j-core split org.apache.log4j");
        System.out.println("   • Solution: Careful dependency management");
        
        System.out.println("\n5. Test Frameworks:");
        System.out.println("   • junit and junit-vintage split junit.* packages");
        System.out.println("   • TestNG and JUnit together may cause issues");
        System.out.println("   • Solution: Separate test module path configuration");
        
        demonstrateSpecificSplitPackage();
    }
    
    private static void demonstrateSpecificSplitPackage() {
        System.out.println("\n=== javax.xml Split Package Example ===");
        
        // Check for javax.xml package
        analyzeJavaxXmlPackage();
    }
    
    private static void analyzeJavaxXmlPackage() {
        try {
            // Try to load a javax.xml class
            Class<?> xmlClass = Class.forName("javax.xml.parsers.DocumentBuilderFactory");
            ClassLoader loader = xmlClass.getClassLoader();
            
            System.out.println("javax.xml.parsers.DocumentBuilderFactory:");
            System.out.println("  Loaded by: " + (loader != null ? loader.getClass().getSimpleName() : "Bootstrap"));
            
            // Check for module information
            try {
                Object module = xmlClass.getClass().getMethod("getModule").invoke(xmlClass);
                if (module != null) {
                    String moduleName = (String) module.getClass().getMethod("getName").invoke(module);
                    System.out.println("  Module: " + moduleName);
                }
            } catch (Exception e) {
                System.out.println("  Module info not available");
            }
            
            // Look for the package in multiple locations
            String packagePath = "javax/xml/parsers";
            Enumeration<URL> resources = ClassLoader.getSystemClassLoader().getResources(packagePath);
            
            java.util.List<URL> urlList = Collections.list(resources);
            System.out.println("  Package found in " + urlList.size() + " locations:");
            
            for (URL url : urlList) {
                System.out.println("    " + url);
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("javax.xml classes not available");
        } catch (Exception e) {
            System.out.println("Error analyzing javax.xml: " + e.getMessage());
        }
    }
    
    private static void showDetectionMethods() {
        System.out.println("\n=== Split Package Detection Methods ===");
        
        System.out.println("1. Static Analysis Tools:");
        System.out.println("   jdeps --list-deps myapp.jar");
        System.out.println("   jdeps --module-path mods --list-reduced-deps myapp.jar");
        System.out.println("   Custom scripts to analyze JAR contents");
        
        System.out.println("\n2. Runtime Detection:");
        System.out.println("   • ClassLoader.getResources() for package paths");
        System.out.println("   • Module layer analysis");
        System.out.println("   • Exception monitoring during module resolution");
        
        System.out.println("\n3. Build-time Detection:");
        System.out.println("   • Maven/Gradle plugins");
        System.out.println("   • CI/CD pipeline checks");
        System.out.println("   • Dependency convergence analysis");
        
        showDetectionScript();
    }
    
    private static void showDetectionScript() {
        System.out.println("\n=== Detection Script Example ===");
        
        System.out.println("Java code to detect split packages:");
        System.out.println("```java");
        System.out.println("public static void detectSplitPackages(String... packageNames) {");
        System.out.println("    ClassLoader loader = ClassLoader.getSystemClassLoader();");
        System.out.println("    ");
        System.out.println("    for (String packageName : packageNames) {");
        System.out.println("        String path = packageName.replace('.', '/');");
        System.out.println("        try {");
        System.out.println("            Enumeration<URL> resources = loader.getResources(path);");
        System.out.println("            List<URL> urls = Collections.list(resources);");
        System.out.println("            ");
        System.out.println("            if (urls.size() > 1) {");
        System.out.println("                System.out.println(\"Split package: \" + packageName);");
        System.out.println("                urls.forEach(url -> System.out.println(\"  \" + url));");
        System.out.println("            }");
        System.out.println("        } catch (IOException e) {");
        System.out.println("            System.err.println(\"Error checking \" + packageName + \": \" + e);");
        System.out.println("        }");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nBash script for JAR analysis:");
        System.out.println("```bash");
        System.out.println("#!/bin/bash");
        System.out.println("# Find split packages across JARs");
        System.out.println("find . -name '*.jar' -exec jar tf {} \\; | \\");
        System.out.println("  grep -E '\\.(class|properties)$' | \\");
        System.out.println("  sed 's|/[^/]*$||' | \\");
        System.out.println("  sort | uniq -c | \\");
        System.out.println("  awk '$1 > 1 { print $2 \" (\" $1 \" locations)\" }'");
        System.out.println("```");
    }
    
    private static void demonstrateWorkarounds() {
        System.out.println("\n=== Split Package Workarounds ===");
        
        System.out.println("1. Package Reorganization (Preferred):");
        System.out.println("   • Move classes to unique packages");
        System.out.println("   • Example: com.myapp.util → com.myapp.core.util");
        System.out.println("   • Requires code changes but cleanest solution");
        
        System.out.println("\n2. Dependency Exclusion:");
        System.out.println("   • Exclude conflicting transitive dependencies");
        System.out.println("   • Use only one version of conflicting libraries");
        System.out.println("   • Example: Exclude commons-lang when using commons-lang3");
        
        System.out.println("\n3. Module Patching:");
        System.out.println("   • Use --patch-module to merge split packages");
        System.out.println("   • Example: --patch-module java.xml=external-xml.jar");
        System.out.println("   • Temporary solution, not recommended for production");
        
        System.out.println("\n4. Stay on Classpath:");
        System.out.println("   • Continue using traditional classpath");
        System.out.println("   • Forgo module system benefits");
        System.out.println("   • Works but misses encapsulation advantages");
        
        System.out.println("\n5. Fat JAR/Uber JAR:");
        System.out.println("   • Merge all dependencies into single JAR");
        System.out.println("   • Eliminate split packages through merging");
        System.out.println("   • May cause resource conflicts");
        
        showWorkaroundExamples();
    }
    
    private static void showWorkaroundExamples() {
        System.out.println("\n=== Workaround Examples ===");
        
        System.out.println("Maven Dependency Exclusion:");
        System.out.println("```xml");
        System.out.println("<dependency>");
        System.out.println("    <groupId>org.springframework</groupId>");
        System.out.println("    <artifactId>spring-core</artifactId>");
        System.out.println("    <version>5.3.0</version>");
        System.out.println("    <exclusions>");
        System.out.println("        <exclusion>");
        System.out.println("            <groupId>commons-logging</groupId>");
        System.out.println("            <artifactId>commons-logging</artifactId>");
        System.out.println("        </exclusion>");
        System.out.println("    </exclusions>");
        System.out.println("</dependency>");
        System.out.println("```");
        
        System.out.println("\nModule Patching Example:");
        System.out.println("```bash");
        System.out.println("java --module-path mods \\");
        System.out.println("     --patch-module java.xml=external-xml-impl.jar \\");
        System.out.println("     --module com.myapp/com.myapp.Main");
        System.out.println("```");
        
        System.out.println("\nGradle Fat JAR Configuration:");
        System.out.println("```gradle");
        System.out.println("jar {");
        System.out.println("    from {");
        System.out.println("        configurations.runtimeClasspath.collect {");
        System.out.println("            it.isDirectory() ? it : zipTree(it)");
        System.out.println("        }");
        System.out.println("    }");
        System.out.println("    duplicatesStrategy = DuplicatesStrategy.EXCLUDE");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nPackage Refactoring Strategy:");
        System.out.println("```java");
        System.out.println("// Before (split package):");
        System.out.println("// myapp-core.jar: com.myapp.util.StringUtils");
        System.out.println("// myapp-web.jar:  com.myapp.util.WebUtils");
        System.out.println("");
        System.out.println("// After (unique packages):");
        System.out.println("// myapp-core.jar: com.myapp.core.util.StringUtils");
        System.out.println("// myapp-web.jar:  com.myapp.web.util.WebUtils");
        System.out.println("```");
        
        System.out.println("\nBest Practices:");
        System.out.println("  • Plan package structure during design phase");
        System.out.println("  • Use dependency analysis tools early");
        System.out.println("  • Test with module path during development");
        System.out.println("  • Consider library upgrade paths");
        System.out.println("  • Document split package decisions");
        System.out.println("  • Monitor for new split packages in CI/CD");
    }
}