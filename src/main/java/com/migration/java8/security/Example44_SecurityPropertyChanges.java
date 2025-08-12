package com.migration.java8.security;

import java.security.Security;
import java.security.Provider;
import java.util.Set;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: Default security properties allow weaker algorithms
 * JDK 11 BEHAVIOR: Security properties updated to disable weak algorithms by default
 * 
 * ERROR TYPE: NoSuchAlgorithmException
 * ERROR MESSAGE: Algorithm disabled by security property
 * 
 * MIGRATION FIX: Update security properties or use stronger algorithms
 * EFFORT LEVEL: Simple
 */
public class Example44_SecurityPropertyChanges {
    
    public static void main(String[] args) {
        testSecurityProperties();
        testDisabledAlgorithms();
        testSecurityProviders();
        testCryptoStrengthPolicies();
    }
    
    private static void testSecurityProperties() {
        System.out.println("=== Security Properties ===");
        
        // Key security properties that changed between Java 8 and 11
        String[] keyProperties = {
            "jdk.disabled.namedCurves",
            "jdk.certpath.disabledAlgorithms", 
            "jdk.jar.disabledAlgorithms",
            "jdk.tls.disabledAlgorithms",
            "jdk.xml.dsig.secureValidationPolicy",
            "crypto.policy"
        };
        
        for (String property : keyProperties) {
            String value = Security.getProperty(property);
            System.out.println(property + ":");
            if (value != null) {
                // Truncate long values for readability
                if (value.length() > 100) {
                    System.out.println("  " + value.substring(0, 100) + "...");
                } else {
                    System.out.println("  " + value);
                }
            } else {
                System.out.println("  (not set)");
            }
        }
    }
    
    private static void testDisabledAlgorithms() {
        System.out.println("\n=== Disabled Algorithms Analysis ===");
        
        // Analyze disabled algorithms
        String disabledAlgorithms = Security.getProperty("jdk.certpath.disabledAlgorithms");
        if (disabledAlgorithms != null) {
            System.out.println("Certificate path disabled algorithms:");
            String[] algorithms = disabledAlgorithms.split(",");
            for (String algorithm : algorithms) {
                String trimmed = algorithm.trim();
                if (!trimmed.isEmpty()) {
                    System.out.println("  " + trimmed);
                    analyzeAlgorithmRestriction(trimmed);
                }
            }
        }
        
        // TLS disabled algorithms
        String tlsDisabled = Security.getProperty("jdk.tls.disabledAlgorithms");
        if (tlsDisabled != null) {
            System.out.println("\nTLS disabled algorithms:");
            String[] tlsAlgorithms = tlsDisabled.split(",");
            for (String algorithm : tlsAlgorithms) {
                String trimmed = algorithm.trim();
                if (!trimmed.isEmpty()) {
                    System.out.println("  " + trimmed);
                }
            }
        }
    }
    
    private static void analyzeAlgorithmRestriction(String restriction) {
        // Parse restriction format (e.g., "RSA keySize < 1024")
        if (restriction.contains("keySize")) {
            System.out.println("    → Key size restriction");
        } else if (restriction.contains("MD2") || restriction.contains("MD5")) {
            System.out.println("    → Weak hash algorithm");
        } else if (restriction.contains("RC4")) {
            System.out.println("    → Weak cipher");
        } else if (restriction.contains("DES")) {
            System.out.println("    → Weak encryption");
        } else if (restriction.contains("SHA1")) {
            System.out.println("    → SHA-1 restriction");
        }
    }
    
    private static void testSecurityProviders() {
        System.out.println("\n=== Security Providers ===");
        
        Provider[] providers = Security.getProviders();
        System.out.println("Total security providers: " + providers.length);
        
        for (int i = 0; i < providers.length; i++) {
            Provider provider = providers[i];
            System.out.println((i + 1) + ". " + provider.getName() + " " + provider.getVersion());
            System.out.println("   Info: " + provider.getInfo());
            
            // Show some services provided
            Set<Provider.Service> services = provider.getServices();
            System.out.println("   Services: " + services.size());
            
            // Show first few services
            int count = 0;
            for (Provider.Service service : services) {
                if (count < 3) {
                    System.out.println("     " + service.getType() + "." + service.getAlgorithm());
                    count++;
                } else {
                    break;
                }
            }
            if (services.size() > 3) {
                System.out.println("     ... and " + (services.size() - 3) + " more");
            }
        }
    }
    
    private static void testCryptoStrengthPolicies() {
        System.out.println("\n=== Crypto Strength Policies ===");
        
        // Test unlimited strength crypto
        try {
            int maxKeyLength = javax.crypto.Cipher.getMaxAllowedKeyLength("AES");
            System.out.println("Max AES key length: " + maxKeyLength);
            
            if (maxKeyLength == Integer.MAX_VALUE) {
                System.out.println("✓ Unlimited strength cryptography available");
            } else {
                System.out.println("✗ Limited strength cryptography (max " + maxKeyLength + " bits)");
            }
            
            // Test specific algorithms
            String[] algorithms = {"AES", "DES", "RC4", "Blowfish"};
            for (String algorithm : algorithms) {
                try {
                    int maxLen = javax.crypto.Cipher.getMaxAllowedKeyLength(algorithm);
                    System.out.println(algorithm + " max key length: " + 
                        (maxLen == Integer.MAX_VALUE ? "unlimited" : maxLen + " bits"));
                } catch (Exception e) {
                    System.out.println(algorithm + " not available: " + e.getMessage());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Crypto strength test failed: " + e.getMessage());
        }
        
        // Check crypto policy property
        String cryptoPolicy = Security.getProperty("crypto.policy");
        System.out.println("Crypto policy: " + (cryptoPolicy != null ? cryptoPolicy : "default"));
        
        // Test jurisdiction policy files
        try {
            // This is a way to check if unlimited crypto is available
            boolean unlimitedCrypto = javax.crypto.Cipher.getMaxAllowedKeyLength("AES") == Integer.MAX_VALUE;
            System.out.println("Unlimited jurisdiction policy files: " + 
                (unlimitedCrypto ? "installed" : "not installed"));
        } catch (Exception e) {
            System.out.println("Could not determine crypto policy status: " + e.getMessage());
        }
    }
    
    // Utility method to modify security properties (for testing)
    private static void demonstratePropertyModification() {
        System.out.println("\n=== Security Property Modification Example ===");
        
        // Show current disabled algorithms
        String currentDisabled = Security.getProperty("jdk.certpath.disabledAlgorithms");
        System.out.println("Current disabled algorithms: " + 
            (currentDisabled != null ? currentDisabled.substring(0, Math.min(50, currentDisabled.length())) + "..." : "none"));
        
        // NOTE: Modifying security properties at runtime is generally not recommended
        // and may not take effect for all security components
        
        System.out.println("To modify security properties:");
        System.out.println("1. Edit $JAVA_HOME/conf/security/java.security");
        System.out.println("2. Use -Djava.security.properties=custom.properties");
        System.out.println("3. Call Security.setProperty() (limited effect)");
        
        // Example of runtime modification (may not work for all properties)
        try {
            String originalValue = Security.getProperty("jdk.xml.dsig.secureValidationPolicy");
            System.out.println("Original XML signature policy: " + originalValue);
            
            // This may not take effect immediately
            Security.setProperty("jdk.xml.dsig.secureValidationPolicy", "true");
            String newValue = Security.getProperty("jdk.xml.dsig.secureValidationPolicy");
            System.out.println("Modified XML signature policy: " + newValue);
            
            // Restore original value
            if (originalValue != null) {
                Security.setProperty("jdk.xml.dsig.secureValidationPolicy", originalValue);
            }
            
        } catch (Exception e) {
            System.out.println("Property modification failed: " + e.getMessage());
        }
    }
}