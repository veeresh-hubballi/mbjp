package com.migration.java8.xml;

import javax.xml.xpath.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import java.io.StringReader;
import org.xml.sax.InputSource;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: XPath evaluation with different compliance and performance
 * JDK 11 BEHAVIOR: Stricter XPath compliance, security improvements, performance changes
 * 
 * ERROR TYPE: XPathExpressionException, SecurityException
 * ERROR MESSAGE: XPath expression evaluation differences
 * 
 * MIGRATION FIX: Review XPath expressions, update for stricter compliance
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example85_XPathChanges {
    
    public static void main(String[] args) {
        testBasicXPath();
        testXPathCompliance();
        testPerformanceChanges();
        showSecurityImprovements();
    }
    
    private static void testBasicXPath() {
        System.out.println("=== Basic XPath Test ===");
        
        String xmlContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<catalog>\n" +
            "<book id=\"1\">\n" +
            "<title>Java Programming</title>\n" +
            "<author>John Smith</author>\n" +
            "<price currency=\"USD\">29.99</price>\n" +
            "<category>Programming</category>\n" +
            "</book>\n" +
            "<book id=\"2\">\n" +
            "<title>Web Development</title>\n" +
            "<author>Jane Doe</author>\n" +
            "<price currency=\"EUR\">24.50</price>\n" +
            "<category>Web</category>\n" +
            "</book>\n" +
            "<book id=\"3\">\n" +
            "<title>Database Design</title>\n" +
            "<author>Bob Johnson</author>\n" +
            "<price currency=\"USD\">34.95</price>\n" +
            "<category>Database</category>\n" +
            "</book>\n" +
            "</catalog>";
        
        try {
            Document document = parseXML(xmlContent);
            XPath xpath = XPathFactory.newInstance().newXPath();
            
            // Test various XPath expressions
            testXPathExpression(xpath, document, "//book/title", "All book titles");
            testXPathExpression(xpath, document, "//book[@id='2']/author", "Author of book with id=2");
            testXPathExpression(xpath, document, "//book[price>30]/title", "Books over $30");
            testXPathExpression(xpath, document, "count(//book)", "Number of books");
            testXPathExpression(xpath, document, "//book[position()=last()]/title", "Last book title");
            
        } catch (Exception e) {
            System.out.println("Error in basic XPath test: " + e.getMessage());
        }
    }
    
    private static Document parseXML(String xmlContent) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xmlContent)));
    }
    
    private static void testXPathExpression(XPath xpath, Document document, String expression, String description) {
        System.out.println("\n" + description + ":");
        System.out.println("  XPath: " + expression);
        
        try {
            Object result = xpath.evaluate(expression, document, XPathConstants.NODESET);
            
            if (result instanceof NodeList) {
                NodeList nodeList = (NodeList) result;
                System.out.println("  Results: " + nodeList.getLength() + " nodes");
                
                for (int i = 0; i < Math.min(nodeList.getLength(), 5); i++) {
                    String value = nodeList.item(i).getTextContent().trim();
                    System.out.println("    " + (i + 1) + ": " + value);
                }
                
                if (nodeList.getLength() > 5) {
                    System.out.println("    ... and " + (nodeList.getLength() - 5) + " more");
                }
            } else {
                System.out.println("  Result: " + result);
            }
            
        } catch (XPathExpressionException e) {
            System.out.println("  ✗ XPath error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("  ✗ General error: " + e.getMessage());
        }
    }
    
    private static void testXPathCompliance() {
        System.out.println("\n=== XPath Compliance Test ===");
        
        System.out.println("Testing XPath 1.0 compliance improvements:");
        
        String xmlContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<data>\n" +
            "<numbers>\n" +
            "<value>10</value>\n" +
            "<value>20</value>\n" +
            "<value>30</value>\n" +
            "</numbers>\n" +
            "<text>\n" +
            "<item>apple</item>\n" +
            "<item>banana</item>\n" +
            "<item>cherry</item>\n" +
            "</text>\n" +
            "</data>";
        
        try {
            Document document = parseXML(xmlContent);
            XPath xpath = XPathFactory.newInstance().newXPath();
            
            // Test numeric operations
            testXPathExpression(xpath, document, "sum(//numbers/value)", "Sum of all values");
            testXPathExpression(xpath, document, "//numbers/value[. > 15]", "Values greater than 15");
            
            // Test string functions
            testXPathExpression(xpath, document, "//text/item[starts-with(., 'a')]", "Items starting with 'a'");
            testXPathExpression(xpath, document, "//text/item[contains(., 'an')]", "Items containing 'an'");
            
            // Test boolean operations
            testXPathExpression(xpath, document, "//value[position() = 1 or position() = last()]", "First and last values");
            
            // Test more complex expressions
            testComplexXPathExpressions(xpath, document);
            
        } catch (Exception e) {
            System.out.println("Error in compliance test: " + e.getMessage());
        }
    }
    
    private static void testComplexXPathExpressions(XPath xpath, Document document) {
        System.out.println("\nComplex XPath expressions:");
        
        // These might behave differently or be stricter in JDK 11+
        String[] complexExpressions = {
            "normalize-space(//text/item[1])",
            "substring(//text/item[2], 2, 3)",
            "string-length(//text/item[3])",
            "concat(//text/item[1], ' and ', //text/item[2])",
            "translate(//text/item[1], 'aeiou', 'AEIOU')"
        };
        
        for (String expr : complexExpressions) {
            try {
                String result = xpath.evaluate(expr, document);
                System.out.println("  " + expr + " = '" + result + "'");
            } catch (Exception e) {
                System.out.println("  " + expr + " = ERROR: " + e.getMessage());
            }
        }
    }
    
    private static void testPerformanceChanges() {
        System.out.println("\n=== XPath Performance Changes ===");
        
        System.out.println("Testing performance characteristics:");
        
        // Create a larger XML document for performance testing
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<catalog>\n");
        
        for (int i = 1; i <= 1000; i++) {
            xmlBuilder.append("  <book id=\"").append(i).append("\">\n");
            xmlBuilder.append("    <title>Book ").append(i).append("</title>\n");
            xmlBuilder.append("    <author>Author ").append(i % 100).append("</author>\n");
            xmlBuilder.append("    <price>").append(19.99 + (i % 50)).append("</price>\n");
            xmlBuilder.append("    <category>Category ").append(i % 10).append("</category>\n");
            xmlBuilder.append("  </book>\n");
        }
        xmlBuilder.append("</catalog>");
        
        try {
            Document document = parseXML(xmlBuilder.toString());
            XPath xpath = XPathFactory.newInstance().newXPath();
            
            // Test performance of different XPath patterns
            performanceTest(xpath, document, "//book", "Select all books");
            performanceTest(xpath, document, "//book[@id='500']", "Find specific book by ID");
            performanceTest(xpath, document, "//book[price > 50]", "Filter by price");
            performanceTest(xpath, document, "count(//book)", "Count all books");
            performanceTest(xpath, document, "//book[position() <= 10]", "First 10 books");
            
        } catch (Exception e) {
            System.out.println("Error in performance test: " + e.getMessage());
        }
    }
    
    private static void performanceTest(XPath xpath, Document document, String expression, String description) {
        System.out.println("\n" + description + " (" + expression + "):");
        
        try {
            // Warm up
            for (int i = 0; i < 5; i++) {
                xpath.evaluate(expression, document, XPathConstants.NODESET);
            }
            
            // Measure performance
            long startTime = System.nanoTime();
            Object result = xpath.evaluate(expression, document, XPathConstants.NODESET);
            long endTime = System.nanoTime();
            
            long duration = endTime - startTime;
            
            if (result instanceof NodeList) {
                NodeList nodeList = (NodeList) result;
                System.out.println("  Results: " + nodeList.getLength() + " nodes");
            } else {
                System.out.println("  Result: " + result);
            }
            
            System.out.println("  Execution time: " + (duration / 1_000_000.0) + " ms");
            
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }
    
    private static void showSecurityImprovements() {
        System.out.println("\n=== XPath Security Improvements ===");
        
        System.out.println("JDK 11+ XPath security enhancements:");
        
        System.out.println("\n1. Secure Processing:");
        try {
            XPathFactory factory = XPathFactory.newInstance();
            
            // Test secure processing feature
            boolean secureProcessing = factory.getFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING);
            System.out.println("   Secure processing: " + secureProcessing);
            
            // Try to enable secure processing
            factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
            System.out.println("   ✓ Secure processing enabled");
            
        } catch (Exception e) {
            System.out.println("   Error configuring security: " + e.getMessage());
        }
        
        System.out.println("\n2. External Access Restrictions:");
        System.out.println("   • XPath expressions with external references restricted");
        System.out.println("   • Document() function access controlled");
        System.out.println("   • Protection against XPath injection attacks");
        
        System.out.println("\n3. Resource Limits:");
        System.out.println("   • Limits on XPath expression complexity");
        System.out.println("   • Memory usage controls");
        System.out.println("   • Execution time limits");
        
        demonstrateSecureXPath();
    }
    
    private static void demonstrateSecureXPath() {
        System.out.println("\n=== Secure XPath Configuration ===");
        
        System.out.println("Secure XPath factory configuration:");
        System.out.println("```java");
        System.out.println("XPathFactory factory = XPathFactory.newInstance();");
        System.out.println("");
        System.out.println("// Enable secure processing");
        System.out.println("factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);");
        System.out.println("");
        System.out.println("// Create XPath with security settings");
        System.out.println("XPath xpath = factory.newXPath();");
        System.out.println("```");
        
        System.out.println("\nBest practices for secure XPath:");
        System.out.println("  • Always enable secure processing");
        System.out.println("  • Validate XPath expressions from user input");
        System.out.println("  • Use parameterized XPath where possible");
        System.out.println("  • Implement proper input sanitization");
        System.out.println("  • Monitor for XPath injection attempts");
        
        // Test secure configuration
        testSecureXPathConfiguration();
    }
    
    private static void testSecureXPathConfiguration() {
        System.out.println("\nTesting secure XPath configuration:");
        
        try {
            XPathFactory factory = XPathFactory.newInstance();
            
            // Configure security
            factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
            
            XPath xpath = factory.newXPath();
            System.out.println("  ✓ Secure XPath created successfully");
            
            // Test with a simple, safe expression
            String safeXml = "<root><item>test</item></root>";
            Document doc = parseXML(safeXml);
            
            String result = xpath.evaluate("//item/text()", doc);
            System.out.println("  ✓ Safe XPath expression executed: '" + result + "'");
            
        } catch (Exception e) {
            System.out.println("  ✗ Error with secure configuration: " + e.getMessage());
        }
        
        System.out.println("\nMigration recommendations:");
        System.out.println("  • Test all existing XPath expressions with JDK 11+");
        System.out.println("  • Update expressions that fail stricter compliance");
        System.out.println("  • Enable secure processing in production");
        System.out.println("  • Review XPath expressions for security vulnerabilities");
        System.out.println("  • Consider XPath expression caching for performance");
        System.out.println("  • Update error handling for new exception types");
        System.out.println("  • Performance test with realistic data sizes");
        System.out.println("  • Document XPath expression assumptions and requirements");
    }
}