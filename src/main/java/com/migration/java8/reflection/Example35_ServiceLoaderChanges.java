package com.migration.java8.reflection;

import java.util.ServiceLoader;
import java.util.Iterator;
import javax.script.ScriptEngineFactory;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: ServiceLoader works with classpath-based service discovery
 * JDK 11 BEHAVIOR: ServiceLoader behavior changed with module system
 * 
 * ERROR TYPE: ServiceConfigurationError
 * ERROR MESSAGE: Service providers may not be found due to module restrictions
 * 
 * MIGRATION FIX: Properly configure module-path and service declarations
 * EFFORT LEVEL: Moderate
 */
public class Example35_ServiceLoaderChanges {
    
    public static void main(String[] args) {
        testScriptEngineServices();
        testCustomServiceLoading();
        testServiceLoaderIteration();
    }
    
    private static void testScriptEngineServices() {
        System.out.println("=== Script Engine Service Loading ===");
        
        try {
            ServiceLoader<ScriptEngineFactory> serviceLoader = 
                ServiceLoader.load(ScriptEngineFactory.class);
            
            System.out.println("ServiceLoader created for ScriptEngineFactory");
            
            // Test iteration
            Iterator<ScriptEngineFactory> iterator = serviceLoader.iterator();
            int count = 0;
            
            while (iterator.hasNext()) {
                try {
                    ScriptEngineFactory factory = iterator.next();
                    count++;
                    
                    System.out.println("Found factory " + count + ":");
                    System.out.println("  Engine Name: " + factory.getEngineName());
                    System.out.println("  Engine Version: " + factory.getEngineVersion());
                    System.out.println("  Language Name: " + factory.getLanguageName());
                    System.out.println("  Language Version: " + factory.getLanguageVersion());
                    System.out.println("  Extensions: " + factory.getExtensions());
                    System.out.println("  MIME Types: " + factory.getMimeTypes());
                    System.out.println("  Names: " + factory.getNames());
                    
                } catch (Exception e) {
                    System.out.println("Error loading factory " + count + ": " + e.getMessage());
                }
            }
            
            if (count == 0) {
                System.out.println("No ScriptEngineFactory services found");
                System.out.println("This may indicate module system restrictions");
            } else {
                System.out.println("Total factories found: " + count);
            }
            
        } catch (Exception e) {
            System.out.println("Failed to load ScriptEngineFactory services: " + e.getMessage());
        }
    }
    
    private static void testCustomServiceLoading() {
        System.out.println("\n=== Custom Service Loading ===");
        
        // Test loading a custom service interface
        try {
            ServiceLoader<CustomService> serviceLoader = 
                ServiceLoader.load(CustomService.class);
            
            System.out.println("ServiceLoader created for CustomService");
            
            boolean foundServices = false;
            for (CustomService service : serviceLoader) {
                foundServices = true;
                System.out.println("Found custom service: " + service.getClass().getName());
                System.out.println("Service description: " + service.getDescription());
                System.out.println("Service version: " + service.getVersion());
            }
            
            if (!foundServices) {
                System.out.println("No CustomService implementations found");
            }
            
        } catch (Exception e) {
            System.out.println("Failed to load CustomService: " + e.getMessage());
        }
    }
    
    private static void testServiceLoaderIteration() {
        System.out.println("\n=== ServiceLoader Iteration Patterns ===");
        
        ServiceLoader<ScriptEngineFactory> serviceLoader = 
            ServiceLoader.load(ScriptEngineFactory.class);
        
        // Test different iteration methods
        System.out.println("Method 1: Enhanced for loop");
        int count1 = 0;
        try {
            for (ScriptEngineFactory factory : serviceLoader) {
                count1++;
                System.out.println("  Factory " + count1 + ": " + factory.getEngineName());
            }
        } catch (Exception e) {
            System.out.println("  Enhanced for loop failed: " + e.getMessage());
        }
        
        System.out.println("\nMethod 2: Iterator");
        int count2 = 0;
        try {
            Iterator<ScriptEngineFactory> iterator = serviceLoader.iterator();
            while (iterator.hasNext()) {
                ScriptEngineFactory factory = iterator.next();
                count2++;
                System.out.println("  Factory " + count2 + ": " + factory.getEngineName());
            }
        } catch (Exception e) {
            System.out.println("  Iterator failed: " + e.getMessage());
        }
        
        System.out.println("\nMethod 3: Stream (JDK 9+)");
        try {
            // serviceLoader.stream() - available in JDK 9+
            // long count3 = serviceLoader.stream().count();
            // System.out.println("  Stream count: " + count3);
            System.out.println("  Stream method not available in Java 8");
        } catch (Exception e) {
            System.out.println("  Stream method failed: " + e.getMessage());
        }
        
        // Test reload
        System.out.println("\nTesting reload:");
        serviceLoader.reload();
        System.out.println("ServiceLoader reloaded");
        
        int count4 = 0;
        for (ScriptEngineFactory factory : serviceLoader) {
            count4++;
        }
        System.out.println("After reload, found " + count4 + " factories");
    }
    
    // Custom service interface for testing
    public interface CustomService {
        String getDescription();
        double getVersion();
    }
    
    // Sample implementation (would normally be in separate JAR with META-INF/services)
    public static class SampleCustomService implements CustomService {
        @Override
        public String getDescription() {
            return "Sample custom service implementation";
        }
        
        @Override
        public double getVersion() {
            return 1.0;
        }
    }
    
    // Migration strategies (commented out)
    /*
    // Strategy 1: Create proper service provider configuration
    // File: META-INF/services/com.migration.java8.reflection.Example35_ServiceLoaderChanges$CustomService
    // Content: com.migration.java8.reflection.Example35_ServiceLoaderChanges$SampleCustomService
    
    // Strategy 2: Use module-info.java for module-based services
    // module com.migration.java8 {
    //     provides CustomService with SampleCustomService;
    //     uses CustomService;
    // }
    
    // Strategy 3: Check service availability before use
    public static boolean hasScriptEngines() {
        ServiceLoader<ScriptEngineFactory> loader = ServiceLoader.load(ScriptEngineFactory.class);
        return loader.iterator().hasNext();
    }
    
    // Strategy 4: Fallback service loading
    public static void loadServicesWithFallback() {
        ServiceLoader<ScriptEngineFactory> loader = ServiceLoader.load(ScriptEngineFactory.class);
        
        if (!loader.iterator().hasNext()) {
            // Try with context class loader
            ClassLoader contextCL = Thread.currentThread().getContextClassLoader();
            loader = ServiceLoader.load(ScriptEngineFactory.class, contextCL);
        }
        
        if (!loader.iterator().hasNext()) {
            System.out.println("No services found, using hardcoded alternatives");
            // Use known implementations directly
        }
    }
    
    // Strategy 5: Service provider factory pattern
    public static class ServiceProviderFactory {
        public static <T> ServiceLoader<T> createLoader(Class<T> serviceClass) {
            try {
                return ServiceLoader.load(serviceClass);
            } catch (Exception e) {
                System.out.println("ServiceLoader failed: " + e.getMessage());
                // Return empty service loader or throw exception
                return ServiceLoader.load(serviceClass, ClassLoader.getSystemClassLoader());
            }
        }
    }
    
    // Strategy 6: Manual service discovery
    public static void manualServiceDiscovery() {
        try {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            java.util.Enumeration<java.net.URL> resources = 
                cl.getResources("META-INF/services/javax.script.ScriptEngineFactory");
            
            while (resources.hasMoreElements()) {
                java.net.URL resource = resources.nextElement();
                System.out.println("Found service configuration: " + resource);
                
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(resource.openStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (!line.isEmpty() && !line.startsWith("#")) {
                            System.out.println("  Service provider: " + line);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Manual discovery failed: " + e.getMessage());
        }
    }
    */
}