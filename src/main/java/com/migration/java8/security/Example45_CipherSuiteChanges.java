package com.migration.java8.security;

import javax.net.ssl.*;
import java.security.SecureRandom;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: Weaker cipher suites enabled by default (RC4, 3DES, etc.)
 * JDK 11 BEHAVIOR: Weak cipher suites disabled, stronger ciphers preferred
 * 
 * ERROR TYPE: SSLHandshakeException
 * ERROR MESSAGE: No appropriate cipher suite or cipher suite not supported
 * 
 * MIGRATION FIX: Update cipher suite configurations to use modern algorithms
 * EFFORT LEVEL: Moderate
 */
public class Example45_CipherSuiteChanges {
    
    public static void main(String[] args) {
        testDefaultCipherSuites();
        testSupportedCipherSuites();
        testWeakCipherSuites();
        testCipherSuiteFiltering();
    }
    
    private static void testDefaultCipherSuites() {
        System.out.println("=== Default Cipher Suites ===");
        
        try {
            SSLContext sslContext = SSLContext.getDefault();
            SSLSocketFactory factory = sslContext.getSocketFactory();
            
            String[] defaultCipherSuites = factory.getDefaultCipherSuites();
            System.out.println("Default cipher suites count: " + defaultCipherSuites.length);
            
            System.out.println("Default cipher suites:");
            for (int i = 0; i < Math.min(10, defaultCipherSuites.length); i++) {
                String suite = defaultCipherSuites[i];
                System.out.println("  " + (i + 1) + ". " + suite);
                analyzeCipherSuite(suite);
            }
            
            if (defaultCipherSuites.length > 10) {
                System.out.println("  ... and " + (defaultCipherSuites.length - 10) + " more");
            }
            
        } catch (Exception e) {
            System.out.println("Default cipher suite test failed: " + e.getMessage());
        }
    }
    
    private static void testSupportedCipherSuites() {
        System.out.println("\n=== Supported Cipher Suites ===");
        
        try {
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            String[] supportedCipherSuites = factory.getSupportedCipherSuites();
            
            System.out.println("Total supported cipher suites: " + supportedCipherSuites.length);
            
            // Categorize cipher suites
            int aesCount = 0, des3Count = 0, rc4Count = 0, nullCount = 0, exportCount = 0;
            
            for (String suite : supportedCipherSuites) {
                if (suite.contains("AES")) aesCount++;
                else if (suite.contains("3DES")) des3Count++;
                else if (suite.contains("RC4")) rc4Count++;
                else if (suite.contains("NULL")) nullCount++;
                else if (suite.contains("EXPORT")) exportCount++;
            }
            
            System.out.println("Cipher suite breakdown:");
            System.out.println("  AES-based: " + aesCount);
            System.out.println("  3DES-based: " + des3Count);
            System.out.println("  RC4-based: " + rc4Count);
            System.out.println("  NULL cipher: " + nullCount);
            System.out.println("  Export grade: " + exportCount);
            
            // Check for TLS 1.3 cipher suites
            int tls13Count = 0;
            for (String suite : supportedCipherSuites) {
                if (suite.startsWith("TLS_AES_") || suite.startsWith("TLS_CHACHA20_")) {
                    tls13Count++;
                }
            }
            System.out.println("  TLS 1.3 suites: " + tls13Count);
            
        } catch (Exception e) {
            System.out.println("Supported cipher suite test failed: " + e.getMessage());
        }
    }
    
    private static void testWeakCipherSuites() {
        System.out.println("\n=== Weak Cipher Suite Detection ===");
        
        try {
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            String[] defaultCipherSuites = factory.getDefaultCipherSuites();
            String[] supportedCipherSuites = factory.getSupportedCipherSuites();
            
            System.out.println("Checking for weak cipher suites in default set...");
            checkWeakCiphers(defaultCipherSuites, true);
            
            System.out.println("\nChecking for weak cipher suites in supported set...");
            checkWeakCiphers(supportedCipherSuites, false);
            
        } catch (Exception e) {
            System.out.println("Weak cipher suite test failed: " + e.getMessage());
        }
    }
    
    private static void checkWeakCiphers(String[] cipherSuites, boolean isDefault) {
        String[] weakPatterns = {
            "_NULL_", "_EXPORT_", "_DES_", "_RC4_", "_MD5", "_SHA$", 
            "SSL_", "TLS_RSA_WITH_", "anon"
        };
        
        int weakCount = 0;
        for (String suite : cipherSuites) {
            for (String pattern : weakPatterns) {
                if (suite.contains(pattern) || (pattern.endsWith("$") && suite.endsWith(pattern.substring(0, pattern.length() - 1)))) {
                    System.out.println("  WEAK: " + suite);
                    weakCount++;
                    break;
                }
            }
        }
        
        if (weakCount == 0) {
            System.out.println("  No obviously weak cipher suites found in " + (isDefault ? "default" : "supported") + " set");
        } else {
            System.out.println("  Found " + weakCount + " potentially weak cipher suites");
        }
    }
    
    private static void testCipherSuiteFiltering() {
        System.out.println("\n=== Cipher Suite Filtering ===");
        
        try {
            // Create SSL context with specific cipher suites
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, null, new SecureRandom());
            
            SSLSocketFactory factory = sslContext.getSocketFactory();
            SSLSocket socket = (SSLSocket) factory.createSocket();
            
            // Test setting specific cipher suites
            String[] preferredCipherSuites = {
                "TLS_AES_256_GCM_SHA384",
                "TLS_AES_128_GCM_SHA256", 
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_GCM_SHA384",
                "TLS_RSA_WITH_AES_128_GCM_SHA256"
            };
            
            // Filter to only supported cipher suites
            String[] supportedCipherSuites = socket.getSupportedCipherSuites();
            java.util.List<String> availablePreferred = new java.util.ArrayList<>();
            
            for (String preferred : preferredCipherSuites) {
                for (String supported : supportedCipherSuites) {
                    if (supported.equals(preferred)) {
                        availablePreferred.add(preferred);
                        break;
                    }
                }
            }
            
            System.out.println("Preferred cipher suites available: " + availablePreferred.size());
            for (String suite : availablePreferred) {
                System.out.println("  " + suite);
            }
            
            if (!availablePreferred.isEmpty()) {
                try {
                    socket.setEnabledCipherSuites(availablePreferred.toArray(new String[0]));
                    String[] enabledSuites = socket.getEnabledCipherSuites();
                    System.out.println("✓ Successfully set " + enabledSuites.length + " cipher suites");
                } catch (Exception e) {
                    System.out.println("✗ Failed to set cipher suites: " + e.getMessage());
                }
            }
            
            socket.close();
            
        } catch (Exception e) {
            System.out.println("Cipher suite filtering test failed: " + e.getMessage());
        }
    }
    
    private static void analyzeCipherSuite(String suite) {
        StringBuilder analysis = new StringBuilder("     ");
        
        if (suite.startsWith("TLS_")) {
            analysis.append("TLS ");
        } else if (suite.startsWith("SSL_")) {
            analysis.append("SSL ");
        }
        
        if (suite.contains("ECDHE_")) {
            analysis.append("ECDHE ");
        } else if (suite.contains("DHE_")) {
            analysis.append("DHE ");
        } else if (suite.contains("RSA_")) {
            analysis.append("RSA ");
        }
        
        if (suite.contains("AES_256")) {
            analysis.append("AES-256 ");
        } else if (suite.contains("AES_128")) {
            analysis.append("AES-128 ");
        } else if (suite.contains("3DES")) {
            analysis.append("3DES ");
        } else if (suite.contains("RC4")) {
            analysis.append("RC4 ");
        }
        
        if (suite.contains("GCM")) {
            analysis.append("GCM ");
        } else if (suite.contains("CBC")) {
            analysis.append("CBC ");
        }
        
        if (suite.contains("SHA384")) {
            analysis.append("SHA-384");
        } else if (suite.contains("SHA256")) {
            analysis.append("SHA-256");
        } else if (suite.contains("SHA")) {
            analysis.append("SHA-1");
        } else if (suite.contains("MD5")) {
            analysis.append("MD5");
        }
        
        System.out.println(analysis.toString().trim());
    }
}