package com.migration.java8.security;

import java.security.cert.*;
import java.security.KeyStore;
import javax.net.ssl.*;
import java.io.ByteArrayInputStream;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: More lenient certificate validation and weaker algorithms accepted
 * JDK 11 BEHAVIOR: Stricter certificate validation, weak signature algorithms rejected
 * 
 * ERROR TYPE: CertificateException
 * ERROR MESSAGE: Algorithm constraints check failed on signature/keysize
 * 
 * MIGRATION FIX: Update certificates to use stronger algorithms (SHA-256, RSA-2048+)
 * EFFORT LEVEL: Moderate
 */
public class Example43_CertificateValidation {
    
    public static void main(String[] args) {
        testCertificateFactory();
        testCertificateValidation();
        testTrustManagerBehavior();
        testCertPathValidation();
    }
    
    private static void testCertificateFactory() {
        System.out.println("=== Certificate Factory Test ===");
        
        try {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            System.out.println("Certificate factory created: " + cf.getProvider().getName());
            
            // Test with a simple self-signed certificate (PEM format)
            String certPEM = 
                "-----BEGIN CERTIFICATE-----\n" +
                "MIIBkTCB+wIJAL7J7Z5U5Z5OMA0GCSqGSIb3DQEBCwUAMBQxEjAQBgNVBAMTCWxv\n" +
                "Y2FsaG9zdDAeFw0yMzAxMDEwMDAwMDBaFw0yNDAxMDEwMDAwMDBaMBQxEjAQBgNV\n" +
                "BAMTCWxvY2FsaG9zdDBcMA0GCSqGSIb3DQEBAQUAA0sAMEgCQQC5Z5Z5Z5Z5Z5Z5\n" +
                "Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5\n" +
                "Z5Z5AgMBAAEwDQYJKoZIhvcNAQELBQADQQA5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5\n" +
                "Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5\n" +
                "-----END CERTIFICATE-----";
            
            try {
                ByteArrayInputStream certStream = new ByteArrayInputStream(certPEM.getBytes());
                X509Certificate cert = (X509Certificate) cf.generateCertificate(certStream);
                
                System.out.println("✓ Certificate parsed successfully");
                System.out.println("Subject: " + cert.getSubjectDN());
                System.out.println("Issuer: " + cert.getIssuerDN());
                System.out.println("Signature Algorithm: " + cert.getSigAlgName());
                System.out.println("Key Algorithm: " + cert.getPublicKey().getAlgorithm());
                System.out.println("Key Size: " + getKeySize(cert.getPublicKey()));
                
                // Check validity
                try {
                    cert.checkValidity();
                    System.out.println("✓ Certificate is valid (time-wise)");
                } catch (CertificateExpiredException e) {
                    System.out.println("✗ Certificate expired: " + e.getMessage());
                } catch (CertificateNotYetValidException e) {
                    System.out.println("✗ Certificate not yet valid: " + e.getMessage());
                }
                
            } catch (Exception e) {
                System.out.println("✗ Failed to parse certificate: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.out.println("Certificate factory test failed: " + e.getMessage());
        }
    }
    
    private static void testCertificateValidation() {
        System.out.println("\n=== Certificate Validation Test ===");
        
        try {
            // Test default trust store
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(
                TrustManagerFactory.getDefaultAlgorithm());
            tmf.init((KeyStore) null); // Use default trust store
            
            TrustManager[] trustManagers = tmf.getTrustManagers();
            System.out.println("Trust managers count: " + trustManagers.length);
            
            for (TrustManager tm : trustManagers) {
                System.out.println("Trust manager type: " + tm.getClass().getName());
                
                if (tm instanceof X509TrustManager) {
                    X509TrustManager x509tm = (X509TrustManager) tm;
                    X509Certificate[] acceptedIssuers = x509tm.getAcceptedIssuers();
                    System.out.println("Accepted issuers count: " + acceptedIssuers.length);
                    
                    // Show first few issuers
                    for (int i = 0; i < Math.min(3, acceptedIssuers.length); i++) {
                        X509Certificate issuer = acceptedIssuers[i];
                        System.out.println("  Issuer " + i + ": " + issuer.getSubjectDN());
                        System.out.println("    Algorithm: " + issuer.getSigAlgName());
                    }
                }
            }
            
        } catch (Exception e) {
            System.out.println("Certificate validation test failed: " + e.getMessage());
        }
    }
    
    private static void testTrustManagerBehavior() {
        System.out.println("\n=== Trust Manager Behavior ===");
        
        try {
            // Create custom trust manager that logs validation attempts
            X509TrustManager customTrustManager = new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) 
                        throws CertificateException {
                    System.out.println("Checking client certificate chain:");
                    logCertificateChain(chain, authType);
                }
                
                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) 
                        throws CertificateException {
                    System.out.println("Checking server certificate chain:");
                    logCertificateChain(chain, authType);
                    
                    // Delegate to default trust manager for actual validation
                    try {
                        TrustManagerFactory tmf = TrustManagerFactory.getInstance(
                            TrustManagerFactory.getDefaultAlgorithm());
                        tmf.init((KeyStore) null);
                        
                        X509TrustManager defaultTM = null;
                        for (TrustManager tm : tmf.getTrustManagers()) {
                            if (tm instanceof X509TrustManager) {
                                defaultTM = (X509TrustManager) tm;
                                break;
                            }
                        }
                        
                        if (defaultTM != null) {
                            defaultTM.checkServerTrusted(chain, authType);
                            System.out.println("✓ Certificate chain validation passed");
                        }
                        
                    } catch (Exception e) {
                        System.out.println("✗ Certificate chain validation failed: " + e.getMessage());
                        throw new CertificateException("Validation failed", e);
                    }
                }
                
                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
                
                private void logCertificateChain(X509Certificate[] chain, String authType) {
                    System.out.println("  Auth type: " + authType);
                    System.out.println("  Chain length: " + chain.length);
                    
                    for (int i = 0; i < chain.length; i++) {
                        X509Certificate cert = chain[i];
                        System.out.println("  Cert " + i + ":");
                        System.out.println("    Subject: " + cert.getSubjectDN());
                        System.out.println("    Issuer: " + cert.getIssuerDN());
                        System.out.println("    Signature: " + cert.getSigAlgName());
                        System.out.println("    Key: " + cert.getPublicKey().getAlgorithm() + 
                                          " (" + getKeySize(cert.getPublicKey()) + " bits)");
                    }
                }
            };
            
            System.out.println("Custom trust manager created");
            
        } catch (Exception e) {
            System.out.println("Trust manager behavior test failed: " + e.getMessage());
        }
    }
    
    private static void testCertPathValidation() {
        System.out.println("\n=== Certificate Path Validation ===");
        
        try {
            // Get certificate path validator
            CertPathValidator validator = CertPathValidator.getInstance("PKIX");
            System.out.println("Certificate path validator: " + validator.getAlgorithm());
            
            // Test with empty parameters (would need real certificates for full test)
            PKIXParameters params = new PKIXParameters(KeyStore.getInstance(KeyStore.getDefaultType()));
            System.out.println("PKIX parameters created");
            
            // Show disabled algorithms
            String disabledAlgorithms = java.security.Security.getProperty("jdk.certpath.disabledAlgorithms");
            if (disabledAlgorithms != null) {
                System.out.println("Disabled certificate algorithms:");
                String[] algorithms = disabledAlgorithms.split(",");
                for (String algorithm : algorithms) {
                    System.out.println("  " + algorithm.trim());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Certificate path validation test failed: " + e.getMessage());
        }
    }
    
    private static int getKeySize(java.security.PublicKey key) {
        if (key instanceof java.security.interfaces.RSAPublicKey) {
            return ((java.security.interfaces.RSAPublicKey) key).getModulus().bitLength();
        } else if (key instanceof java.security.interfaces.DSAPublicKey) {
            return ((java.security.interfaces.DSAPublicKey) key).getParams().getP().bitLength();
        } else if (key instanceof java.security.interfaces.ECPublicKey) {
            return ((java.security.interfaces.ECPublicKey) key).getParams().getOrder().bitLength();
        }
        return -1; // Unknown
    }
}