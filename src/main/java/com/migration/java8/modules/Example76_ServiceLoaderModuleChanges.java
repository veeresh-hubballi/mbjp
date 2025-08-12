package com.migration.java8.modules;

import java.util.ServiceLoader;
import java.util.Iterator;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: ServiceLoader finds services using META-INF/services files
 * JDK 11 BEHAVIOR: Module system affects service discovery, requires 'uses' and 'provides' declarations
 * 
 * ERROR TYPE: ServiceConfigurationError
 * ERROR MESSAGE: Service provider not accessible, module does not declare usage
 * 
 * MIGRATION FIX: Add 'uses' and 'provides' declarations to module-info.java
 * EFFORT LEVEL: Moderate
 */
public class Example76_ServiceLoaderModuleChanges {
    
    public static void main(String[] args) {
        demonstrateServiceLoaderBehavior();
        explainModuleServiceDeclarations();
        showMigrationExamples();
        demonstrateServiceDiscovery();
    }
    
    private static void demonstrateServiceLoaderBehavior() {
        System.out.println("=== ServiceLoader Behavior Changes ===");
        
        System.out.println("Java 8 ServiceLoader:");
        System.out.println("  • Scans META-INF/services/* files");
        System.out.println("  • Loads all discoverable services");
        System.out.println("  • No explicit declarations needed");
        System.out.println("  • Works with any accessible class");
        
        System.out.println("\nJDK 11+ Module System ServiceLoader:");
        System.out.println("  • Requires 'uses' declaration in module-info.java");
        System.out.println("  • Service providers need 'provides...with' declarations");
        System.out.println("  • Stronger type safety and encapsulation");
        System.out.println("  • Better performance through compile-time resolution");
        
        // Try to demonstrate with common services
        testCommonServices();
    }
    
    private static void testCommonServices() {
        System.out.println("\n=== Testing Common Services ===");
        
        // Test various service types that might be available
        testServiceType("java.nio.file.spi.FileSystemProvider", "File System Providers");
        testServiceType("java.time.chrono.Chronology", "Calendar Systems");
        testServiceType("java.util.spi.LocaleNameProvider", "Locale Name Providers");
        testServiceType("javax.xml.parsers.DocumentBuilderFactory", "XML Parser Factories");
    }
    
    private static void testServiceType(String serviceClassName, String description) {
        System.out.println("\n" + description + " (" + serviceClassName + "):");
        
        try {
            @SuppressWarnings("unchecked")
            Class<Object> serviceClass = (Class<Object>) Class.forName(serviceClassName);
            ServiceLoader<Object> serviceLoader = ServiceLoader.load(serviceClass);
            
            Iterator<Object> iterator = serviceLoader.iterator();
            int count = 0;
            
            while (iterator.hasNext()) {
                try {
                    Object service = iterator.next();
                    count++;
                    System.out.println("  " + count + ": " + service.getClass().getName());
                    
                    // Show module information if available
                    try {
                        Object module = service.getClass().getModule();
                        if (module != null) {
                            String moduleName = (String) module.getClass().getMethod("getName").invoke(module);
                            System.out.println("     Module: " + moduleName);
                        }
                    } catch (Exception e) {
                        // Module info not available
                    }
                    
                } catch (Exception e) {
                    System.out.println("  Error loading service: " + e.getMessage());
                }
            }
            
            if (count == 0) {
                System.out.println("  No services found");
            } else {
                System.out.println("  Total services found: " + count);
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("  Service class not available: " + serviceClassName);
        } catch (Exception e) {
            System.out.println("  Error testing service: " + e.getMessage());
        }
    }
    
    private static void explainModuleServiceDeclarations() {
        System.out.println("\n=== Module Service Declarations ===");
        
        System.out.println("Service Consumer Module (module-info.java):");
        System.out.println("```java");
        System.out.println("module com.myapp.consumer {");
        System.out.println("    uses com.myapi.Service;");
        System.out.println("    // Other module declarations");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nService Provider Module (module-info.java):");
        System.out.println("```java");
        System.out.println("module com.myapp.provider {");
        System.out.println("    requires com.myapi;");
        System.out.println("    provides com.myapi.Service");
        System.out.println("        with com.myapp.provider.ServiceImpl;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nService Interface Module (module-info.java):");
        System.out.println("```java");
        System.out.println("module com.myapi {");
        System.out.println("    exports com.myapi;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nKey declarations:");
        System.out.println("  • 'uses' - declares that module uses a service");
        System.out.println("  • 'provides...with' - declares service implementation");
        System.out.println("  • 'exports' - makes service interface accessible");
        System.out.println("  • 'requires' - depends on module containing service interface");
        
        showServicePatterns();
    }
    
    private static void showServicePatterns() {
        System.out.println("\n=== Common Service Patterns ===");
        
        System.out.println("1. Single Provider:");
        System.out.println("   provides com.myapi.Logger with com.myapp.ConsoleLogger;");
        
        System.out.println("\n2. Multiple Providers:");
        System.out.println("   provides com.myapi.Parser");
        System.out.println("       with com.myapp.JsonParser,");
        System.out.println("            com.myapp.XmlParser;");
        
        System.out.println("\n3. Conditional Providers:");
        System.out.println("   // Provider only available if optional dependency present");
        System.out.println("   requires static com.optional.lib;");
        System.out.println("   provides com.myapi.Service with com.myapp.OptionalServiceImpl;");
        
        System.out.println("\n4. Factory Pattern:");
        System.out.println("   provides com.myapi.ServiceFactory with com.myapp.ServiceFactoryImpl;");
        
        System.out.println("\n5. Plugin Architecture:");
        System.out.println("   uses com.myapp.Plugin;");
        System.out.println("   // Multiple plugin modules can provide implementations");
    }
    
    private static void showMigrationExamples() {
        System.out.println("\n=== Migration Examples ===");
        
        System.out.println("BEFORE (Java 8 - META-INF/services approach):");
        System.out.println("\nFile: META-INF/services/com.myapi.Service");
        System.out.println("com.myapp.ServiceImpl");
        System.out.println("com.myapp.AnotherServiceImpl");
        
        System.out.println("\nJava code:");
        System.out.println("```java");
        System.out.println("ServiceLoader<Service> loader = ServiceLoader.load(Service.class);");
        System.out.println("for (Service service : loader) {");
        System.out.println("    // Use service");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nAFTER (JDK 11+ - Module System):");
        System.out.println("\nConsumer module-info.java:");
        System.out.println("```java");
        System.out.println("module com.myapp.consumer {");
        System.out.println("    requires com.myapi;");
        System.out.println("    uses com.myapi.Service;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nProvider module-info.java:");
        System.out.println("```java");
        System.out.println("module com.myapp.provider {");
        System.out.println("    requires com.myapi;");
        System.out.println("    provides com.myapi.Service");
        System.out.println("        with com.myapp.ServiceImpl,");
        System.out.println("             com.myapp.AnotherServiceImpl;");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nJava code (unchanged):");
        System.out.println("```java");
        System.out.println("ServiceLoader<Service> loader = ServiceLoader.load(Service.class);");
        System.out.println("for (Service service : loader) {");
        System.out.println("    // Use service - same as before");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nBenefits of module approach:");
        System.out.println("  ✓ Compile-time verification of service declarations");
        System.out.println("  ✓ Better encapsulation and security");
        System.out.println("  ✓ Improved performance through static analysis");
        System.out.println("  ✓ Clear dependency relationships");
    }
    
    private static void demonstrateServiceDiscovery() {
        System.out.println("\n=== Service Discovery Behavior ===");
        
        System.out.println("Module system service discovery rules:");
        System.out.println("  1. Only services declared with 'uses' are discoverable");
        System.out.println("  2. Providers must be declared with 'provides...with'");
        System.out.println("  3. Provider implementations must be accessible");
        System.out.println("  4. Service interfaces must be exported");
        
        System.out.println("\nClasspath vs Module path behavior:");
        System.out.println("  Classpath: Traditional META-INF/services discovery");
        System.out.println("  Module path: Module declarations take precedence");
        System.out.println("  Mixed: Both approaches can coexist");
        
        System.out.println("\nCommon migration issues:");
        System.out.println("  ✗ Missing 'uses' declarations");
        System.out.println("  ✗ Provider not accessible from consumer module");
        System.out.println("  ✗ Service interface not exported");
        System.out.println("  ✗ Provider implementation in wrong module");
        
        showDebuggingTips();
    }
    
    private static void showDebuggingTips() {
        System.out.println("\n=== Service Loading Debugging ===");
        
        System.out.println("Debug ServiceLoader issues:");
        
        System.out.println("\n1. Enable verbose service loader logging:");
        System.out.println("   -Djava.util.logging.config.file=logging.properties");
        System.out.println("   Add: java.util.ServiceLoader.level=FINE");
        
        System.out.println("\n2. Check module declarations:");
        System.out.println("   java --describe-module com.myapp.consumer");
        System.out.println("   java --describe-module com.myapp.provider");
        
        System.out.println("\n3. Verify service declarations:");
        System.out.println("   jdeps --module-path mods --check com.myapp.consumer");
        
        System.out.println("\n4. List available services:");
        System.out.println("```java");
        System.out.println("ServiceLoader<MyService> loader = ServiceLoader.load(MyService.class);");
        System.out.println("System.out.println(\"Available services:\");");
        System.out.println("loader.stream()");
        System.out.println("    .map(ServiceLoader.Provider::type)");
        System.out.println("    .forEach(System.out::println);");
        System.out.println("```");
        
        System.out.println("\n5. Test service instantiation:");
        System.out.println("```java");
        System.out.println("try {");
        System.out.println("    ServiceLoader<MyService> loader = ServiceLoader.load(MyService.class);");
        System.out.println("    for (MyService service : loader) {");
        System.out.println("        System.out.println(\"Loaded: \" + service.getClass().getName());");
        System.out.println("    }");
        System.out.println("} catch (ServiceConfigurationError e) {");
        System.out.println("    System.err.println(\"Service loading failed: \" + e.getMessage());");
        System.out.println("    e.printStackTrace();");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nBest practices:");
        System.out.println("  • Test service loading in both module and classpath modes");
        System.out.println("  • Use ServiceLoader.Provider.type() for lazy loading");
        System.out.println("  • Handle ServiceConfigurationError appropriately");
        System.out.println("  • Document service contracts clearly");
        System.out.println("  • Consider using Optional<T> for optional services");
        System.out.println("  • Test with different module path configurations");
    }
}