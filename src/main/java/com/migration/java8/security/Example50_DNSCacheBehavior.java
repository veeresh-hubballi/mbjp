package com.migration.java8.security;

import java.net.InetAddress;
import java.security.Security;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: DNS cache behavior with different default timeouts
 * JDK 11 BEHAVIOR: Updated DNS cache behavior and security properties
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different DNS resolution timing and caching behavior
 * 
 * MIGRATION FIX: Adjust DNS cache settings if application depends on specific behavior
 * EFFORT LEVEL: Simple
 */
public class Example50_DNSCacheBehavior {
    
    public static void main(String[] args) {
        testDNSCacheProperties();
        testDNSResolution();
        testDNSCacheTiming();
        demonstrateDNSConfiguration();
    }
    
    private static void testDNSCacheProperties() {
        System.out.println("=== DNS Cache Properties ===");
        
        // Key DNS-related security properties
        String[] dnsProperties = {
            "networkaddress.cache.ttl",
            "networkaddress.cache.negative.ttl", 
            "sun.net.useExclusiveBind",
            "java.net.preferIPv4Stack",
            "java.net.preferIPv6Addresses"
        };
        
        System.out.println("Current DNS-related properties:");
        for (String property : dnsProperties) {
            String value = Security.getProperty(property);
            if (value == null) {
                value = System.getProperty(property);
            }
            System.out.println("  " + property + ": " + (value != null ? value : "(default)"));
        }
        
        // Show system properties
        System.out.println("\nSystem DNS properties:");
        System.out.println("  java.net.preferIPv4Stack: " + System.getProperty("java.net.preferIPv4Stack"));
        System.out.println("  java.net.preferIPv6Addresses: " + System.getProperty("java.net.preferIPv6Addresses"));
    }
    
    private static void testDNSResolution() {
        System.out.println("\n=== DNS Resolution Test ===");
        
        String[] testHosts = {
            "localhost",
            "google.com", 
            "github.com",
            "nonexistent.example.invalid"
        };
        
        for (String host : testHosts) {
            try {
                long startTime = System.currentTimeMillis();
                InetAddress[] addresses = InetAddress.getAllByName(host);
                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;
                
                System.out.println("Host: " + host);
                System.out.println("  Resolution time: " + duration + " ms");
                System.out.println("  Addresses found: " + addresses.length);
                
                for (int i = 0; i < Math.min(3, addresses.length); i++) {
                    InetAddress addr = addresses[i];
                    System.out.println("    " + (i + 1) + ": " + addr.getHostAddress() + 
                                     " (" + addr.getClass().getSimpleName() + ")");
                }
                
                // Test reverse lookup
                if (addresses.length > 0) {
                    try {
                        String hostname = addresses[0].getCanonicalHostName();
                        System.out.println("  Canonical name: " + hostname);
                    } catch (Exception e) {
                        System.out.println("  Reverse lookup failed: " + e.getMessage());
                    }
                }
                
            } catch (Exception e) {
                System.out.println("Host: " + host);
                System.out.println("  ✗ Resolution failed: " + e.getMessage());
            }
            System.out.println();
        }
    }
    
    private static void testDNSCacheTiming() {
        System.out.println("=== DNS Cache Timing Test ===");
        
        String testHost = "google.com";
        int iterations = 3;
        
        System.out.println("Testing DNS cache with " + testHost + " (" + iterations + " iterations):");
        
        for (int i = 1; i <= iterations; i++) {
            try {
                long startTime = System.nanoTime();
                InetAddress address = InetAddress.getByName(testHost);
                long endTime = System.nanoTime();
                long durationNs = endTime - startTime;
                long durationMs = durationNs / 1_000_000;
                
                System.out.println("  Iteration " + i + ":");
                System.out.println("    Time: " + durationMs + " ms (" + durationNs + " ns)");
                System.out.println("    Address: " + address.getHostAddress());
                
                if (i == 1) {
                    System.out.println("    (First lookup - may include network delay)");
                } else {
                    System.out.println("    (Subsequent lookup - should use cache if enabled)");
                }
                
                // Small delay between iterations
                Thread.sleep(100);
                
            } catch (Exception e) {
                System.out.println("  Iteration " + i + " failed: " + e.getMessage());
            }
        }
        
        // Test negative caching
        System.out.println("\nTesting negative DNS caching:");
        String invalidHost = "definitely.does.not.exist.invalid";
        
        for (int i = 1; i <= 2; i++) {
            try {
                long startTime = System.nanoTime();
                InetAddress.getByName(invalidHost);
                long endTime = System.nanoTime();
                long durationMs = (endTime - startTime) / 1_000_000;
                
                System.out.println("  Attempt " + i + ": Unexpected success in " + durationMs + " ms");
                
            } catch (Exception e) {
                long startTime = System.nanoTime();
                long endTime = System.nanoTime();
                long durationMs = (endTime - startTime) / 1_000_000;
                
                System.out.println("  Attempt " + i + ": Failed as expected in " + durationMs + " ms");
                System.out.println("    Error: " + e.getClass().getSimpleName());
                
                if (i == 1) {
                    System.out.println("    (First failure - network lookup)");
                } else {
                    System.out.println("    (Second failure - should use negative cache)");
                }
            }
            
            if (i == 1) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
    
    private static void demonstrateDNSConfiguration() {
        System.out.println("\n=== DNS Configuration Options ===");
        
        System.out.println("Key DNS cache settings and their effects:");
        
        System.out.println("\n1. networkaddress.cache.ttl (positive cache TTL):");
        System.out.println("   - Default: 30 seconds (may vary by JDK version)");
        System.out.println("   - -1: Cache forever (not recommended for production)");
        System.out.println("   - 0: No caching");
        System.out.println("   - >0: Cache for specified seconds");
        
        System.out.println("\n2. networkaddress.cache.negative.ttl (negative cache TTL):");
        System.out.println("   - Default: 10 seconds");
        System.out.println("   - 0: No negative caching");
        System.out.println("   - >0: Cache failures for specified seconds");
        
        System.out.println("\n3. Configuration methods:");
        System.out.println("   a) System properties:");
        System.out.println("      -Dnetworkaddress.cache.ttl=60");
        System.out.println("      -Dnetworkaddress.cache.negative.ttl=5");
        
        System.out.println("   b) Security properties file:");
        System.out.println("      Edit java.security file in JDK installation");
        
        System.out.println("   c) Programmatic (limited effect):");
        System.out.println("      Security.setProperty(\"networkaddress.cache.ttl\", \"60\")");
        
        // Demonstrate programmatic configuration attempt
        try {
            String originalTTL = Security.getProperty("networkaddress.cache.ttl");
            System.out.println("\nCurrent cache TTL: " + originalTTL);
            
            // This may not take effect for already initialized DNS cache
            Security.setProperty("networkaddress.cache.ttl", "60");
            String newTTL = Security.getProperty("networkaddress.cache.ttl");
            System.out.println("Updated cache TTL: " + newTTL);
            
            System.out.println("Note: Programmatic changes may not affect existing cache");
            
        } catch (Exception e) {
            System.out.println("Could not modify DNS cache settings: " + e.getMessage());
        }
        
        System.out.println("\n4. Migration considerations:");
        System.out.println("   - Test applications with different DNS cache settings");
        System.out.println("   - Consider network topology and DNS server changes");
        System.out.println("   - Monitor DNS resolution performance");
        System.out.println("   - Be aware of security implications of long cache times");
    }
}