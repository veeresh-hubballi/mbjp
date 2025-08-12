package com.migration.java8.xml;

import javax.xml.soap.*;
import javax.xml.ws.Service;
import javax.xml.ws.Dispatch;
import javax.xml.ws.handler.MessageContext;
import javax.xml.namespace.QName;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.net.URL;
import java.util.Iterator;

/**
 * BREAKING CHANGE TYPE: Module/Deprecated
 * 
 * JAVA 8 BEHAVIOR: JAX-WS and SOAP APIs included in JDK by default
 * JDK 11 BEHAVIOR: JAX-WS APIs removed from JDK, must be added as dependencies
 * 
 * ERROR TYPE: ClassNotFoundException, NoClassDefFoundError
 * ERROR MESSAGE: javax.xml.ws classes not found, javax.xml.soap classes not found
 * 
 * MIGRATION FIX: Add JAX-WS dependencies, update web service configurations
 * EFFORT LEVEL: High
 */
public class Example90_WebServicesChanges {
    
    public static void main(String[] args) {
        testSOAPAPIAvailability();
        demonstrateJAXWSRemoval();
        showWebServiceMigration();
        provideMigrationGuidance();
    }
    
    private static void testSOAPAPIAvailability() {
        System.out.println("=== SOAP API Availability Test ===");
        
        System.out.println("Testing SOAP API classes:");
        
        // Test SOAP factory availability
        testClassAvailability("javax.xml.soap.SOAPConnectionFactory", () -> {
            SOAPConnectionFactory factory = SOAPConnectionFactory.newInstance();
            System.out.println("  ✓ SOAPConnectionFactory created: " + factory.getClass().getName());
        });
        
        // Test SOAP message factory
        testClassAvailability("javax.xml.soap.MessageFactory", () -> {
            MessageFactory factory = MessageFactory.newInstance();
            System.out.println("  ✓ MessageFactory created: " + factory.getClass().getName());
        });
        
        // Test SOAP message creation
        testSOAPMessageCreation();
        
        // Test SOAP element manipulation
        testSOAPElementOperations();
    }
    
    private static void testClassAvailability(String className, Runnable test) {
        System.out.println("\n" + className + ":");
        try {
            Class.forName(className);
            System.out.println("  ✓ Class found in classpath");
            test.run();
        } catch (ClassNotFoundException e) {
            System.out.println("  ✗ Class not found: " + e.getMessage());
            System.out.println("    This is expected in JDK 11+ without additional dependencies");
        } catch (Exception e) {
            System.out.println("  ✗ Error testing class: " + e.getMessage());
        }
    }
    
    private static void testSOAPMessageCreation() {
        System.out.println("\nSOAP Message Creation Test:");
        
        try {
            // Create SOAP message
            MessageFactory messageFactory = MessageFactory.newInstance();
            SOAPMessage soapMessage = messageFactory.createMessage();
            
            // Get SOAP part and envelope
            SOAPPart soapPart = soapMessage.getSOAPPart();
            SOAPEnvelope envelope = soapPart.getEnvelope();
            
            // Create SOAP header and body
            SOAPHeader header = envelope.getHeader();
            SOAPBody body = envelope.getBody();
            
            // Add content to body
            QName bodyName = new QName("http://example.com/", "GetUserInfo", "m");
            SOAPBodyElement bodyElement = body.addBodyElement(bodyName);
            
            QName userIdName = new QName("http://example.com/", "UserId", "m");
            SOAPElement userIdElement = bodyElement.addChildElement(userIdName);
            userIdElement.addTextNode("12345");
            
            System.out.println("  ✓ SOAP message created successfully");
            System.out.println("    Envelope namespace: " + envelope.getNamespaceURI());
            System.out.println("    Body elements: " + body.getChildElements().hasNext());
            
            // Test message modification
            testSOAPMessageModification(soapMessage);
            
        } catch (SOAPException e) {
            System.out.println("  ✗ SOAP message creation failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("  ✗ Error: " + e.getMessage());
        }
    }
    
    private static void testSOAPMessageModification(SOAPMessage message) {
        System.out.println("\nSOAP Message Modification Test:");
        
        try {
            SOAPBody body = message.getSOAPBody();
            
            // Add fault if needed
            if (!body.hasFault()) {
                // Add a custom element
                QName customName = new QName("http://example.com/", "Timestamp", "m");
                SOAPElement timestampElement = body.addChildElement(customName);
                timestampElement.addTextNode(String.valueOf(System.currentTimeMillis()));
                
                System.out.println("  ✓ Added timestamp element to SOAP body");
            }
            
            // Test attachment handling
            AttachmentPart attachment = message.createAttachmentPart();
            attachment.setContent("This is test attachment content", "text/plain");
            attachment.setContentId("attachment1");
            message.addAttachmentPart(attachment);
            
            System.out.println("  ✓ Added attachment to SOAP message");
            System.out.println("    Attachment count: " + message.countAttachments());
            
            // Save changes
            message.saveChanges();
            System.out.println("  ✓ SOAP message changes saved");
            
        } catch (SOAPException e) {
            System.out.println("  ✗ SOAP message modification failed: " + e.getMessage());
        }
    }
    
    private static void testSOAPElementOperations() {
        System.out.println("\nSOAP Element Operations Test:");
        
        try {
            SOAPFactory soapFactory = SOAPFactory.newInstance();
            
            // Create SOAP elements
            QName elementName = new QName("http://example.com/", "TestElement", "test");
            SOAPElement element = soapFactory.createElement(elementName);
            
            // Add attributes
            element.addAttribute(new QName("type"), "example");
            element.addAttribute(new QName("version"), "1.0");
            
            // Add child elements
            SOAPElement childElement = element.addChildElement("ChildElement", "test", "http://example.com/");
            childElement.addTextNode("Child content");
            
            System.out.println("  ✓ SOAP elements created and configured");
            System.out.println("    Element name: " + element.getElementName().getLocalName());
            System.out.println("    Attribute count: " + element.getAllAttributes().hasNext());
            
            // Test element navigation
            testSOAPElementNavigation(element);
            
        } catch (SOAPException e) {
            System.out.println("  ✗ SOAP element operations failed: " + e.getMessage());
        }
    }
    
    private static void testSOAPElementNavigation(SOAPElement element) {
        System.out.println("\nSOAP Element Navigation:");
        
        try {
            // Navigate through attributes
            Iterator<?> attributes = element.getAllAttributes();
            int attrCount = 0;
            while (attributes.hasNext()) {
                attrCount++;
                attributes.next();
            }
            System.out.println("  ✓ Navigated through " + attrCount + " attributes");
            
            // Navigate through child elements
            Iterator<?> children = element.getChildElements();
            int childCount = 0;
            while (children.hasNext()) {
                Object child = children.next();
                if (child instanceof SOAPElement) {
                    SOAPElement childElement = (SOAPElement) child;
                    System.out.println("    Child: " + childElement.getElementName().getLocalName());
                }
                childCount++;
            }
            System.out.println("  ✓ Navigated through " + childCount + " child elements");
            
        } catch (Exception e) {
            System.out.println("  ✗ Element navigation error: " + e.getMessage());
        }
    }
    
    private static void demonstrateJAXWSRemoval() {
        System.out.println("\n=== JAX-WS API Removal Demonstration ===");
        
        System.out.println("Testing JAX-WS classes that were removed in JDK 11:");
        
        // Test Service class
        testClassAvailability("javax.xml.ws.Service", () -> {
            // This would fail in JDK 11+ without additional dependencies
            QName serviceName = new QName("http://example.com/", "TestService");
            Service service = Service.create(serviceName);
            System.out.println("  ✓ Service created: " + service.getClass().getName());
        });
        
        // Test Dispatch interface
        testClassAvailability("javax.xml.ws.Dispatch", () -> {
            System.out.println("  ✓ Dispatch interface available");
        });
        
        // Test WebService annotations
        testWebServiceAnnotations();
        
        // Test JAX-WS tools
        testJAXWSTools();
    }
    
    private static void testWebServiceAnnotations() {
        System.out.println("\nWeb Service Annotations Test:");
        
        String[] annotationClasses = {
            "javax.xml.ws.WebService",
            "javax.xml.ws.WebMethod",
            "javax.xml.ws.WebParam",
            "javax.xml.ws.WebResult"
        };
        
        for (String className : annotationClasses) {
            try {
                Class.forName(className);
                System.out.println("  ✓ " + className + " - Available");
            } catch (ClassNotFoundException e) {
                System.out.println("  ✗ " + className + " - Not found (expected in JDK 11+)");
            }
        }
    }
    
    private static void testJAXWSTools() {
        System.out.println("\nJAX-WS Tools Test:");
        
        System.out.println("JAX-WS tools that were removed in JDK 11+:");
        System.out.println("  • wsgen - Web service generator");
        System.out.println("  • wsimport - Web service client generator");
        System.out.println("  • schemagen - Schema generator");
        System.out.println("  • xjc - XML binding compiler");
        
        // These tools are no longer available in JDK 11+ bin directory
        System.out.println("\nThese tools must now be obtained from:");
        System.out.println("  • Maven plugins (jaxws-maven-plugin)");
        System.out.println("  • Gradle plugins");
        System.out.println("  • Standalone JAX-WS RI distribution");
        System.out.println("  • Alternative implementations (Metro, CXF, Axis2)");
    }
    
    private static void showWebServiceMigration() {
        System.out.println("\n=== Web Service Migration Example ===");
        
        System.out.println("Migration strategies for JAX-WS removal:");
        
        System.out.println("\n1. Maven Dependencies:");
        System.out.println("```xml");
        System.out.println("<dependencies>");
        System.out.println("    <!-- JAX-WS API -->");
        System.out.println("    <dependency>");
        System.out.println("        <groupId>javax.xml.ws</groupId>");
        System.out.println("        <artifactId>jaxws-api</artifactId>");
        System.out.println("        <version>2.3.1</version>");
        System.out.println("    </dependency>");
        System.out.println("    ");
        System.out.println("    <!-- JAX-WS Runtime -->");
        System.out.println("    <dependency>");
        System.out.println("        <groupId>com.sun.xml.ws</groupId>");
        System.out.println("        <artifactId>jaxws-rt</artifactId>");
        System.out.println("        <version>2.3.3</version>");
        System.out.println("    </dependency>");
        System.out.println("    ");
        System.out.println("    <!-- SOAP API -->");
        System.out.println("    <dependency>");
        System.out.println("        <groupId>javax.xml.soap</groupId>");
        System.out.println("        <artifactId>javax.xml.soap-api</artifactId>");
        System.out.println("        <version>1.4.0</version>");
        System.out.println("    </dependency>");
        System.out.println("</dependencies>");
        System.out.println("```");
        
        System.out.println("\n2. Alternative Web Service Frameworks:");
        showAlternativeFrameworks();
        
        System.out.println("\n3. Migration Code Examples:");
        showMigrationCodeExamples();
    }
    
    private static void showAlternativeFrameworks() {
        System.out.println("\nAlternative web service frameworks:");
        
        System.out.println("\nApache CXF:");
        System.out.println("  • Full-featured web services framework");
        System.out.println("  • Supports JAX-WS, JAX-RS");
        System.out.println("  • Good Spring integration");
        System.out.println("  • Maven dependency: org.apache.cxf:cxf-spring-boot-starter-jaxws");
        
        System.out.println("\nSpring Boot Web Services:");
        System.out.println("  • Spring-native web services");
        System.out.println("  • Contract-first development");
        System.out.println("  • Easy testing and configuration");
        System.out.println("  • Maven dependency: org.springframework.boot:spring-boot-starter-web-services");
        
        System.out.println("\nREST APIs (Recommended):");
        System.out.println("  • JAX-RS with Jersey or RESTEasy");
        System.out.println("  • Spring Boot REST controllers");
        System.out.println("  • Better performance and simpler architecture");
        System.out.println("  • JSON/XML support with Jackson");
        
        System.out.println("\nEclipse Metro:");
        System.out.println("  • Reference implementation of JAX-WS");
        System.out.println("  • Drop-in replacement for JDK JAX-WS");
        System.out.println("  • Maven dependency: com.sun.xml.ws:jaxws-ri");
    }
    
    private static void showMigrationCodeExamples() {
        System.out.println("\nMigration code examples:");
        
        System.out.println("\nBefore (JDK 8 - built-in JAX-WS):");
        System.out.println("```java");
        System.out.println("@WebService");
        System.out.println("public class CalculatorService {");
        System.out.println("    @WebMethod");
        System.out.println("    public int add(@WebParam(name=\"a\") int a, @WebParam(name=\"b\") int b) {");
        System.out.println("        return a + b;");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nAfter (JDK 11+ with dependencies):");
        System.out.println("```java");
        System.out.println("// Same code, but requires external dependencies");
        System.out.println("@WebService");
        System.out.println("public class CalculatorService {");
        System.out.println("    @WebMethod");
        System.out.println("    public int add(@WebParam(name=\"a\") int a, @WebParam(name=\"b\") int b) {");
        System.out.println("        return a + b;");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
        
        System.out.println("\nAlternative with Spring Boot REST:");
        System.out.println("```java");
        System.out.println("@RestController");
        System.out.println("@RequestMapping(\"/api/calculator\")");
        System.out.println("public class CalculatorController {");
        System.out.println("    @PostMapping(\"/add\")");
        System.out.println("    public CalculationResult add(@RequestBody CalculationRequest request) {");
        System.out.println("        int result = request.getA() + request.getB();");
        System.out.println("        return new CalculationResult(result);");
        System.out.println("    }");
        System.out.println("}");
        System.out.println("```");
    }
    
    private static void provideMigrationGuidance() {
        System.out.println("\n=== Migration Guidance ===");
        
        System.out.println("Comprehensive migration strategy:");
        
        System.out.println("\n1. Assessment Phase:");
        System.out.println("  • Inventory all web service dependencies");
        System.out.println("  • Identify JAX-WS usage in codebase");
        System.out.println("  • Document current SOAP service contracts");
        System.out.println("  • Assess client dependencies on web services");
        
        System.out.println("\n2. Migration Options:");
        System.out.println("  Option A: Add JAX-WS dependencies (minimal change)");
        System.out.println("    ✓ Pros: Minimal code changes, fastest migration");
        System.out.println("    ✗ Cons: Continues dependency on legacy technology");
        System.out.println("  ");
        System.out.println("  Option B: Migrate to alternative framework (CXF, Metro)");
        System.out.println("    ✓ Pros: Modern framework, better tooling");
        System.out.println("    ✗ Cons: Some configuration changes needed");
        System.out.println("  ");
        System.out.println("  Option C: Modernize to REST APIs");
        System.out.println("    ✓ Pros: Better performance, modern architecture");
        System.out.println("    ✗ Cons: Significant refactoring, client updates needed");
        
        System.out.println("\n3. Implementation Steps:");
        System.out.println("  • Update build configuration (Maven/Gradle)");
        System.out.println("  • Add required dependencies");
        System.out.println("  • Update module-info.java if using modules");
        System.out.println("  • Test web service functionality");
        System.out.println("  • Update client code if necessary");
        System.out.println("  • Verify WSDL generation and service contracts");
        
        System.out.println("\n4. Testing Strategy:");
        System.out.println("  • Unit tests for service implementations");
        System.out.println("  • Integration tests for web service endpoints");
        System.out.println("  • Client compatibility testing");
        System.out.println("  • Performance testing compared to baseline");
        System.out.println("  • Security testing for authentication/authorization");
        
        System.out.println("\n5. Common Issues and Solutions:");
        showCommonIssues();
        
        System.out.println("\n6. Best Practices:");
        System.out.println("  • Use contract-first development approach");
        System.out.println("  • Implement proper error handling and logging");
        System.out.println("  • Consider REST for new services");
        System.out.println("  • Maintain backward compatibility during migration");
        System.out.println("  • Document service contracts and client usage");
        System.out.println("  • Implement proper security measures");
        System.out.println("  • Monitor service performance and usage");
    }
    
    private static void showCommonIssues() {
        System.out.println("\nCommon issues and solutions:");
        
        System.out.println("\nIssue 1: ClassNotFoundException for JAX-WS classes");
        System.out.println("  Solution: Add jaxws-api and jaxws-rt dependencies");
        System.out.println("  ```xml");
        System.out.println("  <dependency>");
        System.out.println("      <groupId>com.sun.xml.ws</groupId>");
        System.out.println("      <artifactId>jaxws-rt</artifactId>");
        System.out.println("      <version>2.3.3</version>");
        System.out.println("  </dependency>");
        System.out.println("  ```");
        
        System.out.println("\nIssue 2: Missing wsgen/wsimport tools");
        System.out.println("  Solution: Use Maven/Gradle plugins");
        System.out.println("  ```xml");
        System.out.println("  <plugin>");
        System.out.println("      <groupId>com.sun.xml.ws</groupId>");
        System.out.println("      <artifactId>jaxws-maven-plugin</artifactId>");
        System.out.println("      <version>2.3.3</version>");
        System.out.println("  </plugin>");
        System.out.println("  ```");
        
        System.out.println("\nIssue 3: Module system conflicts");
        System.out.println("  Solution: Update module-info.java");
        System.out.println("  ```java");
        System.out.println("  requires java.xml.ws;");
        System.out.println("  requires java.xml.soap;");
        System.out.println("  ```");
        
        System.out.println("\nIssue 4: SOAP fault handling differences");
        System.out.println("  Solution: Test and update error handling code");
        System.out.println("  • Verify fault creation and processing");
        System.out.println("  • Update exception mapping");
        System.out.println("  • Test client fault handling");
    }
}