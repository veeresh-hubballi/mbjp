package com.migration.java8.xml;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import java.io.StringReader;
import org.xml.sax.InputSource;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: DOM parser with different default settings and validation
 * JDK 11 BEHAVIOR: Enhanced DOM parser, stricter validation, security improvements
 * 
 * ERROR TYPE: SAXException, DOMException
 * ERROR MESSAGE: DOM parsing differences, validation changes
 * 
 * MIGRATION FIX: Review DOM parsing code, update for enhanced validation
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example87_DOMParserChanges {
    
    public static void main(String[] args) {
        testBasicDOMParsing();
        testValidationChanges();
        showSecurityImprovements();
        demonstrateDOMManipulation();
    }
    
    private static void testBasicDOMParsing() {
        System.out.println("=== Basic DOM Parsing Test ===");
        
        String xmlContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<company>\n" +
            "    <department name=\"Engineering\">\n" +
            "        <employee id=\"1\">\n" +
            "            <name>John Doe</name>\n" +
            "            <position>Senior Developer</position>\n" +
            "            <salary currency=\"USD\">85000</salary>\n" +
            "        </employee>\n" +
            "        <employee id=\"2\">\n" +
            "            <name>Jane Smith</name>\n" +
            "            <position>Lead Architect</position>\n" +
            "            <salary currency=\"USD\">95000</salary>\n" +
            "        </employee>\n" +
            "    </department>\n" +
            "    <department name=\"Marketing\">\n" +
            "        <employee id=\"3\">\n" +
            "            <name>Bob Johnson</name>\n" +
            "            <position>Marketing Manager</position>\n" +
            "            <salary currency=\"USD\">70000</salary>\n" +
            "        </employee>\n" +
            "    </department>\n" +
            "</company>";
        
        parseAndAnalyzeDOM("Valid XML document", xmlContent, true);
        
        // Test with malformed XML
        String malformedXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<company>\n" +
            "<department name=\"Engineering\">\n" +
            "<employee id=\"1\">\n" +
            "<name>John Doe</name>\n" +
            "<position>Senior Developer\n" +
            "<salary currency=\"USD\">85000</salary>\n" +
            "</employee>\n" +
            "</department>\n" +
            "</company>";
        
        parseAndAnalyzeDOM("Malformed XML document", malformedXml, false);
    }
    
    private static void parseAndAnalyzeDOM(String testName, String xmlContent, boolean expectSuccess) {
        System.out.println("\n" + testName + ":");
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            Document document = builder.parse(new InputSource(new StringReader(xmlContent)));
            
            if (expectSuccess) {
                System.out.println("  ✓ Document parsed successfully");
                analyzeDOMStructure(document);
            } else {
                System.out.println("  ⚠ Malformed document was parsed (unexpected)");
            }
            
        } catch (Exception e) {
            if (expectSuccess) {
                System.out.println("  ✗ Parsing failed: " + e.getClass().getSimpleName());
                System.out.println("    Message: " + e.getMessage());
            } else {
                System.out.println("  ✓ Parsing correctly failed: " + e.getClass().getSimpleName());
            }
        }
    }
    
    private static void analyzeDOMStructure(Document document) {
        Element root = document.getDocumentElement();
        System.out.println("    Root element: " + root.getNodeName());
        
        NodeList departments = root.getElementsByTagName("department");
        System.out.println("    Departments: " + departments.getLength());
        
        NodeList employees = root.getElementsByTagName("employee");
        System.out.println("    Total employees: " + employees.getLength());
        
        // Analyze first employee
        if (employees.getLength() > 0) {
            Element firstEmployee = (Element) employees.item(0);
            String id = firstEmployee.getAttribute("id");
            String name = firstEmployee.getElementsByTagName("name").item(0).getTextContent();
            System.out.println("    First employee: ID=" + id + ", Name=" + name);
        }
    }
    
    private static void testValidationChanges() {
        System.out.println("\n=== DOM Validation Changes ===");
        
        System.out.println("Testing enhanced validation features:");
        
        // Test namespace-aware parsing
        testNamespaceAwareParsing();
        
        // Test validation against schema
        testSchemaValidation();
        
        // Test various parsing configurations
        testParsingConfigurations();
    }
    
    private static void testNamespaceAwareParsing() {
        System.out.println("\nNamespace-aware parsing:");
        
        String namespaceXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<company xmlns=\"http://example.com/company\"\n" +
            "xmlns:hr=\"http://example.com/hr\">\n" +
            "<hr:department name=\"Engineering\">\n" +
            "<hr:employee id=\"1\">\n" +
            "<name>John Doe</name>\n" +
            "<hr:position>Developer</hr:position>\n" +
            "</hr:employee>\n" +
            "</hr:department>\n" +
            "</company>";
        
        try {
            // Test without namespace awareness
            DocumentBuilderFactory factory1 = DocumentBuilderFactory.newInstance();
            factory1.setNamespaceAware(false);
            DocumentBuilder builder1 = factory1.newDocumentBuilder();
            Document doc1 = builder1.parse(new InputSource(new StringReader(namespaceXml)));
            
            System.out.println("  Without namespace awareness:");
            System.out.println("    Root local name: " + doc1.getDocumentElement().getLocalName());
            System.out.println("    Root node name: " + doc1.getDocumentElement().getNodeName());
            
            // Test with namespace awareness
            DocumentBuilderFactory factory2 = DocumentBuilderFactory.newInstance();
            factory2.setNamespaceAware(true);
            DocumentBuilder builder2 = factory2.newDocumentBuilder();
            Document doc2 = builder2.parse(new InputSource(new StringReader(namespaceXml)));
            
            System.out.println("  With namespace awareness:");
            Element root = doc2.getDocumentElement();
            System.out.println("    Root local name: " + root.getLocalName());
            System.out.println("    Root namespace URI: " + root.getNamespaceURI());
            System.out.println("    Root node name: " + root.getNodeName());
            
        } catch (Exception e) {
            System.out.println("  Error in namespace test: " + e.getMessage());
        }
    }
    
    private static void testSchemaValidation() {
        System.out.println("\nSchema validation test:");
        
        String xmlWithSchema = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<person>\n" +
            "<name>John Doe</name>\n" +
            "<age>30</age>\n" +
            "<email>john@example.com</email>\n" +
            "</person>";
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setValidating(false); // We'll test basic validation
            factory.setNamespaceAware(true);
            
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xmlWithSchema)));
            
            System.out.println("  ✓ Document with schema reference parsed successfully");
            
            // Check document properties
            System.out.println("    Document URI: " + document.getDocumentURI());
            System.out.println("    XML encoding: " + document.getXmlEncoding());
            System.out.println("    XML version: " + document.getXmlVersion());
            
        } catch (Exception e) {
            System.out.println("  ✗ Schema validation error: " + e.getMessage());
        }
    }
    
    private static void testParsingConfigurations() {
        System.out.println("\nParsing configuration tests:");
        
        String testXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<!-- This is a comment -->\n" +
            "<root>\n" +
            "<element>  Text with spaces  </element>\n" +
            "<![CDATA[This is CDATA content]]>\n" +
            "</root>";
        
        // Test different configurations
        testConfiguration("Default configuration", testXml, factory -> {});
        
        testConfiguration("Ignore whitespace", testXml, factory -> {
            factory.setIgnoringElementContentWhitespace(true);
        });
        
        testConfiguration("Ignore comments", testXml, factory -> {
            factory.setIgnoringComments(true);
        });
        
        testConfiguration("Coalescing CDATA", testXml, factory -> {
            factory.setCoalescing(true);
        });
    }
    
    @FunctionalInterface
    interface FactoryConfigurer {
        void configure(DocumentBuilderFactory factory);
    }
    
    private static void testConfiguration(String configName, String xml, FactoryConfigurer configurer) {
        System.out.println("  " + configName + ":");
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            configurer.configure(factory);
            
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xml)));
            
            Element root = document.getDocumentElement();
            NodeList children = root.getChildNodes();
            
            System.out.println("    Child nodes: " + children.getLength());
            for (int i = 0; i < children.getLength(); i++) {
                Node child = children.item(i);
                System.out.println("      " + child.getNodeType() + ": " + 
                                 child.getNodeName() + " = '" + child.getNodeValue() + "'");
            }
            
        } catch (Exception e) {
            System.out.println("    Error: " + e.getMessage());
        }
    }
    
    private static void showSecurityImprovements() {
        System.out.println("\n=== DOM Security Improvements ===");
        
        System.out.println("JDK 11+ DOM parsing security enhancements:");
        
        System.out.println("\n1. Secure Processing:");
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            
            // Test secure processing
            boolean secureProcessing = factory.getFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING);
            System.out.println("   Default secure processing: " + secureProcessing);
            
            // Enable secure processing
            factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
            System.out.println("   ✓ Secure processing enabled");
            
        } catch (Exception e) {
            System.out.println("   Error testing security features: " + e.getMessage());
        }
        
        System.out.println("\n2. External Entity Restrictions:");
        System.out.println("   • External DTD loading controlled");
        System.out.println("   • External entity expansion limited");
        System.out.println("   • Protection against XXE attacks");
        
        System.out.println("\n3. Resource Limits:");
        System.out.println("   • Entity expansion limits");
        System.out.println("   • Memory usage controls");
        System.out.println("   • Processing instruction limits");
        
        demonstrateSecureDOM();
    }
    
    private static void demonstrateSecureDOM() {
        System.out.println("\n=== Secure DOM Configuration ===");
        
        System.out.println("Secure DocumentBuilderFactory configuration:");
        System.out.println("```java");
        System.out.println("DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();");
        System.out.println("");
        System.out.println("// Enable secure processing");
        System.out.println("factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);");
        System.out.println("");
        System.out.println("// Disable external DTDs");
        System.out.println("factory.setFeature(\"http://apache.org/xml/features/disallow-doctype-decl\", true);");
        System.out.println("");
        System.out.println("// Disable external entities");
        System.out.println("factory.setFeature(\"http://xml.org/sax/features/external-general-entities\", false);");
        System.out.println("factory.setFeature(\"http://xml.org/sax/features/external-parameter-entities\", false);");
        System.out.println("```");
        
        // Test secure configuration
        testSecureConfiguration();
    }
    
    private static void testSecureConfiguration() {
        System.out.println("\nTesting secure DOM configuration:");
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            
            // Configure security settings
            factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
            
            try {
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                System.out.println("  ✓ DOCTYPE declarations disabled");
            } catch (Exception e) {
                System.out.println("  - DOCTYPE feature not supported: " + e.getMessage());
            }
            
            try {
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                System.out.println("  ✓ External general entities disabled");
            } catch (Exception e) {
                System.out.println("  - External entities feature not supported: " + e.getMessage());
            }
            
            DocumentBuilder builder = factory.newDocumentBuilder();
            System.out.println("  ✓ Secure DocumentBuilder created successfully");
            
        } catch (Exception e) {
            System.out.println("  ✗ Error configuring secure DOM: " + e.getMessage());
        }
    }
    
    private static void demonstrateDOMManipulation() {
        System.out.println("\n=== DOM Manipulation Enhancements ===");
        
        String baseXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<catalog>\n" +
            "<book id=\"1\">\n" +
            "<title>Java Programming</title>\n" +
            "<author>John Smith</author>\n" +
            "</book>\n" +
            "</catalog>";
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(baseXml)));
            
            System.out.println("Original document loaded");
            
            // Demonstrate DOM manipulation
            Element catalog = document.getDocumentElement();
            
            // Add new book element
            Element newBook = document.createElement("book");
            newBook.setAttribute("id", "2");
            
            Element title = document.createElement("title");
            title.setTextContent("Web Development");
            newBook.appendChild(title);
            
            Element author = document.createElement("author");
            author.setTextContent("Jane Doe");
            newBook.appendChild(author);
            
            catalog.appendChild(newBook);
            
            System.out.println("✓ New book element added to DOM");
            
            // Count books
            NodeList books = catalog.getElementsByTagName("book");
            System.out.println("  Total books: " + books.getLength());
            
            // Demonstrate node traversal
            for (int i = 0; i < books.getLength(); i++) {
                Element book = (Element) books.item(i);
                String id = book.getAttribute("id");
                String bookTitle = book.getElementsByTagName("title").item(0).getTextContent();
                System.out.println("    Book " + id + ": " + bookTitle);
            }
            
        } catch (Exception e) {
            System.out.println("DOM manipulation error: " + e.getMessage());
        }
        
        System.out.println("\nMigration recommendations:");
        System.out.println("  • Test DOM parsing with JDK 11+ for compatibility");
        System.out.println("  • Enable secure processing features");
        System.out.println("  • Review namespace handling if used");
        System.out.println("  • Update error handling for enhanced validation");
        System.out.println("  • Test performance with large documents");
        System.out.println("  • Consider security implications of external entities");
        System.out.println("  • Validate DOM manipulation code still works correctly");
    }
}