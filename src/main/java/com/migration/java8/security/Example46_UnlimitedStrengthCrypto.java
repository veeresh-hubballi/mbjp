package com.migration.java8.security;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * BREAKING CHANGE TYPE: Policy
 * 
 * JAVA 8 BEHAVIOR: Unlimited strength crypto requires policy files installation
 * JDK 11 BEHAVIOR: Unlimited strength crypto enabled by default
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different default crypto strength policies
 * 
 * MIGRATION FIX: Remove custom policy files, code may work without changes
 * EFFORT LEVEL: Trivial
 */
public class Example46_UnlimitedStrengthCrypto {
    
    public static void main(String[] args) {
        testAESKeyLengths();
        testOtherAlgorithmLimits();
        testCryptoStrengthDetection();
        testPolicyFileStatus();
    }
    
    private static void testAESKeyLengths() {
        System.out.println("=== AES Key Length Test ===");
        
        int[] keySizes = {128, 192, 256};
        
        for (int keySize : keySizes) {
            try {
                KeyGenerator keyGen = KeyGenerator.getInstance("AES");
                keyGen.init(keySize);
                SecretKey key = keyGen.generateKey();
                
                Cipher cipher = Cipher.getInstance("AES");
                cipher.init(Cipher.ENCRYPT_MODE, key);
                
                System.out.println("✓ AES-" + keySize + " key generation and cipher init successful");
                
                String testData = "Hello World";
                byte[] encrypted = cipher.doFinal(testData.getBytes());
                System.out.println("  Encrypted " + testData.length() + " bytes to " + encrypted.length + " bytes");
                
            } catch (Exception e) {
                System.out.println("✗ AES-" + keySize + " failed: " + e.getMessage());
            }
        }
    }
    
    private static void testOtherAlgorithmLimits() {
        System.out.println("\n=== Other Algorithm Limits ===");
        
        // Test various algorithms and their maximum key lengths
        String[] algorithms = {
            "AES", "DES", "DESede", "Blowfish", "RC2", "RC4", "RC5"
        };
        
        for (String algorithm : algorithms) {
            try {
                int maxKeyLength = Cipher.getMaxAllowedKeyLength(algorithm);
                System.out.println(algorithm + " max key length: " + 
                    (maxKeyLength == Integer.MAX_VALUE ? "unlimited" : maxKeyLength + " bits"));
                
                // Test if algorithm is available
                try {
                    KeyGenerator.getInstance(algorithm);
                    System.out.println("  Algorithm available: ✓");
                } catch (Exception e) {
                    System.out.println("  Algorithm available: ✗ (" + e.getMessage() + ")");
                }
                
            } catch (Exception e) {
                System.out.println(algorithm + " test failed: " + e.getMessage());
            }
        }
    }
    
    private static void testCryptoStrengthDetection() {
        System.out.println("\n=== Crypto Strength Detection ===");
        
        try {
            // Test AES-256 availability as indicator of unlimited strength
            int aesMaxLength = Cipher.getMaxAllowedKeyLength("AES");
            boolean unlimitedStrength = (aesMaxLength >= 256) || (aesMaxLength == Integer.MAX_VALUE);
            
            System.out.println("Unlimited strength cryptography: " + 
                (unlimitedStrength ? "✓ Available" : "✗ Not available"));
            
            if (unlimitedStrength) {
                System.out.println("  This indicates JDK 11 behavior (unlimited by default)");
            } else {
                System.out.println("  This indicates Java 8 behavior (limited without policy files)");
            }
            
            // Test specific key lengths
            testSpecificKeyLength("AES", 256);
            testSpecificKeyLength("AES", 192);
            testSpecificKeyLength("AES", 128);
            
        } catch (Exception e) {
            System.out.println("Crypto strength detection failed: " + e.getMessage());
        }
    }
    
    private static void testSpecificKeyLength(String algorithm, int keyLength) {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(algorithm);
            keyGen.init(keyLength);
            SecretKey key = keyGen.generateKey();
            
            System.out.println("  " + algorithm + "-" + keyLength + ": ✓ Available");
            
        } catch (Exception e) {
            System.out.println("  " + algorithm + "-" + keyLength + ": ✗ Not available (" + 
                e.getClass().getSimpleName() + ")");
        }
    }
    
    private static void testPolicyFileStatus() {
        System.out.println("\n=== Policy File Status ===");
        
        // Check Java version to infer policy file status
        String javaVersion = System.getProperty("java.version");
        System.out.println("Java version: " + javaVersion);
        
        try {
            String javaHome = System.getProperty("java.home");
            System.out.println("Java home: " + javaHome);
            
            // In Java 8, policy files would be in lib/security
            // In JDK 9+, unlimited strength is built-in
            String majorVersion = javaVersion.split("\\.")[0];
            int version = Integer.parseInt(majorVersion.equals("1") ? 
                javaVersion.split("\\.")[1] : majorVersion);
            
            if (version >= 9) {
                System.out.println("JDK 9+ detected: Unlimited strength crypto built-in");
                System.out.println("  No policy files needed");
            } else {
                System.out.println("Java 8 detected: Check for policy file installation");
                System.out.println("  Policy files location: " + javaHome + "/lib/security/");
                
                // Check if unlimited strength is actually available
                boolean hasUnlimited = Cipher.getMaxAllowedKeyLength("AES") > 128;
                if (hasUnlimited) {
                    System.out.println("  ✓ Unlimited strength policy files appear to be installed");
                } else {
                    System.out.println("  ✗ Limited strength - policy files may not be installed");
                }
            }
            
        } catch (Exception e) {
            System.out.println("Policy file status check failed: " + e.getMessage());
        }
        
        // Show migration implications
        System.out.println("\nMigration implications:");
        System.out.println("- Java 8: May need to install unlimited strength policy files");
        System.out.println("- JDK 11: Unlimited strength available by default");
        System.out.println("- Code using strong crypto may work without changes in JDK 11");
        System.out.println("- Remove manual policy file installations when upgrading");
    }
}