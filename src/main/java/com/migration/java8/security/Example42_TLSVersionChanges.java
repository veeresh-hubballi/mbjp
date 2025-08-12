package com.migration.java8.security;

import javax.net.ssl.*;
import java.security.SecureRandom;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: TLS 1.0 and 1.1 enabled by default
 * JDK 11 BEHAVIOR: TLS 1.0 and 1.1 disabled by default, TLS 1.2+ required
 * 
 * ERROR TYPE: SSLHandshakeException
 * ERROR MESSAGE: No appropriate protocol (protocol is disabled or cipher suites are inappropriate)
 * 
 * MIGRATION FIX: Use TLS 1.2 or higher, update client/server configurations
 * EFFORT LEVEL: Moderate
 */
public class Example42_TLSVersionChanges {
    
    public static void main(String[] args) {
        testSSLContextCreation();
        testSupportedProtocols();
        testSSLSocketProtocols();
        testHttpsConnection();
    }
    
    private static void testSSLContextCreation() {
        System.out.println("=== SSL Context Creation ===");
        
        String[] protocols = {"SSL", "SSLv3", "TLS", "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        
        for (String protocol : protocols) {
            try {
                SSLContext context = SSLContext.getInstance(protocol);
                context.init(null, null, new SecureRandom());
                
                System.out.println("✓ " + protocol + " context created successfully");
                
                // Get supported protocols
                SSLParameters params = context.getDefaultSSLParameters();
                String[] supportedProtocols = params.getProtocols();
                if (supportedProtocols != null && supportedProtocols.length > 0) {
                    System.out.println("  Default protocols: " + String.join(", ", supportedProtocols));
                } else {
                    System.out.println("  No default protocols specified");
                }
                
            } catch (Exception e) {
                System.out.println("✗ " + protocol + " context failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }
    }
    
    private static void testSupportedProtocols() {
        System.out.println("\n=== Supported Protocols Analysis ===");
        
        try {
            SSLContext defaultContext = SSLContext.getDefault();
            System.out.println("Default SSL context: " + defaultContext.getProtocol());
            
            SSLSocketFactory factory = defaultContext.getSocketFactory();
            String[] defaultCipherSuites = factory.getDefaultCipherSuites();
            String[] supportedCipherSuites = factory.getSupportedCipherSuites();
            
            System.out.println("Default cipher suites count: " + defaultCipherSuites.length);
            System.out.println("Supported cipher suites count: " + supportedCipherSuites.length);
            
            // Show first few default cipher suites
            System.out.println("First 5 default cipher suites:");
            for (int i = 0; i < Math.min(5, defaultCipherSuites.length); i++) {
                System.out.println("  " + defaultCipherSuites[i]);
            }
            
            // Check for weak cipher suites
            System.out.println("\nChecking for weak cipher suites:");
            int weakCount = 0;
            for (String suite : defaultCipherSuites) {
                if (suite.contains("_NULL_") || suite.contains("_EXPORT_") || 
                    suite.contains("_DES_") || suite.contains("_RC4_")) {
                    System.out.println("  WEAK: " + suite);
                    weakCount++;
                }
            }
            if (weakCount == 0) {
                System.out.println("  No obviously weak cipher suites in default set");
            }
            
        } catch (Exception e) {
            System.out.println("Failed to analyze protocols: " + e.getMessage());
        }
    }
    
    private static void testSSLSocketProtocols() {
        System.out.println("\n=== SSL Socket Protocol Test ===");
        
        try {
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            
            // Create socket without connecting
            SSLSocket socket = (SSLSocket) factory.createSocket();
            
            String[] supportedProtocols = socket.getSupportedProtocols();
            String[] enabledProtocols = socket.getEnabledProtocols();
            
            System.out.println("Supported protocols:");
            for (String protocol : supportedProtocols) {
                System.out.println("  " + protocol);
            }
            
            System.out.println("\nEnabled protocols by default:");
            for (String protocol : enabledProtocols) {
                System.out.println("  " + protocol);
            }
            
            // Try to enable older TLS versions
            System.out.println("\nTesting protocol enablement:");
            
            String[] testProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
            for (String protocol : testProtocols) {
                try {
                    socket.setEnabledProtocols(new String[]{protocol});
                    System.out.println("✓ " + protocol + " can be enabled");
                } catch (Exception e) {
                    System.out.println("✗ " + protocol + " cannot be enabled: " + e.getMessage());
                }
            }
            
            socket.close();
            
        } catch (Exception e) {
            System.out.println("SSL socket test failed: " + e.getMessage());
        }
    }
    
    private static void testHttpsConnection() {
        System.out.println("\n=== HTTPS Connection Test ===");
        
        // Test connection to servers with different TLS versions
        String[] testUrls = {
            "https://www.google.com",
            "https://github.com",
            "https://httpbin.org/get"
        };
        
        for (String url : testUrls) {
            try {
                System.out.println("Testing connection to: " + url);
                
                java.net.URL httpsUrl = new java.net.URL(url);
                javax.net.ssl.HttpsURLConnection connection = 
                    (javax.net.ssl.HttpsURLConnection) httpsUrl.openConnection();
                
                // Set connection properties
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                
                // Get SSL session info
                connection.connect();
                SSLSession session = connection.getSSLSession();
                
                System.out.println("  ✓ Connection successful");
                System.out.println("  Protocol: " + session.getProtocol());
                System.out.println("  Cipher Suite: " + session.getCipherSuite());
                System.out.println("  Response Code: " + connection.getResponseCode());
                
                connection.disconnect();
                
            } catch (javax.net.ssl.SSLHandshakeException e) {
                System.out.println("  ✗ SSL Handshake failed: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("  ✗ Connection failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }
    }
    
    // Migration strategies (commented out)
    /*
    // Strategy 1: Enable older TLS versions via system properties (NOT RECOMMENDED)
    // System.setProperty("jdk.tls.disabledAlgorithms", "");
    // System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2,TLSv1.3");
    
    // Strategy 2: Configure specific TLS version for connections
    public static void configureSecureTLS() throws Exception {
        SSLContext context = SSLContext.getInstance("TLSv1.2");
        context.init(null, null, new SecureRandom());
        
        HttpsURLConnection.setDefaultSSLSocketFactory(context.getSocketFactory());
        
        // Now all HTTPS connections will use TLS 1.2
    }
    
    // Strategy 3: Create custom SSL socket factory
    public static class SecureSSLSocketFactory extends SSLSocketFactory {
        private SSLSocketFactory factory;
        
        public SecureSSLSocketFactory() throws Exception {
            SSLContext context = SSLContext.getInstance("TLSv1.2");
            context.init(null, null, new SecureRandom());
            this.factory = context.getSocketFactory();
        }
        
        @Override
        public Socket createSocket(String host, int port) throws IOException {
            SSLSocket socket = (SSLSocket) factory.createSocket(host, port);
            socket.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
            return socket;
        }
        
        // Implement other required methods...
    }
    
    // Strategy 4: Check and enforce minimum TLS version
    public static void enforceMinimumTLSVersion(String minVersion) {
        try {
            SSLContext context = SSLContext.getDefault();
            SSLParameters params = context.getDefaultSSLParameters();
            String[] protocols = params.getProtocols();
            
            if (protocols != null) {
                for (String protocol : protocols) {
                    if (protocol.equals("TLSv1") || protocol.equals("TLSv1.1")) {
                        System.out.println("WARNING: Weak TLS version enabled: " + protocol);
                    }
                }
            }
            
            // Set minimum version
            params.setProtocols(new String[]{minVersion});
            
        } catch (Exception e) {
            System.out.println("Failed to enforce TLS version: " + e.getMessage());
        }
    }
    
    // Strategy 5: TLS version detection utility
    public static class TLSVersionDetector {
        public static String detectServerTLSVersion(String hostname, int port) {
            String[] protocols = {"TLSv1.3", "TLSv1.2", "TLSv1.1", "TLSv1"};
            
            for (String protocol : protocols) {
                try {
                    SSLContext context = SSLContext.getInstance(protocol);
                    context.init(null, null, new SecureRandom());
                    
                    SSLSocketFactory factory = context.getSocketFactory();
                    SSLSocket socket = (SSLSocket) factory.createSocket(hostname, port);
                    socket.setEnabledProtocols(new String[]{protocol});
                    
                    socket.startHandshake();
                    String negotiatedProtocol = socket.getSession().getProtocol();
                    socket.close();
                    
                    return negotiatedProtocol;
                    
                } catch (Exception e) {
                    // Try next protocol
                }
            }
            
            return "Unknown";
        }
    }
    
    // Strategy 6: Migration checklist
    public static void migrationChecklist() {
        System.out.println("TLS Migration Checklist:");
        System.out.println("1. Update all clients to support TLS 1.2+");
        System.out.println("2. Update all servers to disable TLS 1.0/1.1");
        System.out.println("3. Test all HTTPS connections");
        System.out.println("4. Update cipher suite configurations");
        System.out.println("5. Review certificate compatibility");
        System.out.println("6. Update load balancers and proxies");
        System.out.println("7. Monitor for connection failures");
    }
    */
}