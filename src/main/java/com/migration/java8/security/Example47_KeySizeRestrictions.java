package com.migration.java8.security;

import java.security.KeyPairGenerator;
import java.security.KeyPair;
import java.security.interfaces.RSAPublicKey;
import java.security.interfaces.DSAPublicKey;
import java.security.spec.ECGenParameterSpec;
import javax.crypto.KeyGenerator;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: Accepts smaller key sizes (512-bit RSA, weak DSA)
 * JDK 11 BEHAVIOR: Minimum key size restrictions enforced
 * 
 * ERROR TYPE: InvalidParameterException
 * ERROR MESSAGE: Key size below minimum required length
 * 
 * MIGRATION FIX: Use minimum recommended key sizes (RSA-2048, DSA-2048, EC-256)
 * EFFORT LEVEL: Simple
 */
public class Example47_KeySizeRestrictions {
    
    public static void main(String[] args) {
        testRSAKeySizes();
        testDSAKeySizes();
        testECKeySizes();
        testMinimumRequirements();
    }
    
    private static void testRSAKeySizes() {
        System.out.println("=== RSA Key Size Test ===");
        
        int[] rsaKeySizes = {512, 768, 1024, 2048, 3072, 4096};
        
        for (int keySize : rsaKeySizes) {
            try {
                KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
                keyGen.initialize(keySize);
                KeyPair keyPair = keyGen.generateKeyPair();
                
                RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
                int actualKeySize = publicKey.getModulus().bitLength();
                
                System.out.println("✓ RSA-" + keySize + " key generated successfully");
                System.out.println("  Actual key size: " + actualKeySize + " bits");
                
                // Test if key is considered secure
                if (keySize < 1024) {
                    System.out.println("  ⚠ Warning: Key size below minimum security requirements");
                } else if (keySize < 2048) {
                    System.out.println("  ⚠ Warning: Key size below current recommendations");
                } else {
                    System.out.println("  ✓ Key size meets current security standards");
                }
                
            } catch (Exception e) {
                System.out.println("✗ RSA-" + keySize + " key generation failed: " + 
                    e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }
    }
    
    private static void testDSAKeySizes() {
        System.out.println("\n=== DSA Key Size Test ===");
        
        int[] dsaKeySizes = {512, 768, 1024, 2048, 3072};
        
        for (int keySize : dsaKeySizes) {
            try {
                KeyPairGenerator keyGen = KeyPairGenerator.getInstance("DSA");
                keyGen.initialize(keySize);
                KeyPair keyPair = keyGen.generateKeyPair();
                
                DSAPublicKey publicKey = (DSAPublicKey) keyPair.getPublic();
                int actualKeySize = publicKey.getParams().getP().bitLength();
                
                System.out.println("✓ DSA-" + keySize + " key generated successfully");
                System.out.println("  Actual key size: " + actualKeySize + " bits");
                
                // DSA security assessment
                if (keySize < 1024) {
                    System.out.println("  ⚠ Warning: DSA key size below minimum requirements");
                } else if (keySize < 2048) {
                    System.out.println("  ⚠ Warning: DSA-1024 deprecated, use RSA or ECDSA instead");
                } else {
                    System.out.println("  ✓ Key size acceptable but RSA/ECDSA preferred");
                }
                
            } catch (Exception e) {
                System.out.println("✗ DSA-" + keySize + " key generation failed: " + 
                    e.getClass().getSimpleName() + " - " + e.getMessage());
                
                if (e.getMessage().contains("key size")) {
                    System.out.println("  This may indicate key size restrictions in JDK 11");
                }
            }
        }
    }
    
    private static void testECKeySizes() {
        System.out.println("\n=== Elliptic Curve Key Size Test ===");
        
        String[] ecCurves = {
            "secp256r1",  // P-256 (256-bit)
            "secp384r1",  // P-384 (384-bit)
            "secp521r1",  // P-521 (521-bit)
            "prime256v1", // Same as secp256r1
            "secp256k1"   // Bitcoin curve (may not be available)
        };
        
        for (String curve : ecCurves) {
            try {
                KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
                ECGenParameterSpec ecSpec = new ECGenParameterSpec(curve);
                keyGen.initialize(ecSpec);
                KeyPair keyPair = keyGen.generateKeyPair();
                
                System.out.println("✓ EC curve " + curve + " key generated successfully");
                System.out.println("  Public key algorithm: " + keyPair.getPublic().getAlgorithm());
                System.out.println("  Public key format: " + keyPair.getPublic().getFormat());
                
                // EC security assessment
                if (curve.contains("256")) {
                    System.out.println("  ✓ 256-bit curve provides good security");
                } else if (curve.contains("384")) {
                    System.out.println("  ✓ 384-bit curve provides high security");
                } else if (curve.contains("521")) {
                    System.out.println("  ✓ 521-bit curve provides very high security");
                }
                
            } catch (Exception e) {
                System.out.println("✗ EC curve " + curve + " failed: " + 
                    e.getClass().getSimpleName() + " - " + e.getMessage());
                
                if (e.getMessage().contains("disabled") || e.getMessage().contains("not supported")) {
                    System.out.println("  This curve may be disabled in JDK 11 security policy");
                }
            }
        }
    }
    
    private static void testMinimumRequirements() {
        System.out.println("\n=== Minimum Security Requirements ===");
        
        System.out.println("Current security recommendations (2023):");
        System.out.println("  RSA: Minimum 2048 bits, preferred 3072+ bits");
        System.out.println("  DSA: Deprecated, use RSA or ECDSA instead");
        System.out.println("  EC: Minimum 256 bits (P-256), preferred 384+ bits");
        System.out.println("  AES: Minimum 128 bits, preferred 256 bits");
        
        // Test recommended minimum configurations
        System.out.println("\nTesting recommended configurations:");
        
        // RSA-2048
        testRecommendedConfig("RSA", 2048);
        
        // EC P-256
        testRecommendedECConfig("secp256r1");
        
        // AES-256
        testRecommendedSymmetricConfig("AES", 256);
        
        // Show migration path
        System.out.println("\nMigration recommendations:");
        System.out.println("1. Replace RSA keys < 2048 bits with RSA-2048 or RSA-3072");
        System.out.println("2. Replace DSA with RSA or ECDSA");
        System.out.println("3. Use EC P-256 or P-384 for new deployments");
        System.out.println("4. Ensure AES keys are at least 128 bits, prefer 256 bits");
        System.out.println("5. Review and update certificate chains");
    }
    
    private static void testRecommendedConfig(String algorithm, int keySize) {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance(algorithm);
            keyGen.initialize(keySize);
            KeyPair keyPair = keyGen.generateKeyPair();
            
            System.out.println("✓ Recommended " + algorithm + "-" + keySize + " configuration works");
            
        } catch (Exception e) {
            System.out.println("✗ Recommended " + algorithm + "-" + keySize + " failed: " + e.getMessage());
        }
    }
    
    private static void testRecommendedECConfig(String curve) {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
            ECGenParameterSpec ecSpec = new ECGenParameterSpec(curve);
            keyGen.initialize(ecSpec);
            KeyPair keyPair = keyGen.generateKeyPair();
            
            System.out.println("✓ Recommended EC " + curve + " configuration works");
            
        } catch (Exception e) {
            System.out.println("✗ Recommended EC " + curve + " failed: " + e.getMessage());
        }
    }
    
    private static void testRecommendedSymmetricConfig(String algorithm, int keySize) {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(algorithm);
            keyGen.init(keySize);
            keyGen.generateKey();
            
            System.out.println("✓ Recommended " + algorithm + "-" + keySize + " configuration works");
            
        } catch (Exception e) {
            System.out.println("✗ Recommended " + algorithm + "-" + keySize + " failed: " + e.getMessage());
        }
    }
}