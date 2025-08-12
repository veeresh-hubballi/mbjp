package com.migration.java8.reflection;

import java.net.URL;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: Package sealing less strictly enforced
 * JDK 11 BEHAVIOR: Module system enforces package boundaries more strictly
 * 
 * ERROR TYPE: SecurityException
 * ERROR MESSAGE: Package sealing violation or split package not allowed
 * 
 * MIGRATION FIX: Restructure packages to avoid conflicts or use proper module declarations
 * EFFORT LEVEL: Complex
 */
public class Example38_PackageSealingViolations {
    
    public static void main(String[] args) {
        testPackageInfo();
        testPackageSealing();
        testSplitPackages();
        testPackageAccess();
    }
    
    private static void testPackageInfo() {
        System.out.println("=== Package Information ===");
        
        Package currentPackage = Example38_PackageSealingViolations.class.getPackage();
        if (currentPackage != null) {
            System.out.println("Current package: " + currentPackage.getName());
            System.out.println("Implementation title: " + currentPackage.getImplementationTitle());
            System.out.println("Implementation version: " + currentPackage.getImplementationVersion());
            System.out.println("Implementation vendor: " + currentPackage.getImplementationVendor());
            System.out.println("Specification title: " + currentPackage.getSpecificationTitle());
            System.out.println("Specification version: " + currentPackage.getSpecificationVersion());
            System.out.println("Specification vendor: " + currentPackage.getSpecificationVendor());
            System.out.println("Is sealed: " + currentPackage.isSealed());
            
            if (currentPackage.isSealed()) {
                System.out.println("Package is sealed - no additional classes can be added");
            }
        } else {
            System.out.println("Package information not available");
        }
    }
    
    private static void testPackageSealing() {
        System.out.println("\n=== Package Sealing Tests ===");
        
        // Test various JDK packages
        String[] packageNames = {
            "java.lang",
            "java.util",
            "java.io",
            "java.security",
            "javax.crypto",
            "sun.misc",
            "com.migration.java8.reflection"
        };
        
        for (String packageName : packageNames) {
            try {
                Package pkg = Package.getPackage(packageName);
                if (pkg != null) {
                    System.out.println("Package: " + packageName);
                    System.out.println("  Sealed: " + pkg.isSealed());
                    
                    // Check if sealed against specific URL
                    try {
                        URL codeSource = Example38_PackageSealingViolations.class
                            .getProtectionDomain().getCodeSource().getLocation();
                        boolean sealedAgainstURL = pkg.isSealed(codeSource);
                        System.out.println("  Sealed against current URL: " + sealedAgainstURL);
                    } catch (Exception e) {
                        System.out.println("  Could not check URL sealing: " + e.getMessage());
                    }
                    
                } else {
                    System.out.println("Package not found: " + packageName);
                }
            } catch (Exception e) {
                System.out.println("Error checking package " + packageName + ": " + e.getMessage());
            }
        }
    }
    
    private static void testSplitPackages() {
        System.out.println("\n=== Split Package Detection ===");
        
        // Get all packages
        Package[] allPackages = Package.getPackages();
        System.out.println("Total packages loaded: " + allPackages.length);
        
        // Look for potential split packages (same name from different sources)
        java.util.Map<String, java.util.List<Package>> packageMap = new java.util.HashMap<>();
        
        for (Package pkg : allPackages) {
            String name = pkg.getName();
            packageMap.computeIfAbsent(name, k -> new java.util.ArrayList<>()).add(pkg);
        }
        
        System.out.println("Checking for split packages...");
        boolean foundSplitPackages = false;
        
        for (java.util.Map.Entry<String, java.util.List<Package>> entry : packageMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                foundSplitPackages = true;
                System.out.println("Potential split package: " + entry.getKey());
                for (Package pkg : entry.getValue()) {
                    System.out.println("  " + pkg.toString());
                }
            }
        }
        
        if (!foundSplitPackages) {
            System.out.println("No split packages detected");
        }
        
        // Check specific packages known to cause issues
        String[] problematicPackages = {
            "javax.annotation",
            "javax.xml.bind",
            "javax.xml.ws",
            "javax.activation"
        };
        
        System.out.println("\nChecking problematic packages:");
        for (String pkgName : problematicPackages) {
            Package pkg = Package.getPackage(pkgName);
            if (pkg != null) {
                System.out.println("Found: " + pkgName + " - " + pkg.getImplementationVendor());
            } else {
                System.out.println("Not found: " + pkgName);
            }
        }
    }
    
    private static void testPackageAccess() {
        System.out.println("\n=== Package Access Control ===");
        
        // Test creating classes in different packages (conceptually)
        try {
            // Get security manager (if any)
            SecurityManager sm = System.getSecurityManager();
            if (sm != null) {
                System.out.println("Security manager present: " + sm.getClass().getName());
                
                // Test package access
                try {
                    sm.checkPackageAccess("java.lang");
                    System.out.println("✓ Can access java.lang package");
                } catch (SecurityException e) {
                    System.out.println("✗ Cannot access java.lang package: " + e.getMessage());
                }
                
                try {
                    sm.checkPackageAccess("sun.misc");
                    System.out.println("✓ Can access sun.misc package");
                } catch (SecurityException e) {
                    System.out.println("✗ Cannot access sun.misc package: " + e.getMessage());
                }
                
                // Test package definition
                try {
                    sm.checkPackageDefinition("com.test.newpackage");
                    System.out.println("✓ Can define new package");
                } catch (SecurityException e) {
                    System.out.println("✗ Cannot define new package: " + e.getMessage());
                }
                
            } else {
                System.out.println("No security manager installed");
            }
            
        } catch (Exception e) {
            System.out.println("Package access test failed: " + e.getMessage());
        }
        
        // Test class loading across package boundaries
        System.out.println("\nTesting cross-package class loading:");
        
        ClassLoader currentClassLoader = Example38_PackageSealingViolations.class.getClassLoader();
        System.out.println("Current class loader: " + currentClassLoader);
        
        try {
            // Try to load a class from a different package
            Class<?> stringClass = currentClassLoader.loadClass("java.lang.String");
            System.out.println("✓ Loaded String class from java.lang package");
            
            Package stringPackage = stringClass.getPackage();
            if (stringPackage != null) {
                System.out.println("String package sealed: " + stringPackage.isSealed());
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("✗ Could not load String class: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Error loading String class: " + e.getMessage());
        }
    }
}