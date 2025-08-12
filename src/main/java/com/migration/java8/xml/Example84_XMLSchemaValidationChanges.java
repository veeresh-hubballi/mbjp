package com.migration.java8.xml;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.StringReader;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: XML Schema validation with different default settings
 * JDK 11 BEHAVIOR: Stricter XML Schema validation, different error handling
 * 
 * ERROR TYPE: SAXException, ValidationException
 * ERROR MESSAGE: Schema validation differences, stricter compliance
 * 
 * MIGRATION FIX: Review XML Schema validation code, update to handle stricter validation
 * EFFORT LEVEL: Moderate
 */
public class Example84_XMLSchemaValidationChanges {
    
    public static void main(String[] args) {
        testSchemaValidation();
        demonstrateValidationDifferences();
        showSecurityFeatures();
        provideCompatibilityGuidance();
    }
    
    private static void testSchemaValidation() {
        System.out.println("=== XML Schema Validation Test ===");
        
        String xmlSchema = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n" +
            "<xs:element name=\"person\">\n" +
            "<xs:complexType>\n" +
            "<xs:sequence>\n" +
            "<xs:element name=\"name\" type=\"xs:string\"/>\n" +
            "<xs:element name=\"age\" type=\"xs:int\"/>\n" +
            "<xs:element name=\"email\" type=\"xs:string\" minOccurs=\"0\"/>\n" +
            "</xs:sequence>\n" +
            "</xs:complexType>\n" +
            "</xs:element>\n" +
            "</xs:schema>";
        
        String validXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<person>\n" +
            "<name>John Doe</name>\n" +
            "<age>30</age>\n" +
            "<email>john@example.com</email>\n" +
            "</person>";
        
        String invalidXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<person>\n" +
            "<name>Jane Doe</name>\n" +
            "<age>not-a-number</age>\n" +
            "</person>";
        
        System.out.println("Testing schema validation:");
        testXMLValidation("Valid XML", xmlSchema, validXml);
        testXMLValidation("Invalid XML", xmlSchema, invalidXml);
    }
    
    private static void testXMLValidation(String testName, String schemaContent, String xmlContent) {
        System.out.println("\n" + testName + ":");
        
        try {
            // Create schema factory
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            
            // Load schema
            Schema schema = schemaFactory.newSchema(new StreamSource(new StringReader(schemaContent)));
            System.out.println("  ✓ Schema loaded successfully");
            
            // Create validator
            Validator validator = schema.newValidator();
            
            // Validate XML
            validator.validate(new StreamSource(new StringReader(xmlContent)));
            System.out.println("  ✓ XML validation passed");
            
        } catch (Exception e) {
            System.out.println("  ✗ Validation failed: " + e.getClass().getSimpleName());
            System.out.println("    Message: " + e.getMessage());
            
            if (e.getCause() != null) {
                System.out.println("    Cause: " + e.getCause().getMessage());
            }
        }
    }
    
    private static void demonstrateValidationDifferences() {
        System.out.println("\n=== Validation Differences Between Versions ===");
        
        System.out.println("Key changes in JDK 11+ XML validation:");
        
        System.out.println("\n1. Stricter Schema Compliance:");
        System.out.println("   • More rigorous validation of schema definitions");
        System.out.println("   • Better compliance with W3C XML Schema specifications");
        System.out.println("   • May reject schemas that were previously accepted");
        
        System.out.println("\n2. Enhanced Error Reporting:");
        System.out.println("   • More detailed error messages");
        System.out.println("   • Better line/column number reporting");
        System.out.println("   • Improved error context information");
        
        System.out.println("\n3. Performance Improvements:");
        System.out.println("   • Optimized validation algorithms");
        System.out.println("   • Better memory usage for large schemas");
        System.out.println("   • Faster validation for complex documents");
        
        testComplexValidationScenarios();
    }
    
    private static void testComplexValidationScenarios() {
        System.out.println("\n=== Complex Validation Scenarios ===");
        
        // Test namespace validation
        testNamespaceValidation();
        
        // Test type validation
        testTypeValidation();
        
        // Test constraint validation
        testConstraintValidation();
    }
    
    private static void testNamespaceValidation() {
        System.out.println("\nNamespace Validation Test:");
        
        String namespaceSchema = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"\n" +
            "targetNamespace=\"http://example.com/person\"\n" +
            "xmlns:tns=\"http://example.com/person\"\n" +
            "elementFormDefault=\"qualified\">\n" +
            "<xs:element name=\"person\">\n" +
            "<xs:complexType>\n" +
            "<xs:sequence>\n" +
            "<xs:element name=\"name\" type=\"xs:string\"/>\n" +
            "<xs:element name=\"address\" type=\"tns:addressType\"/>\n" +
            "</xs:sequence>\n" +
            "</xs:complexType>\n" +
            "</xs:element>\n" +
            "<xs:complexType name=\"addressType\">\n" +
            "<xs:sequence>\n" +
            "<xs:element name=\"street\" type=\"xs:string\"/>\n" +
            "<xs:element name=\"city\" type=\"xs:string\"/>\n" +
            "</xs:sequence>\n" +
            "</xs:complexType>\n" +
            "</xs:schema>";
        
        String namespaceXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<person xmlns=\"http://example.com/person\">\n" +
            "<name>John Doe</name>\n" +
            "<address>\n" +
            "<street>123 Main St</street>\n" +
            "<city>Anytown</city>\n" +
            "</address>\n" +
            "</person>";
        
        testXMLValidation("Namespace validation", namespaceSchema, namespaceXml);
    }
    
    private static void testTypeValidation() {
        System.out.println("\nType Validation Test:");
        
        String typeSchema = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n" +
            "<xs:element name=\"data\">\n" +
            "<xs:complexType>\n" +
            "<xs:sequence>\n" +
            "<xs:element name=\"date\" type=\"xs:date\"/>\n" +
            "<xs:element name=\"time\" type=\"xs:time\"/>\n" +
            "<xs:element name=\"decimal\" type=\"xs:decimal\"/>\n" +
            "<xs:element name=\"boolean\" type=\"xs:boolean\"/>\n" +
            "</xs:sequence>\n" +
            "</xs:complexType>\n" +
            "</xs:element>\n" +
            "</xs:schema>";
        
        String typeXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<data>\n" +
            "<date>2023-12-25</date>\n" +
            "<time>14:30:00</time>\n" +
            "<decimal>123.45</decimal>\n" +
            "<boolean>true</boolean>\n" +
            "</data>";
        
        testXMLValidation("Type validation", typeSchema, typeXml);
        
        // Test with invalid types
        String invalidTypeXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<data>\n" +
            "<date>invalid-date</date>\n" +
            "<time>25:61:61</time>\n" +
            "<decimal>not-a-number</decimal>\n" +
            "<boolean>maybe</boolean>\n" +
            "</data>";
        
        testXMLValidation("Invalid type validation", typeSchema, invalidTypeXml);
    }
    
    private static void testConstraintValidation() {
        System.out.println("\nConstraint Validation Test:");
        
        String constraintSchema = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n" +
            "<xs:element name=\"product\">\n" +
            "<xs:complexType>\n" +
            "<xs:sequence>\n" +
            "<xs:element name=\"name\">\n" +
            "<xs:simpleType>\n" +
            "<xs:restriction base=\"xs:string\">\n" +
            "<xs:minLength value=\"1\"/>\n" +
            "<xs:maxLength value=\"50\"/>\n" +
            "</xs:restriction>\n" +
            "</xs:simpleType>\n" +
            "</xs:element>\n" +
            "<xs:element name=\"price\">\n" +
            "<xs:simpleType>\n" +
            "<xs:restriction base=\"xs:decimal\">\n" +
            "<xs:minInclusive value=\"0\"/>\n" +
            "<xs:fractionDigits value=\"2\"/>\n" +
            "</xs:restriction>\n" +
            "</xs:simpleType>\n" +
            "</xs:element>\n" +
            "<xs:element name=\"category\">\n" +
            "<xs:simpleType>\n" +
            "<xs:restriction base=\"xs:string\">\n" +
            "<xs:enumeration value=\"electronics\"/>\n" +
            "<xs:enumeration value=\"clothing\"/>\n" +
            "<xs:enumeration value=\"books\"/>\n" +
            "</xs:restriction>\n" +
            "</xs:simpleType>\n" +
            "</xs:element>\n" +
            "</xs:sequence>\n" +
            "</xs:complexType>\n" +
            "</xs:element>\n" +
            "</xs:schema>";
        
        String validConstraintXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<product>\n" +
            "<name>Laptop Computer</name>\n" +
            "<price>999.99</price>\n" +
            "<category>electronics</category>\n" +
            "</product>";
        
        String invalidConstraintXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<product>\n" +
            "<name></name>\n" +
            "<price>-10.999</price>\n" +
            "<category>invalid-category</category>\n" +
            "</product>";
        
        testXMLValidation("Valid constraints", constraintSchema, validConstraintXml);
        testXMLValidation("Invalid constraints", constraintSchema, invalidConstraintXml);
    }
    
    private static void showSecurityFeatures() {
        System.out.println("\n=== XML Security Features ===");
        
        System.out.println("JDK 11+ enhanced XML security:");
        
        System.out.println("\n1. Secure Processing Features:");
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            
            // Test secure processing
            boolean secureProcessing = factory.getFeature(XMLConstants.FEATURE_SECURE_PROCESSING);
            System.out.println("   Secure processing enabled: " + secureProcessing);
            
            // Test external DTD access
            boolean accessExternalDTD = false;
            try {
                Object value = factory.getProperty(XMLConstants.ACCESS_EXTERNAL_DTD);
                accessExternalDTD = (value != null && !value.toString().isEmpty());
            } catch (Exception e) {
                // Property may not be supported
            }
            System.out.println("   External DTD access: " + (accessExternalDTD ? "allowed" : "restricted"));
            
            // Test external schema access
            boolean accessExternalSchema = false;
            try {
                Object value = factory.getProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA);
                accessExternalSchema = (value != null && !value.toString().isEmpty());
            } catch (Exception e) {
                // Property may not be supported
            }
            System.out.println("   External schema access: " + (accessExternalSchema ? "allowed" : "restricted"));
            
        } catch (Exception e) {
            System.out.println("   Error checking security features: " + e.getMessage());
        }
        
        System.out.println("\n2. Security Best Practices:");
        System.out.println("   • Enable secure processing by default");
        System.out.println("   • Restrict external entity access");
        System.out.println("   • Validate all XML input against schemas");
        System.out.println("   • Use allowlists for acceptable schema locations");
        System.out.println("   • Monitor for XML External Entity (XXE) attacks");
        
        demonstrateSecureConfiguration();
    }
    
    private static void demonstrateSecureConfiguration() {
        System.out.println("\n=== Secure Configuration Example ===");
        
        System.out.println("Secure SchemaFactory configuration:");
        System.out.println("```java");
        System.out.println("SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);");
        System.out.println("");
        System.out.println("// Enable secure processing");
        System.out.println("factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);");
        System.out.println("");
        System.out.println("// Restrict external access");
        System.out.println("factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, \"\");");
        System.out.println("factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, \"\");");
        System.out.println("");
        System.out.println("// Create schema with security settings");
        System.out.println("Schema schema = factory.newSchema(schemaSource);");
        System.out.println("```");
        
        // Test secure configuration
        testSecureConfiguration();
    }
    
    private static void testSecureConfiguration() {
        System.out.println("\nTesting secure configuration:");
        
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            
            // Configure security settings
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            
            try {
                factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                System.out.println("  ✓ External DTD access restricted");
            } catch (Exception e) {
                System.out.println("  - External DTD property not supported: " + e.getMessage());
            }
            
            try {
                factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
                System.out.println("  ✓ External schema access restricted");
            } catch (Exception e) {
                System.out.println("  - External schema property not supported: " + e.getMessage());
            }
            
            System.out.println("  ✓ Secure processing configuration completed");
            
        } catch (Exception e) {
            System.out.println("  ✗ Error configuring security: " + e.getMessage());
        }
    }
    
    private static void provideCompatibilityGuidance() {
        System.out.println("\n=== Compatibility Guidance ===");
        
        System.out.println("Migration considerations:");
        
        System.out.println("\n1. Schema Validation Changes:");
        System.out.println("   • Test all existing schemas with JDK 11+");
        System.out.println("   • Fix any schemas that fail stricter validation");
        System.out.println("   • Update error handling for improved error messages");
        
        System.out.println("\n2. Performance Impact:");
        System.out.println("   • Benchmark validation performance");
        System.out.println("   • Consider caching compiled schemas");
        System.out.println("   • Monitor memory usage for large schemas");
        
        System.out.println("\n3. Security Updates:");
        System.out.println("   • Review XML processing security settings");
        System.out.println("   • Update configurations for enhanced security");
        System.out.println("   • Test with restricted external access");
        
        System.out.println("\n4. Error Handling:");
        System.out.println("   • Update exception handling for new error types");
        System.out.println("   • Parse improved error messages for better UX");
        System.out.println("   • Test error scenarios thoroughly");
        
        System.out.println("\nBest Practices:");
        System.out.println("  • Always validate XML against schemas in production");
        System.out.println("  • Use secure processing features");
        System.out.println("  • Cache compiled schemas for performance");
        System.out.println("  • Implement proper error handling and logging");
        System.out.println("  • Regular security reviews of XML processing code");
        System.out.println("  • Keep XML processing libraries up to date");
        
        System.out.println("\nTesting Strategy:");
        System.out.println("  • Test with both valid and invalid XML documents");
        System.out.println("  • Validate against multiple schema types");
        System.out.println("  • Test security configurations");
        System.out.println("  • Performance testing with large documents");
        System.out.println("  • Cross-version compatibility testing");
    }
}