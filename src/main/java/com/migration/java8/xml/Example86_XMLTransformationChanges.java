package com.migration.java8.xml;

import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: XSLT transformation with different default settings and behavior
 * JDK 11 BEHAVIOR: Updated XSLT processor, stricter compliance, security improvements
 * 
 * ERROR TYPE: TransformerException, SecurityException
 * ERROR MESSAGE: XSLT transformation differences, stricter security
 * 
 * MIGRATION FIX: Update XSLT stylesheets, review transformer configuration
 * EFFORT LEVEL: Moderate
 */
public class Example86_XMLTransformationChanges {
    
    public static void main(String[] args) {
        testBasicTransformation();
        testXSLTCompliance();
        showSecurityEnhancements();
        demonstratePerformanceImprovements();
    }
    
    private static void testBasicTransformation() {
        System.out.println("=== Basic XML Transformation Test ===");
        
        String xmlData = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<employees>\n" +
            "<employee id=\"1\">\n" +
            "<name>John Doe</name>\n" +
            "<department>Engineering</department>\n" +
            "<salary>75000</salary>\n" +
            "</employee>\n" +
            "<employee id=\"2\">\n" +
            "<name>Jane Smith</name>\n" +
            "<department>Marketing</department>\n" +
            "<salary>65000</salary>\n" +
            "</employee>\n" +
            "</employees>";
        
        String xslStylesheet = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n" +
            "<xsl:output method=\"html\" indent=\"yes\"/>\n" +
            "\n" +
            "<xsl:template match=\"/\">\n" +
            "<html>\n" +
            "<head>\n" +
            "<title>Employee Report</title>\n" +
            "</head>\n" +
            "<body>\n" +
            "<h1>Employee List</h1>\n" +
            "<table border=\"1\">\n" +
            "<tr>\n" +
            "<th>ID</th>\n" +
            "<th>Name</th>\n" +
            "<th>Department</th>\n" +
            "<th>Salary</th>\n" +
            "</tr>\n" +
            "<xsl:for-each select=\"employees/employee\">\n" +
            "<tr>\n" +
            "<td><xsl:value-of select=\"@id\"/></td>\n" +
            "<td><xsl:value-of select=\"name\"/></td>\n" +
            "<td><xsl:value-of select=\"department\"/></td>\n" +
            "<td>$<xsl:value-of select=\"salary\"/></td>\n" +
            "</tr>\n" +
            "</xsl:for-each>\n" +
            "</table>\n" +
            "</body>\n" +
            "</html>\n" +
            "</xsl:template>\n" +
            "</xsl:stylesheet>";
        
        performTransformation("Basic XSLT transformation", xmlData, xslStylesheet);
    }
    
    private static void performTransformation(String testName, String xmlData, String xslStylesheet) {
        System.out.println("\n" + testName + ":");
        
        try {
            // Create transformer factory
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            
            // Create transformer from stylesheet
            Source xslSource = new StreamSource(new StringReader(xslStylesheet));
            Transformer transformer = transformerFactory.newTransformer(xslSource);
            
            // Prepare source and result
            Source xmlSource = new StreamSource(new StringReader(xmlData));
            StringWriter outputWriter = new StringWriter();
            Result result = new StreamResult(outputWriter);
            
            // Perform transformation
            transformer.transform(xmlSource, result);
            
            String output = outputWriter.toString();
            System.out.println("  ✓ Transformation successful");
            System.out.println("  Output length: " + output.length() + " characters");
            
            // Show first few lines of output
            String[] lines = output.split("\\n");
            for (int i = 0; i < Math.min(5, lines.length); i++) {
                System.out.println("    " + lines[i].trim());
            }
            if (lines.length > 5) {
                System.out.println("    ... (" + (lines.length - 5) + " more lines)");
            }
            
        } catch (TransformerException e) {
            System.out.println("  ✗ Transformation failed: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("    Cause: " + e.getCause().getMessage());
            }
        } catch (Exception e) {
            System.out.println("  ✗ General error: " + e.getMessage());
        }
    }
    
    private static void testXSLTCompliance() {
        System.out.println("\n=== XSLT Compliance Test ===");
        
        System.out.println("Testing XSLT 1.0 compliance improvements:");
        
        String xmlData = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<data>\n" +
            "<items>\n" +
            "<item category=\"A\" value=\"10\"/>\n" +
            "<item category=\"B\" value=\"20\"/>\n" +
            "<item category=\"A\" value=\"15\"/>\n" +
            "<item category=\"C\" value=\"25\"/>\n" +
            "</items>\n" +
            "</data>";
        
        // Test advanced XSLT features
        testAdvancedXSLTFeatures(xmlData);
        testXSLTFunctions(xmlData);
        testConditionalLogic(xmlData);
    }
    
    private static void testAdvancedXSLTFeatures(String xmlData) {
        System.out.println("\nAdvanced XSLT features:");
        
        String advancedXSL = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n" +
            "<xsl:output method=\"xml\" indent=\"yes\"/>\n" +
            "\n" +
            "<xsl:key name=\"category-key\" match=\"item\" use=\"@category\"/>\n" +
            "\n" +
            "<xsl:template match=\"/\">\n" +
            "<summary>\n" +
            "<xsl:for-each select=\"//item[generate-id() = generate-id(key('category-key', @category)[1])]\">\n" +
            "<xsl:sort select=\"@category\"/>\n" +
            "<category name=\"{@category}\">\n" +
            "<count><xsl:value-of select=\"count(key('category-key', @category))\"/></count>\n" +
            "<total><xsl:value-of select=\"sum(key('category-key', @category)/@value)\"/></total>\n" +
            "</category>\n" +
            "</xsl:for-each>\n" +
            "</summary>\n" +
            "</xsl:template>\n" +
            "</xsl:stylesheet>";
        
        performTransformation("Advanced XSLT (keys, grouping)", xmlData, advancedXSL);
    }
    
    private static void testXSLTFunctions(String xmlData) {
        System.out.println("\nXSLT functions test:");
        
        String functionsXSL = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n" +
            "<xsl:output method=\"text\"/>\n" +
            "\n" +
            "<xsl:template match=\"/\">\n" +
            "<xsl:text>String Functions Test:&#10;</xsl:text>\n" +
            "<xsl:text>Concat: </xsl:text><xsl:value-of select=\"concat('Category: ', //item[1]/@category)\"/>\n" +
            "<xsl:text>&#10;Substring: </xsl:text><xsl:value-of select=\"substring(//item[1]/@category, 1, 1)\"/>\n" +
            "<xsl:text>&#10;String-length: </xsl:text><xsl:value-of select=\"string-length(//item[1]/@category)\"/>\n" +
            "<xsl:text>&#10;Normalize-space: '</xsl:text><xsl:value-of select=\"normalize-space('  test  ')\"/><xsl:text>'</xsl:text>\n" +
            "<xsl:text>&#10;Math Functions:&#10;</xsl:text>\n" +
            "<xsl:text>Sum: </xsl:text><xsl:value-of select=\"sum(//item/@value)\"/>\n" +
            "<xsl:text>&#10;Count: </xsl:text><xsl:value-of select=\"count(//item)\"/>\n" +
            "<xsl:text>&#10;Round: </xsl:text><xsl:value-of select=\"round(sum(//item/@value) div count(//item))\"/>\n" +
            "</xsl:template>\n" +
            "</xsl:stylesheet>";
        
        performTransformation("XSLT functions", xmlData, functionsXSL);
    }
    
    private static void testConditionalLogic(String xmlData) {
        System.out.println("\nConditional logic test:");
        
        String conditionalXSL = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n" +
            "<xsl:output method=\"xml\" indent=\"yes\"/>\n" +
            "\n" +
            "<xsl:template match=\"/\">\n" +
            "<report>\n" +
            "<xsl:for-each select=\"//item\">\n" +
            "<item-analysis>\n" +
            "<category><xsl:value-of select=\"@category\"/></category>\n" +
            "<value><xsl:value-of select=\"@value\"/></value>\n" +
            "<classification>\n" +
            "<xsl:choose>\n" +
            "<xsl:when test=\"@value &lt; 15\">Low</xsl:when>\n" +
            "<xsl:when test=\"@value &lt; 25\">Medium</xsl:when>\n" +
            "<xsl:otherwise>High</xsl:otherwise>\n" +
            "</xsl:choose>\n" +
            "</classification>\n" +
            "<xsl:if test=\"@category = 'A'\">\n" +
            "<priority>High Priority</priority>\n" +
            "</xsl:if>\n" +
            "</item-analysis>\n" +
            "</xsl:for-each>\n" +
            "</report>\n" +
            "</xsl:template>\n" +
            "</xsl:stylesheet>";
        
        performTransformation("Conditional logic", xmlData, conditionalXSL);
    }
    
    private static void showSecurityEnhancements() {
        System.out.println("\n=== XSLT Security Enhancements ===");
        
        System.out.println("JDK 11+ XSLT security improvements:");
        
        System.out.println("\n1. Secure Processing:");
        try {
            TransformerFactory factory = TransformerFactory.newInstance();
            
            // Test secure processing
            boolean secureProcessing = factory.getFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING);
            System.out.println("   Default secure processing: " + secureProcessing);
            
            // Enable secure processing
            factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
            System.out.println("   ✓ Secure processing enabled");
            
        } catch (Exception e) {
            System.out.println("   Error configuring security: " + e.getMessage());
        }
        
        System.out.println("\n2. External Access Restrictions:");
        System.out.println("   • document() function access controlled");
        System.out.println("   • External DTD access restricted");
        System.out.println("   • External stylesheet imports limited");
        
        System.out.println("\n3. Resource Limits:");
        System.out.println("   • Memory usage controls");
        System.out.println("   • Execution time limits");
        System.out.println("   • Recursion depth limits");
        
        demonstrateSecureTransformation();
    }
    
    private static void demonstrateSecureTransformation() {
        System.out.println("\n=== Secure Transformation Configuration ===");
        
        System.out.println("Secure transformer configuration:");
        System.out.println("```java");
        System.out.println("TransformerFactory factory = TransformerFactory.newInstance();");
        System.out.println("");
        System.out.println("// Enable secure processing");
        System.out.println("factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);");
        System.out.println("");
        System.out.println("// Restrict external access");
        System.out.println("factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, \"\");");
        System.out.println("factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, \"\");");
        System.out.println("");
        System.out.println("// Create secure transformer");
        System.out.println("Transformer transformer = factory.newTransformer(stylesheetSource);");
        System.out.println("```");
        
        // Test secure configuration
        testSecureTransformerConfiguration();
    }
    
    private static void testSecureTransformerConfiguration() {
        System.out.println("\nTesting secure transformer configuration:");
        
        try {
            TransformerFactory factory = TransformerFactory.newInstance();
            
            // Configure security settings
            factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
            
            try {
                factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD, "");
                System.out.println("  ✓ External DTD access restricted");
            } catch (Exception e) {
                System.out.println("  - External DTD attribute not supported: " + e.getMessage());
            }
            
            try {
                factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
                System.out.println("  ✓ External stylesheet access restricted");
            } catch (Exception e) {
                System.out.println("  - External stylesheet attribute not supported: " + e.getMessage());
            }
            
            // Test with simple transformation
            Transformer transformer = factory.newTransformer();
            System.out.println("  ✓ Secure transformer created successfully");
            
        } catch (Exception e) {
            System.out.println("  ✗ Error configuring secure transformer: " + e.getMessage());
        }
    }
    
    private static void demonstratePerformanceImprovements() {
        System.out.println("\n=== Performance Improvements ===");
        
        System.out.println("JDK 11+ XSLT performance enhancements:");
        System.out.println("  • Optimized XSLT compilation");
        System.out.println("  • Improved memory usage");
        System.out.println("  • Better caching of compiled stylesheets");
        System.out.println("  • Enhanced streaming support");
        
        // Simple performance test
        performanceTestTransformation();
        
        System.out.println("\nMigration recommendations:");
        System.out.println("  • Test all XSLT stylesheets with JDK 11+");
        System.out.println("  • Update stylesheets for stricter XSLT compliance");
        System.out.println("  • Enable secure processing in production");
        System.out.println("  • Review external resource access");
        System.out.println("  • Cache compiled transformers for better performance");
        System.out.println("  • Update error handling for new exception types");
        System.out.println("  • Test with realistic data sizes");
        System.out.println("  • Monitor transformation performance");
    }
    
    private static void performanceTestTransformation() {
        System.out.println("\nPerformance test:");
        
        // Create larger dataset for performance testing
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<records>\n");
        
        for (int i = 1; i <= 1000; i++) {
            xmlBuilder.append("  <record id=\"").append(i).append("\">\n");
            xmlBuilder.append("    <name>Record ").append(i).append("</name>\n");
            xmlBuilder.append("    <value>").append(i * 10).append("</value>\n");
            xmlBuilder.append("  </record>\n");
        }
        xmlBuilder.append("</records>");
        
        String simpleXSL = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n" +
            "<xsl:output method=\"xml\" indent=\"yes\"/>\n" +
            "<xsl:template match=\"/\">\n" +
            "<summary>\n" +
            "<count><xsl:value-of select=\"count(//record)\"/></count>\n" +
            "<total><xsl:value-of select=\"sum(//record/value)\"/></total>\n" +
            "</summary>\n" +
            "</xsl:template>\n" +
            "</xsl:stylesheet>";
        
        try {
            long startTime = System.nanoTime();
            performTransformation("Performance test (1000 records)", xmlBuilder.toString(), simpleXSL);
            long endTime = System.nanoTime();
            
            double duration = (endTime - startTime) / 1_000_000.0;
            System.out.println("  Total transformation time: " + String.format("%.2f", duration) + " ms");
            
        } catch (Exception e) {
            System.out.println("  Performance test error: " + e.getMessage());
        }
    }
}