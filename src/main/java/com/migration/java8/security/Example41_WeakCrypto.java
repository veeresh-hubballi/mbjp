package com.migration.java8.security;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: Weak cryptographic algorithms (DES, RC4) work by default
 * JDK 11 BEHAVIOR: Weak algorithms disabled by default in security policy
 * 
 * ERROR TYPE: NoSuchAlgorithmException
 * ERROR MESSAGE: DES KeyGenerator not available / Algorithm DES is disabled
 * 
 * MIGRATION FIX: Use stronger algorithms (AES) or enable weak algorithms explicitly
 * EFFORT LEVEL: Simple
 */
public class Example41_WeakCrypto {
    
    public static void main(String[] args) {
        testDESEncryption();
        testRC4Encryption();
        testWeakRSAKeys();
        testMD5Hash();
        testAlternativeAlgorithms();
    }
    
    private static void testDESEncryption() {
        System.out.println("=== DES Encryption Test ===");
        
        try {
            // DES is disabled by default in JDK 11
            KeyGenerator keyGen = KeyGenerator.getInstance("DES");
            SecretKey key = keyGen.generateKey();
            
            System.out.println("✓ DES KeyGenerator created successfully");
            System.out.println("Key algorithm: " + key.getAlgorithm());
            System.out.println("Key format: " + key.getFormat());
            
            // Try to create cipher
            Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            
            String plaintext = "Hello World";
            byte[] encrypted = cipher.doFinal(plaintext.getBytes());
            
            System.out.println("✓ DES encryption successful");
            System.out.println("Plaintext: " + plaintext);
            System.out.println("Encrypted length: " + encrypted.length);
            
            // Decrypt
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decrypted = cipher.doFinal(encrypted);
            String decryptedText = new String(decrypted);
            
            System.out.println("Decrypted: " + decryptedText);
            
        } catch (NoSuchAlgorithmException e) {
            System.out.println("✗ DES algorithm disabled: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ DES encryption failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testRC4Encryption() {
        System.out.println("\n=== RC4 Encryption Test ===");
        
        try {
            // RC4 is also disabled in newer JDK versions
            KeyGenerator keyGen = KeyGenerator.getInstance("RC4");
            SecretKey key = keyGen.generateKey();
            
            System.out.println("✓ RC4 KeyGenerator created successfully");
            
            Cipher cipher = Cipher.getInstance("RC4");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            
            String plaintext = "RC4 Test Message";
            byte[] encrypted = cipher.doFinal(plaintext.getBytes());
            
            System.out.println("✓ RC4 encryption successful");
            System.out.println("Encrypted length: " + encrypted.length);
            
        } catch (NoSuchAlgorithmException e) {
            System.out.println("✗ RC4 algorithm disabled: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ RC4 encryption failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testWeakRSAKeys() {
        System.out.println("\n=== Weak RSA Key Test ===");
        
        try {
            // Small RSA key sizes (< 1024 bits) are often disabled
            java.security.KeyPairGenerator keyGen = java.security.KeyPairGenerator.getInstance("RSA");
            
            // Try 512-bit RSA (very weak)
            keyGen.initialize(512);
            java.security.KeyPair keyPair = keyGen.generateKeyPair();
            
            System.out.println("✓ 512-bit RSA key generation successful");
            System.out.println("Public key: " + keyPair.getPublic().getAlgorithm());
            System.out.println("Key size: 512 bits");
            
            // Try encryption with weak key
            Cipher rsaCipher = Cipher.getInstance("RSA");
            rsaCipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
            
            String message = "Test";
            byte[] encrypted = rsaCipher.doFinal(message.getBytes());
            System.out.println("✓ RSA encryption with 512-bit key successful");
            
        } catch (java.security.InvalidKeyException e) {
            System.out.println("✗ Weak RSA key rejected: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Weak RSA test failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testMD5Hash() {
        System.out.println("\n=== MD5 Hash Test ===");
        
        try {
            // MD5 is cryptographically broken but may still be available
            java.security.MessageDigest md5 = java.security.MessageDigest.getInstance("MD5");
            
            String input = "Test message";
            byte[] hash = md5.digest(input.getBytes());
            
            System.out.println("✓ MD5 hash generation successful");
            System.out.println("Input: " + input);
            System.out.println("MD5 hash length: " + hash.length + " bytes");
            
            // Convert to hex
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            System.out.println("MD5 hash (hex): " + hexString.toString());
            
        } catch (NoSuchAlgorithmException e) {
            System.out.println("✗ MD5 algorithm disabled: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ MD5 hash failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testAlternativeAlgorithms() {
        System.out.println("\n=== Alternative Strong Algorithms ===");
        
        // Test AES (recommended replacement for DES)
        try {
            KeyGenerator aesKeyGen = KeyGenerator.getInstance("AES");
            aesKeyGen.init(256); // 256-bit AES
            SecretKey aesKey = aesKeyGen.generateKey();
            
            Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey);
            
            String plaintext = "AES Test Message";
            byte[] encrypted = aesCipher.doFinal(plaintext.getBytes());
            
            System.out.println("✓ AES-256-GCM encryption successful");
            System.out.println("Encrypted length: " + encrypted.length);
            
        } catch (Exception e) {
            System.out.println("✗ AES encryption failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        // Test SHA-256 (recommended replacement for MD5/SHA-1)
        try {
            java.security.MessageDigest sha256 = java.security.MessageDigest.getInstance("SHA-256");
            
            String input = "Test message";
            byte[] hash = sha256.digest(input.getBytes());
            
            System.out.println("✓ SHA-256 hash generation successful");
            System.out.println("SHA-256 hash length: " + hash.length + " bytes");
            
        } catch (Exception e) {
            System.out.println("✗ SHA-256 hash failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        
        // Test 2048-bit RSA (minimum recommended size)
        try {
            java.security.KeyPairGenerator rsaKeyGen = java.security.KeyPairGenerator.getInstance("RSA");
            rsaKeyGen.initialize(2048);
            java.security.KeyPair keyPair = rsaKeyGen.generateKeyPair();
            
            System.out.println("✓ 2048-bit RSA key generation successful");
            
        } catch (Exception e) {
            System.out.println("✗ 2048-bit RSA failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    // Migration strategies (commented out)
    /*
    // Strategy 1: Update security policy to allow weak algorithms (NOT RECOMMENDED)
    // Edit $JAVA_HOME/conf/security/java.security
    // Remove or comment out: jdk.disabled.namedCurves, jdk.certpath.disabledAlgorithms, etc.
    
    // Strategy 2: Use system property to enable specific algorithms
    // System.setProperty("jdk.crypto.KeyAgreement.legacyKDF", "true");
    
    // Strategy 3: Programmatically check algorithm availability
    public static boolean isAlgorithmAvailable(String algorithm) {
        try {
            KeyGenerator.getInstance(algorithm);
            return true;
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }
    
    // Strategy 4: Migration guide for common algorithms
    public static void migrationGuide() {
        System.out.println("Cryptographic Algorithm Migration Guide:");
        System.out.println("DES → AES-128 or AES-256");
        System.out.println("3DES → AES-128 or AES-256");
        System.out.println("RC4 → AES-GCM or ChaCha20-Poly1305");
        System.out.println("MD5 → SHA-256 or SHA-3");
        System.out.println("SHA-1 → SHA-256 or SHA-3");
        System.out.println("RSA-512/1024 → RSA-2048 or RSA-4096");
        System.out.println("DSA-1024 → RSA-2048 or ECDSA-256");
    }
    
    // Strategy 5: Secure algorithm factory
    public static class SecureAlgorithmFactory {
        public static KeyGenerator createSymmetricKeyGenerator() throws NoSuchAlgorithmException {
            // Try AES first, fall back to others if needed
            try {
                return KeyGenerator.getInstance("AES");
            } catch (NoSuchAlgorithmException e) {
                return KeyGenerator.getInstance("ChaCha20");
            }
        }
        
        public static MessageDigest createHashAlgorithm() throws NoSuchAlgorithmException {
            try {
                return MessageDigest.getInstance("SHA-256");
            } catch (NoSuchAlgorithmException e) {
                return MessageDigest.getInstance("SHA-1"); // Fallback (not recommended)
            }
        }
    }
    */
}