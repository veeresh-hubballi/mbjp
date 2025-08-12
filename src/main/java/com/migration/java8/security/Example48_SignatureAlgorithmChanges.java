package com.migration.java8.security;

import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: Allows weak signature algorithms (MD5, SHA1 with RSA)
 * JDK 11 BEHAVIOR: Weak signature algorithms disabled or deprecated
 * 
 * ERROR TYPE: NoSuchAlgorithmException
 * ERROR MESSAGE: Signature algorithm disabled or not supported
 * 
 * MIGRATION FIX: Use stronger signature algorithms (SHA256withRSA, SHA256withECDSA)
 * EFFORT LEVEL: Simple
 */
public class Example48_SignatureAlgorithmChanges {
    
    public static void main(String[] args) {
        testWeakSignatureAlgorithms();
        testStrongSignatureAlgorithms();
        testDigitalSignatureWorkflow();
        testAlgorithmAvailability();
    }
    
    private static void testWeakSignatureAlgorithms() {
        System.out.println("=== Weak Signature Algorithms Test ===");
        
        String[] weakAlgorithms = {
            "MD5withRSA",
            "SHA1withRSA", 
            "MD5withDSA",
            "SHA1withDSA",
            "MD2withRSA"
        };
        
        for (String algorithm : weakAlgorithms) {
            try {
                Signature signature = Signature.getInstance(algorithm);
                System.out.println("✓ " + algorithm + " algorithm available");
                System.out.println("  Provider: " + signature.getProvider().getName());
                System.out.println("  ⚠ WARNING: This algorithm is cryptographically weak");
                
            } catch (NoSuchAlgorithmException e) {
                System.out.println("✗ " + algorithm + " algorithm not available: " + e.getMessage());
                System.out.println("  This indicates JDK 11 security restrictions");
                
            } catch (Exception e) {
                System.out.println("✗ " + algorithm + " test failed: " + e.getMessage());
            }
        }
    }
    
    private static void testStrongSignatureAlgorithms() {
        System.out.println("\n=== Strong Signature Algorithms Test ===");
        
        String[] strongAlgorithms = {
            "SHA256withRSA",
            "SHA384withRSA",
            "SHA512withRSA",
            "SHA256withECDSA",
            "SHA384withECDSA",
            "SHA512withECDSA",
            "SHA256withDSA",
            "SHA3-256withRSA"
        };
        
        for (String algorithm : strongAlgorithms) {
            try {
                Signature signature = Signature.getInstance(algorithm);
                System.out.println("✓ " + algorithm + " algorithm available");
                System.out.println("  Provider: " + signature.getProvider().getName());
                System.out.println("  ✓ Cryptographically strong algorithm");
                
            } catch (NoSuchAlgorithmException e) {
                System.out.println("✗ " + algorithm + " algorithm not available");
                System.out.println("  May require additional providers or newer JDK");
                
            } catch (Exception e) {
                System.out.println("✗ " + algorithm + " test failed: " + e.getMessage());
            }
        }
    }
    
    private static void testDigitalSignatureWorkflow() {
        System.out.println("\n=== Digital Signature Workflow Test ===");
        
        try {
            // Generate RSA key pair for testing
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            KeyPair keyPair = keyGen.generateKeyPair();
            
            String testData = "This is test data for digital signature";
            byte[] dataBytes = testData.getBytes();
            
            // Test with weak algorithm (may fail in JDK 11)
            testSignatureWorkflow("SHA1withRSA", keyPair, dataBytes, "weak");
            
            // Test with strong algorithm (should work)
            testSignatureWorkflow("SHA256withRSA", keyPair, dataBytes, "strong");
            
        } catch (Exception e) {
            System.out.println("Digital signature workflow test failed: " + e.getMessage());
        }
    }
    
    private static void testSignatureWorkflow(String algorithm, KeyPair keyPair, 
                                           byte[] data, String strength) {
        try {
            System.out.println("Testing " + strength + " signature algorithm: " + algorithm);
            
            // Sign data
            Signature signer = Signature.getInstance(algorithm);
            signer.initSign(keyPair.getPrivate());
            signer.update(data);
            byte[] signature = signer.sign();
            
            System.out.println("  ✓ Data signed successfully");
            System.out.println("  Signature length: " + signature.length + " bytes");
            
            // Verify signature
            Signature verifier = Signature.getInstance(algorithm);
            verifier.initVerify(keyPair.getPublic());
            verifier.update(data);
            boolean isValid = verifier.verify(signature);
            
            System.out.println("  ✓ Signature verification: " + (isValid ? "VALID" : "INVALID"));
            
            if (strength.equals("weak")) {
                System.out.println("  ⚠ WARNING: Using weak signature algorithm in production is not recommended");
            }
            
        } catch (Exception e) {
            System.out.println("  ✗ " + algorithm + " workflow failed: " + 
                e.getClass().getSimpleName() + " - " + e.getMessage());
            
            if (strength.equals("weak")) {
                System.out.println("  This failure is expected in JDK 11 due to security restrictions");
            }
        }
        System.out.println();
    }
    
    private static void testAlgorithmAvailability() {
        System.out.println("=== Algorithm Availability Analysis ===");
        
        // Get all available signature algorithms
        Provider[] providers = Security.getProviders();
        java.util.Set<String> algorithms = new java.util.HashSet<>();
        
        for (Provider provider : providers) {
            for (Provider.Service service : provider.getServices()) {
                if ("Signature".equals(service.getType())) {
                    algorithms.add(service.getAlgorithm());
                }
            }
        }
        
        System.out.println("Total signature algorithms available: " + algorithms.size());
        
        // Categorize algorithms
        java.util.List<String> weakAlgorithms = new java.util.ArrayList<>();
        java.util.List<String> strongAlgorithms = new java.util.ArrayList<>();
        java.util.List<String> unknownAlgorithms = new java.util.ArrayList<>();
        
        for (String algorithm : algorithms) {
            if (isWeakAlgorithm(algorithm)) {
                weakAlgorithms.add(algorithm);
            } else if (isStrongAlgorithm(algorithm)) {
                strongAlgorithms.add(algorithm);
            } else {
                unknownAlgorithms.add(algorithm);
            }
        }
        
        System.out.println("\nAlgorithm categorization:");
        System.out.println("  Weak algorithms: " + weakAlgorithms.size());
        for (String alg : weakAlgorithms) {
            System.out.println("    " + alg);
        }
        
        System.out.println("  Strong algorithms: " + strongAlgorithms.size());
        for (String alg : strongAlgorithms) {
            System.out.println("    " + alg);
        }
        
        System.out.println("  Other algorithms: " + unknownAlgorithms.size());
        
        // Show migration recommendations
        System.out.println("\nMigration recommendations:");
        System.out.println("1. Replace MD5withRSA → SHA256withRSA");
        System.out.println("2. Replace SHA1withRSA → SHA256withRSA or SHA384withRSA");
        System.out.println("3. Replace SHA1withDSA → SHA256withECDSA");
        System.out.println("4. For new systems, prefer ECDSA over RSA when possible");
        System.out.println("5. Use SHA-256 or stronger hash functions");
    }
    
    private static boolean isWeakAlgorithm(String algorithm) {
        String upper = algorithm.toUpperCase();
        return upper.contains("MD5") || 
               upper.contains("MD2") ||
               upper.contains("SHA1") ||
               upper.contains("SHA-1");
    }
    
    private static boolean isStrongAlgorithm(String algorithm) {
        String upper = algorithm.toUpperCase();
        return upper.contains("SHA256") ||
               upper.contains("SHA-256") ||
               upper.contains("SHA384") ||
               upper.contains("SHA-384") ||
               upper.contains("SHA512") ||
               upper.contains("SHA-512") ||
               upper.contains("SHA3");
    }
}