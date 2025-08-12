package com.migration.java8.security;

import java.io.FilePermission;
import java.security.Permission;
import java.util.PropertyPermission;

/**
 * BREAKING CHANGE TYPE: Deprecation
 * 
 * JAVA 8 BEHAVIOR: SecurityManager actively used and supported
 * JDK 11 BEHAVIOR: SecurityManager deprecated for removal, warnings generated
 * 
 * ERROR TYPE: DeprecationWarning
 * ERROR MESSAGE: WARNING: SecurityManager is deprecated and will be removed in a future release
 * 
 * MIGRATION FIX: Plan migration away from SecurityManager, use alternative security measures
 * EFFORT LEVEL: Complex
 */
public class Example49_SecurityManagerDeprecation {
    
    public static void main(String[] args) {
        testSecurityManagerStatus();
        testSecurityManagerInstallation();
        testPermissionChecks();
        demonstrateAlternatives();
    }
    
    private static void testSecurityManagerStatus() {
        System.out.println("=== Security Manager Status ===");
        
        SecurityManager sm = System.getSecurityManager();
        if (sm != null) {
            System.out.println("✓ Security Manager is installed");
            System.out.println("  Type: " + sm.getClass().getName());
            System.out.println("  String representation: " + sm.toString());
        } else {
            System.out.println("✗ No Security Manager installed");
            System.out.println("  This is the default state in most JVM configurations");
        }
        
        // Check if security manager can be installed
        try {
            SecurityManager testSM = new SecurityManager();
            System.out.println("✓ SecurityManager class is available");
            System.out.println("  Class: " + testSM.getClass().getName());
            
            // Note: In JDK 17+, this will generate warnings
            System.out.println("  ⚠ Note: SecurityManager is deprecated for removal");
            
        } catch (Exception e) {
            System.out.println("✗ SecurityManager not available: " + e.getMessage());
        }
    }
    
    private static void testSecurityManagerInstallation() {
        System.out.println("\n=== Security Manager Installation Test ===");
        
        SecurityManager originalSM = System.getSecurityManager();
        
        try {
            // Create a custom security manager
            CustomSecurityManager customSM = new CustomSecurityManager();
            
            System.out.println("Installing custom SecurityManager...");
            System.setSecurityManager(customSM);
            
            SecurityManager currentSM = System.getSecurityManager();
            if (currentSM == customSM) {
                System.out.println("✓ Custom SecurityManager installed successfully");
                System.out.println("  Type: " + currentSM.getClass().getSimpleName());
                
                // Test some operations
                testSecuredOperations(currentSM);
                
            } else {
                System.out.println("✗ SecurityManager installation failed");
            }
            
        } catch (SecurityException e) {
            System.out.println("✗ Cannot install SecurityManager: " + e.getMessage());
            System.out.println("  A SecurityManager may already be preventing this operation");
            
        } catch (Exception e) {
            System.out.println("✗ SecurityManager installation error: " + e.getMessage());
            
        } finally {
            // Restore original security manager
            try {
                System.setSecurityManager(originalSM);
                System.out.println("Original SecurityManager restored");
            } catch (Exception e) {
                System.out.println("Could not restore original SecurityManager: " + e.getMessage());
            }
        }
    }
    
    private static void testSecuredOperations(SecurityManager sm) {
        System.out.println("\nTesting secured operations:");
        
        // Test file access
        try {
            sm.checkRead("/etc/passwd");
            System.out.println("  ✓ File read permission granted");
        } catch (SecurityException e) {
            System.out.println("  ✗ File read permission denied: " + e.getMessage());
        }
        
        // Test system property access
        try {
            sm.checkPropertyAccess("java.home");
            System.out.println("  ✓ System property access granted");
        } catch (SecurityException e) {
            System.out.println("  ✗ System property access denied: " + e.getMessage());
        }
        
        // Test thread creation
        try {
            sm.checkAccess(Thread.currentThread());
            System.out.println("  ✓ Thread access granted");
        } catch (SecurityException e) {
            System.out.println("  ✗ Thread access denied: " + e.getMessage());
        }
        
        // Test exit permission
        try {
            sm.checkExit(0);
            System.out.println("  ✓ Exit permission granted");
        } catch (SecurityException e) {
            System.out.println("  ✗ Exit permission denied: " + e.getMessage());
        }
    }
    
    private static void testPermissionChecks() {
        System.out.println("\n=== Permission Check Examples ===");
        
        // Even without a SecurityManager, we can test Permission objects
        Permission[] permissions = {
            new FilePermission("/tmp/*", "read,write"),
            new PropertyPermission("user.home", "read"),
            new RuntimePermission("exitVM"),
            new RuntimePermission("createClassLoader")
        };
        
        for (Permission permission : permissions) {
            System.out.println("Permission: " + permission.getClass().getSimpleName());
            System.out.println("  Name: " + permission.getName());
            System.out.println("  Actions: " + permission.getActions());
            System.out.println("  String: " + permission.toString());
            
            // Test permission implies
            if (permission instanceof FilePermission) {
                FilePermission fp = (FilePermission) permission;
                FilePermission specific = new FilePermission("/tmp/test.txt", "read");
                System.out.println("  Implies /tmp/test.txt read: " + fp.implies(specific));
            }
            System.out.println();
        }
    }
    
    private static void demonstrateAlternatives() {
        System.out.println("=== SecurityManager Alternatives ===");
        
        System.out.println("1. Container-based Security:");
        System.out.println("   - Use Docker containers with limited privileges");
        System.out.println("   - Implement security at the container orchestration level");
        
        System.out.println("\n2. Operating System Security:");
        System.out.println("   - Use OS-level user permissions and file system ACLs");
        System.out.println("   - Run applications with minimal required privileges");
        
        System.out.println("\n3. Application-level Security:");
        System.out.println("   - Implement custom authorization frameworks");
        System.out.println("   - Use libraries like Spring Security");
        
        System.out.println("\n4. JVM Arguments:");
        System.out.println("   - Use --illegal-access=deny for module access control");
        System.out.println("   - Use system properties to control application behavior");
        
        System.out.println("\n5. Code Review and Static Analysis:");
        System.out.println("   - Use tools like SpotBugs, PMD for security analysis");
        System.out.println("   - Implement secure coding practices");
        
        // Demonstrate a simple alternative security check
        demonstrateCustomSecurityCheck();
    }
    
    private static void demonstrateCustomSecurityCheck() {
        System.out.println("\n=== Custom Security Check Example ===");
        
        // Example of application-level security without SecurityManager
        if (!isOperationAllowed("file.read", "/sensitive/data")) {
            System.out.println("✗ Custom security check: File read denied");
        } else {
            System.out.println("✓ Custom security check: File read allowed");
        }
        
        if (!isOperationAllowed("system.exit", null)) {
            System.out.println("✗ Custom security check: System exit denied");
        } else {
            System.out.println("✓ Custom security check: System exit allowed");
        }
    }
    
    private static boolean isOperationAllowed(String operation, String resource) {
        // Simple example of custom security logic
        switch (operation) {
            case "file.read":
                return resource != null && !resource.contains("sensitive");
            case "system.exit":
                return false; // Never allow system exit
            default:
                return true;
        }
    }
    
    // Custom SecurityManager for testing
    private static class CustomSecurityManager extends SecurityManager {
        
        @Override
        public void checkRead(String file) {
            if (file.contains("passwd") || file.contains("shadow")) {
                throw new SecurityException("Access to system files denied: " + file);
            }
            // Allow other reads
        }
        
        @Override
        public void checkExit(int status) {
            throw new SecurityException("System exit not allowed");
        }
        
        @Override
        public void checkPropertyAccess(String key) {
            if (key.startsWith("java.")) {
                // Allow access to java system properties
                return;
            }
            super.checkPropertyAccess(key);
        }
        
        @Override
        public String toString() {
            return "CustomSecurityManager for migration testing";
        }
    }
}