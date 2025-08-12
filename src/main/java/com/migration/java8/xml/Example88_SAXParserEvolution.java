package com.migration.java8.xml;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.helpers.DefaultHandler;
import org.xml.sax.*;
import java.io.StringReader;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: SAX parser with different error handling and validation behavior
 * JDK 11 BEHAVIOR: Enhanced SAX parser, improved error reporting, security features
 * 
 * ERROR TYPE: SAXException, SecurityException
 * ERROR MESSAGE: SAX parsing behavior changes, enhanced validation
 * 
 * MIGRATION FIX: Update SAX handlers, review error handling and validation
 * EFFORT LEVEL: Moderate
 */
public class Example88_SAXParserEvolution {
    
    public static void main(String[] args) {
        testBasicSAXParsing();
        testErrorHandling();
        showSecurityEnhancements();
        demonstratePerformanceImprovements();
    }
    
    private static void testBasicSAXParsing() {
        System.out.println("=== Basic SAX Parsing Test ===");
        
        String xmlContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<library>\n" +
            "<book isbn=\"978-0123456780\" category=\"Programming\">\n" +
            "<title>Advanced Java</title>\n" +
            "<author>\n" +
            "<firstName>Jane</firstName>\n" +
            "<lastName>Smith</lastName>\n" +
            "</author>\n" +
            "<publisher>Tech Books</publisher>\n" +
            "<year>2023</year>\n" +
            "<price currency=\"USD\">49.99</price>\n" +
            "</book>\n" +
            "<book isbn=\"978-0123456781\" category=\"Web\">\n" +
            "<title>Modern Web Development</title>\n" +
            "<author>\n" +
            "<firstName>John</firstName>\n" +
            "<lastName>Doe</lastName>\n" +
            "</author>\n" +
            "<publisher>Web Press</publisher>\n" +
            "<year>2023</year>\n" +
            "<price currency=\"EUR\">39.99</price>\n" +
            "</book>\n" +
            "</library>";
        
        parseWithSAX("Complete XML document", xmlContent);
        
        // Test with malformed XML
        String malformedXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<library>\n" +
            "<book isbn=\"978-0123456780\">\n" +
            "<title>Advanced Java\n" +
            "<author>Jane Smith</author>\n" +
            "</book>\n" +
            "</library>";
        
        parseWithSAX("Malformed XML document", malformedXml);
    }
    
    private static void parseWithSAX(String testName, String xmlContent) {
        System.out.println("\n" + testName + ":");
        
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();
            
            BookHandler handler = new BookHandler();
            parser.parse(new InputSource(new StringReader(xmlContent)), handler);
            
            System.out.println("  ✓ SAX parsing completed successfully");
            handler.printSummary();
            
        } catch (SAXException e) {
            System.out.println("  ✗ SAX parsing error: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("    Cause: " + e.getCause().getMessage());
            }
        } catch (Exception e) {
            System.out.println("  ✗ General error: " + e.getMessage());
        }
    }
    
    // Custom SAX handler for book parsing
    private static class BookHandler extends DefaultHandler {
        private StringBuilder currentValue = new StringBuilder();
        private int bookCount = 0;
        private int totalElements = 0;
        private String currentBook = "";
        private boolean inTitle = false;
        private boolean inAuthor = false;
        
        @Override
        public void startDocument() throws SAXException {
            System.out.println("    Starting document parsing");
        }
        
        @Override
        public void endDocument() throws SAXException {
            System.out.println("    Document parsing completed");
        }
        
        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            totalElements++;
            currentValue.setLength(0);
            
            switch (qName) {
                case "book":
                    bookCount++;
                    String isbn = attributes.getValue("isbn");
                    String category = attributes.getValue("category");
                    currentBook = "Book " + bookCount + " (ISBN: " + isbn + ", Category: " + category + ")";
                    break;
                case "title":
                    inTitle = true;
                    break;
                case "author":
                    inAuthor = true;
                    break;
            }
        }
        
        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            String value = currentValue.toString().trim();
            
            if (inTitle && "title".equals(qName)) {
                System.out.println("      Title: " + value);
                inTitle = false;
            } else if (inAuthor && "lastName".equals(qName)) {
                System.out.println("      Author: " + value);
                inAuthor = false;
            }
        }
        
        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            currentValue.append(ch, start, length);
        }
        
        @Override
        public void error(SAXParseException e) throws SAXException {
            System.out.println("    SAX Error at line " + e.getLineNumber() + ", column " + e.getColumnNumber() + ": " + e.getMessage());
        }
        
        @Override
        public void fatalError(SAXParseException e) throws SAXException {
            System.out.println("    SAX Fatal Error at line " + e.getLineNumber() + ", column " + e.getColumnNumber() + ": " + e.getMessage());
            throw e;
        }
        
        @Override
        public void warning(SAXParseException e) throws SAXException {
            System.out.println("    SAX Warning at line " + e.getLineNumber() + ", column " + e.getColumnNumber() + ": " + e.getMessage());
        }
        
        public void printSummary() {
            System.out.println("    Parsing summary:");
            System.out.println("      Books found: " + bookCount);
            System.out.println("      Total elements: " + totalElements);
        }
    }
    
    private static void testErrorHandling() {
        System.out.println("\n=== SAX Error Handling Evolution ===");
        
        System.out.println("Testing enhanced error handling:");
        
        // Test various error scenarios
        testErrorScenario("Invalid XML structure", 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<root>\n" +
            "    <element>\n" +
            "        <nested>Content</wrongtag>\n" +
            "    </element>\n" +
            "</root>");
        
        testErrorScenario("Invalid character encoding", 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<root>\n" +
            "    <element>Invalid character: \\u0000</element>\n" +
            "</root>");
        
        testErrorScenario("Namespace errors", 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<root xmlns:prefix=\"http://example.com\">\n" +
            "    <prefix:element>\n" +
            "        <unknown:other>Content</unknown:other>\n" +
            "    </prefix:element>\n" +
            "</root>");
    }
    
    private static void testErrorScenario(String scenarioName, String xmlContent) {
        System.out.println("\n" + scenarioName + ":");
        
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(true);
            SAXParser parser = factory.newSAXParser();
            
            ErrorTrackingHandler handler = new ErrorTrackingHandler();
            parser.parse(new InputSource(new StringReader(xmlContent)), handler);
            
            System.out.println("  Parsing completed");
            handler.reportErrors();
            
        } catch (Exception e) {
            System.out.println("  Parsing failed: " + e.getClass().getSimpleName());
            System.out.println("  Message: " + e.getMessage());
        }
    }
    
    private static class ErrorTrackingHandler extends DefaultHandler {
        private int errorCount = 0;
        private int warningCount = 0;
        private int fatalErrorCount = 0;
        
        @Override
        public void error(SAXParseException e) throws SAXException {
            errorCount++;
            System.out.println("    Error " + errorCount + " at line " + e.getLineNumber() + ": " + e.getMessage());
        }
        
        @Override
        public void warning(SAXParseException e) throws SAXException {
            warningCount++;
            System.out.println("    Warning " + warningCount + " at line " + e.getLineNumber() + ": " + e.getMessage());
        }
        
        @Override
        public void fatalError(SAXParseException e) throws SAXException {
            fatalErrorCount++;
            System.out.println("    Fatal Error " + fatalErrorCount + " at line " + e.getLineNumber() + ": " + e.getMessage());
            throw e;
        }
        
        public void reportErrors() {
            System.out.println("    Error summary: " + errorCount + " errors, " + 
                             warningCount + " warnings, " + fatalErrorCount + " fatal errors");
        }
    }
    
    private static void showSecurityEnhancements() {
        System.out.println("\n=== SAX Security Enhancements ===");
        
        System.out.println("JDK 11+ SAX parser security improvements:");
        
        System.out.println("\n1. Secure Processing Features:");
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            
            // Test secure processing
            boolean secureProcessing = factory.getFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING);
            System.out.println("   Default secure processing: " + secureProcessing);
            
            // Enable secure processing
            factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
            System.out.println("   ✓ Secure processing enabled");
            
        } catch (Exception e) {
            System.out.println("   Error testing security features: " + e.getMessage());
        }
        
        System.out.println("\n2. External Entity Protection:");
        System.out.println("   • External DTD loading controlled");
        System.out.println("   • External parameter entities restricted");
        System.out.println("   • External general entities restricted");
        System.out.println("   • Protection against XML External Entity (XXE) attacks");
        
        System.out.println("\n3. Resource Limits:");
        System.out.println("   • Entity expansion limits");
        System.out.println("   • Element depth limits");
        System.out.println("   • Attribute count limits");
        
        demonstrateSecureSAX();
    }
    
    private static void demonstrateSecureSAX() {
        System.out.println("\n=== Secure SAX Configuration ===");
        
        System.out.println("Secure SAXParserFactory configuration:");
        System.out.println("```java");
        System.out.println("SAXParserFactory factory = SAXParserFactory.newInstance();");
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
        testSecureSAXConfiguration();
    }
    
    private static void testSecureSAXConfiguration() {
        System.out.println("\nTesting secure SAX configuration:");
        
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            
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
            
            try {
                factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                System.out.println("  ✓ External parameter entities disabled");
            } catch (Exception e) {
                System.out.println("  - External parameter entities feature not supported: " + e.getMessage());
            }
            
            SAXParser parser = factory.newSAXParser();
            System.out.println("  ✓ Secure SAXParser created successfully");
            
        } catch (Exception e) {
            System.out.println("  ✗ Error configuring secure SAX: " + e.getMessage());
        }
    }
    
    private static void demonstratePerformanceImprovements() {
        System.out.println("\n=== SAX Performance Improvements ===");
        
        System.out.println("JDK 11+ SAX parser performance enhancements:");
        System.out.println("  • Optimized event handling");
        System.out.println("  • Improved memory usage");
        System.out.println("  • Better character encoding handling");
        System.out.println("  • Enhanced namespace processing");
        
        // Simple performance test
        performSAXPerformanceTest();
        
        System.out.println("\nMigration recommendations:");
        System.out.println("  • Test all SAX handlers with JDK 11+");
        System.out.println("  • Update error handling for enhanced error reporting");
        System.out.println("  • Enable secure processing features");
        System.out.println("  • Review namespace handling if used");
        System.out.println("  • Test performance with large documents");
        System.out.println("  • Update validation and entity handling");
        System.out.println("  • Consider security implications of external entities");
        System.out.println("  • Monitor for changes in error messages and exceptions");
    }
    
    private static void performSAXPerformanceTest() {
        System.out.println("\nSAX performance test:");
        
        // Generate larger XML for performance testing
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<catalog>\n");
        
        for (int i = 1; i <= 10000; i++) {
            xmlBuilder.append("  <item id=\"").append(i).append("\">\n");
            xmlBuilder.append("    <name>Item ").append(i).append("</name>\n");
            xmlBuilder.append("    <value>").append(i * 1.5).append("</value>\n");
            xmlBuilder.append("  </item>\n");
        }
        xmlBuilder.append("</catalog>");
        
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();
            
            PerformanceHandler handler = new PerformanceHandler();
            
            long startTime = System.nanoTime();
            parser.parse(new InputSource(new StringReader(xmlBuilder.toString())), handler);
            long endTime = System.nanoTime();
            
            double duration = (endTime - startTime) / 1_000_000.0;
            
            System.out.println("  ✓ Parsed 10,000 items in " + String.format("%.2f", duration) + " ms");
            System.out.println("  Elements processed: " + handler.getElementCount());
            System.out.println("  Characters processed: " + handler.getCharacterCount());
            
        } catch (Exception e) {
            System.out.println("  Performance test error: " + e.getMessage());
        }
    }
    
    private static class PerformanceHandler extends DefaultHandler {
        private int elementCount = 0;
        private int characterCount = 0;
        
        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            elementCount++;
        }
        
        @Override
        public void characters(char[] ch, int start, int length) {
            characterCount += length;
        }
        
        public int getElementCount() { return elementCount; }
        public int getCharacterCount() { return characterCount; }
    }
}