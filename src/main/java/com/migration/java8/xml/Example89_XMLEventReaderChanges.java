package com.migration.java8.xml;

import javax.xml.stream.*;
import javax.xml.stream.events.*;
import java.io.StringReader;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: XMLEventReader with different event handling and performance
 * JDK 11 BEHAVIOR: Enhanced XMLEventReader, improved event processing, security features
 * 
 * ERROR TYPE: XMLStreamException, SecurityException
 * ERROR MESSAGE: XML event processing differences, enhanced validation
 * 
 * MIGRATION FIX: Update XML event handling code, review event processing logic
 * EFFORT LEVEL: Moderate
 */
public class Example89_XMLEventReaderChanges {
    
    public static void main(String[] args) {
        testBasicEventReading();
        testEventTypeHandling();
        showSecurityEnhancements();
        demonstratePerformanceImprovements();
    }
    
    private static void testBasicEventReading() {
        System.out.println("=== Basic XML Event Reading Test ===");
        
        String xmlContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<library xmlns=\"http://example.com/library\">\n" +
            "<book id=\"1\" available=\"true\">\n" +
            "<title>Advanced Java Programming</title>\n" +
            "<author>\n" +
            "<firstName>John</firstName>\n" +
            "<lastName>Smith</lastName>\n" +
            "</author>\n" +
            "<publisher>Tech Publications</publisher>\n" +
            "<year>2023</year>\n" +
            "<isbn>978-0123456789</isbn>\n" +
            "<price currency=\"USD\">59.99</price>\n" +
            "</book>\n" +
            "<book id=\"2\" available=\"false\">\n" +
            "<title>Web Development Essentials</title>\n" +
            "<author>\n" +
            "<firstName>Jane</firstName>\n" +
            "<lastName>Doe</lastName>\n" +
            "</author>\n" +
            "<publisher>Web Press</publisher>\n" +
            "<year>2023</year>\n" +
            "<isbn>978-0987654321</isbn>\n" +
            "<price currency=\"EUR\">45.50</price>\n" +
            "</book>\n" +
            "</library>";
        
        processXMLEvents("Complete XML document", xmlContent);
        
        // Test with malformed XML
        String malformedXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<library>\n" +
            "<book id=\"1\">\n" +
            "<title>Test Book</title>\n" +
            "<author>John Smith\n" +
            "</book>\n" +
            "</library>";
        
        processXMLEvents("Malformed XML document", malformedXml);
    }
    
    private static void processXMLEvents(String testName, String xmlContent) {
        System.out.println("\n" + testName + ":");
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLEventReader eventReader = factory.createXMLEventReader(new StringReader(xmlContent));
            
            LibraryEventProcessor processor = new LibraryEventProcessor();
            
            while (eventReader.hasNext()) {
                XMLEvent event = eventReader.nextEvent();
                processor.processEvent(event);
            }
            
            eventReader.close();
            
            System.out.println("  ✓ XML event processing completed successfully");
            processor.printSummary();
            
        } catch (XMLStreamException e) {
            System.out.println("  ✗ XML event processing error: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("    Cause: " + e.getCause().getMessage());
            }
        } catch (Exception e) {
            System.out.println("  ✗ General error: " + e.getMessage());
        }
    }
    
    // Custom XML event processor for library data
    private static class LibraryEventProcessor {
        private int elementCount = 0;
        private int attributeCount = 0;
        private int characterCount = 0;
        private int bookCount = 0;
        private boolean inBook = false;
        private boolean inTitle = false;
        private StringBuilder currentContent = new StringBuilder();
        
        public void processEvent(XMLEvent event) {
            switch (event.getEventType()) {
                case XMLStreamConstants.START_DOCUMENT:
                    System.out.println("    Starting document processing");
                    break;
                    
                case XMLStreamConstants.END_DOCUMENT:
                    System.out.println("    Document processing completed");
                    break;
                    
                case XMLStreamConstants.START_ELEMENT:
                    processStartElement(event.asStartElement());
                    break;
                    
                case XMLStreamConstants.END_ELEMENT:
                    processEndElement(event.asEndElement());
                    break;
                    
                case XMLStreamConstants.CHARACTERS:
                    processCharacters(event.asCharacters());
                    break;
                    
                case XMLStreamConstants.COMMENT:
                    System.out.println("    Comment: " + ((Comment) event).getText());
                    break;
                    
                case XMLStreamConstants.PROCESSING_INSTRUCTION:
                    ProcessingInstruction pi = (ProcessingInstruction) event;
                    System.out.println("    Processing Instruction: " + pi.getTarget() + " " + pi.getData());
                    break;
            }
        }
        
        private void processStartElement(StartElement startElement) {
            elementCount++;
            String localName = startElement.getName().getLocalPart();
            
            if ("book".equals(localName)) {
                inBook = true;
                bookCount++;
                
                // Process attributes
                java.util.Iterator<Attribute> attributes = startElement.getAttributes();
                while (attributes.hasNext()) {
                    Attribute attr = attributes.next();
                    attributeCount++;
                    if ("id".equals(attr.getName().getLocalPart())) {
                        System.out.println("      Book ID: " + attr.getValue());
                    }
                }
            } else if ("title".equals(localName) && inBook) {
                inTitle = true;
                currentContent.setLength(0);
            }
            
            // Process namespace information
            java.util.Iterator<Namespace> namespaces = startElement.getNamespaces();
            while (namespaces.hasNext()) {
                Namespace ns = namespaces.next();
                System.out.println("      Namespace: " + ns.getPrefix() + " -> " + ns.getNamespaceURI());
            }
        }
        
        private void processEndElement(EndElement endElement) {
            String localName = endElement.getName().getLocalPart();
            
            if ("book".equals(localName)) {
                inBook = false;
            } else if ("title".equals(localName) && inTitle) {
                System.out.println("      Title: " + currentContent.toString().trim());
                inTitle = false;
            }
        }
        
        private void processCharacters(Characters characters) {
            if (!characters.isWhiteSpace()) {
                characterCount += characters.getData().length();
                
                if (inTitle) {
                    currentContent.append(characters.getData());
                }
            }
        }
        
        public void printSummary() {
            System.out.println("    Event processing summary:");
            System.out.println("      Elements processed: " + elementCount);
            System.out.println("      Attributes processed: " + attributeCount);
            System.out.println("      Characters processed: " + characterCount);
            System.out.println("      Books found: " + bookCount);
        }
    }
    
    private static void testEventTypeHandling() {
        System.out.println("\n=== XML Event Type Handling Test ===");
        
        System.out.println("Testing enhanced event type handling:");
        
        String complexXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<!-- This is a test document -->\n" +
            "<?xml-stylesheet type=\"text/xsl\" href=\"style.xsl\"?>\n" +
            "<root xmlns:test=\"http://test.example.com\">\n" +
            "<test:element attr=\"value\">\n" +
            "<![CDATA[This is CDATA content with <special> characters]]>\n" +
            "Regular text content\n" +
            "</test:element>\n" +
            "<empty-element/>\n" +
            "</root>";
        
        testEventTypes("Complex XML with various event types", complexXml);
        testEventFiltering();
        testEventNavigation();
    }
    
    private static void testEventTypes(String testName, String xmlContent) {
        System.out.println("\n" + testName + ":");
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLEventReader eventReader = factory.createXMLEventReader(new StringReader(xmlContent));
            
            EventTypeAnalyzer analyzer = new EventTypeAnalyzer();
            
            while (eventReader.hasNext()) {
                XMLEvent event = eventReader.nextEvent();
                analyzer.analyzeEvent(event);
            }
            
            eventReader.close();
            analyzer.printStatistics();
            
        } catch (Exception e) {
            System.out.println("  Error in event type analysis: " + e.getMessage());
        }
    }
    
    private static class EventTypeAnalyzer {
        private int[] eventCounts = new int[20]; // Array to count different event types
        
        public void analyzeEvent(XMLEvent event) {
            int eventType = event.getEventType();
            
            if (eventType >= 0 && eventType < eventCounts.length) {
                eventCounts[eventType]++;
            }
            
            // Detailed analysis for specific event types
            switch (eventType) {
                case XMLStreamConstants.START_ELEMENT:
                    StartElement se = event.asStartElement();
                    System.out.println("    Start Element: " + se.getName().getLocalPart());
                    break;
                case XMLStreamConstants.CHARACTERS:
                    Characters chars = event.asCharacters();
                    if (!chars.isWhiteSpace() && !chars.getData().trim().isEmpty()) {
                        System.out.println("    Characters: '" + chars.getData().trim() + "'");
                    }
                    break;
                case XMLStreamConstants.COMMENT:
                    System.out.println("    Comment: " + ((Comment) event).getText());
                    break;
                case XMLStreamConstants.PROCESSING_INSTRUCTION:
                    ProcessingInstruction pi = (ProcessingInstruction) event;
                    System.out.println("    PI: " + pi.getTarget());
                    break;
                case XMLStreamConstants.CDATA:
                    System.out.println("    CDATA: " + event.asCharacters().getData());
                    break;
            }
        }
        
        public void printStatistics() {
            System.out.println("  Event type statistics:");
            String[] eventNames = {
                "START_ELEMENT", "END_ELEMENT", "PROCESSING_INSTRUCTION", "CHARACTERS",
                "COMMENT", "SPACE", "START_DOCUMENT", "END_DOCUMENT", "ENTITY_REFERENCE",
                "ATTRIBUTE", "DTD", "CDATA", "NAMESPACE", "NOTATION_DECLARATION", 
                "ENTITY_DECLARATION"
            };
            
            for (int i = 0; i < Math.min(eventCounts.length, eventNames.length); i++) {
                if (eventCounts[i] > 0) {
                    System.out.println("    " + eventNames[i] + ": " + eventCounts[i]);
                }
            }
        }
    }
    
    private static void testEventFiltering() {
        System.out.println("\nEvent filtering test:");
        
        String xmlData = "<?xml version=\"1.0\"?>\n" +
            "<data>\n" +
            "<item>Item 1</item>\n" +
            "<item>Item 2</item>\n" +
            "<item>Item 3</item>\n" +
            "</data>";
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLEventReader eventReader = factory.createXMLEventReader(new StringReader(xmlData));
            
            // Filter for only START_ELEMENT events
            XMLEventReader filteredReader = factory.createFilteredReader(eventReader, 
                event -> event.getEventType() == XMLStreamConstants.START_ELEMENT);
            
            System.out.println("  Filtered events (START_ELEMENT only):");
            while (filteredReader.hasNext()) {
                XMLEvent event = filteredReader.nextEvent();
                StartElement se = event.asStartElement();
                System.out.println("    Element: " + se.getName().getLocalPart());
            }
            
            filteredReader.close();
            
        } catch (Exception e) {
            System.out.println("  Error in event filtering: " + e.getMessage());
        }
    }
    
    private static void testEventNavigation() {
        System.out.println("\nEvent navigation test:");
        
        String xmlData = "<?xml version=\"1.0\"?>\n" +
            "<root>\n" +
            "<section name=\"first\">\n" +
            "<item>Value 1</item>\n" +
            "<item>Value 2</item>\n" +
            "</section>\n" +
            "<section name=\"second\">\n" +
            "<item>Value 3</item>\n" +
            "</section>\n" +
            "</root>";
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLEventReader eventReader = factory.createXMLEventReader(new StringReader(xmlData));
            
            System.out.println("  Event navigation (peek and next):");
            
            while (eventReader.hasNext()) {
                XMLEvent peekedEvent = eventReader.peek();
                XMLEvent actualEvent = eventReader.nextEvent();
                
                if (peekedEvent.getEventType() == actualEvent.getEventType()) {
                    if (actualEvent.getEventType() == XMLStreamConstants.START_ELEMENT) {
                        StartElement se = actualEvent.asStartElement();
                        System.out.println("    Navigated to element: " + se.getName().getLocalPart());
                    }
                } else {
                    System.out.println("    Event mismatch between peek and next!");
                }
            }
            
            eventReader.close();
            
        } catch (Exception e) {
            System.out.println("  Error in event navigation: " + e.getMessage());
        }
    }
    
    private static void showSecurityEnhancements() {
        System.out.println("\n=== XMLEventReader Security Enhancements ===");
        
        System.out.println("JDK 11+ XMLEventReader security improvements:");
        
        System.out.println("\n1. Secure Processing Features:");
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            
            // Test secure processing
            boolean secureProcessing = (Boolean) factory.getProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES);
            System.out.println("   External entities support: " + secureProcessing);
            
            // Configure secure settings
            factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            System.out.println("   ✓ External entities and DTD support disabled");
            
        } catch (Exception e) {
            System.out.println("   Error configuring security: " + e.getMessage());
        }
        
        System.out.println("\n2. External Entity Protection:");
        System.out.println("   • External DTD processing controlled");
        System.out.println("   • External parameter entities restricted");
        System.out.println("   • External general entities restricted");
        System.out.println("   • Protection against XML External Entity (XXE) attacks");
        
        System.out.println("\n3. Resource Limits:");
        System.out.println("   • Entity expansion limits");
        System.out.println("   • Element depth limits");
        System.out.println("   • Character data limits");
        
        demonstrateSecureEventReader();
    }
    
    private static void demonstrateSecureEventReader() {
        System.out.println("\n=== Secure XMLEventReader Configuration ===");
        
        System.out.println("Secure XMLInputFactory configuration:");
        System.out.println("```java");
        System.out.println("XMLInputFactory factory = XMLInputFactory.newInstance();");
        System.out.println("");
        System.out.println("// Disable external entities");
        System.out.println("factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);");
        System.out.println("");
        System.out.println("// Disable DTD processing");
        System.out.println("factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);");
        System.out.println("");
        System.out.println("// Enable secure processing if available");
        System.out.println("try {");
        System.out.println("    factory.setProperty(XMLConstants.FEATURE_SECURE_PROCESSING, true);");
        System.out.println("} catch (IllegalArgumentException e) {");
        System.out.println("    // Feature not supported");
        System.out.println("}");
        System.out.println("```");
        
        // Test secure configuration
        testSecureEventReaderConfiguration();
    }
    
    private static void testSecureEventReaderConfiguration() {
        System.out.println("\nTesting secure XMLEventReader configuration:");
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            
            // Configure security settings
            factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            System.out.println("  ✓ External entities disabled");
            
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            System.out.println("  ✓ DTD support disabled");
            
            try {
                factory.setProperty(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
                System.out.println("  ✓ Secure processing enabled");
            } catch (Exception e) {
                System.out.println("  - Secure processing feature not supported: " + e.getMessage());
            }
            
            // Test with simple XML
            String testXml = "<root><item>test</item></root>";
            XMLEventReader reader = factory.createXMLEventReader(new StringReader(testXml));
            
            while (reader.hasNext()) {
                reader.nextEvent();
            }
            reader.close();
            
            System.out.println("  ✓ Secure XMLEventReader created and tested successfully");
            
        } catch (Exception e) {
            System.out.println("  ✗ Error configuring secure XMLEventReader: " + e.getMessage());
        }
    }
    
    private static void demonstratePerformanceImprovements() {
        System.out.println("\n=== XMLEventReader Performance Improvements ===");
        
        System.out.println("JDK 11+ XMLEventReader performance enhancements:");
        System.out.println("  • Optimized event creation and processing");
        System.out.println("  • Improved memory usage for large documents");
        System.out.println("  • Better character encoding handling");
        System.out.println("  • Enhanced namespace processing");
        System.out.println("  • Faster event filtering and navigation");
        
        // Simple performance test
        performEventReaderPerformanceTest();
        
        System.out.println("\nMigration recommendations:");
        System.out.println("  • Test all XMLEventReader code with JDK 11+");
        System.out.println("  • Update event handling for enhanced event processing");
        System.out.println("  • Enable secure processing features");
        System.out.println("  • Review event filtering and navigation logic");
        System.out.println("  • Test performance with large documents");
        System.out.println("  • Update error handling for new exception types");
        System.out.println("  • Consider event reader pooling for better performance");
        System.out.println("  • Monitor for changes in event processing behavior");
    }
    
    private static void performEventReaderPerformanceTest() {
        System.out.println("\nXMLEventReader performance test:");
        
        // Generate larger XML for performance testing
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<catalog>\n");
        
        for (int i = 1; i <= 5000; i++) {
            xmlBuilder.append("  <item id=\"").append(i).append("\">\n");
            xmlBuilder.append("    <name>Item ").append(i).append("</name>\n");
            xmlBuilder.append("    <value>").append(i * 1.5).append("</value>\n");
            xmlBuilder.append("    <category>Category ").append(i % 10).append("</category>\n");
            xmlBuilder.append("  </item>\n");
        }
        xmlBuilder.append("</catalog>");
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            
            PerformanceEventProcessor processor = new PerformanceEventProcessor();
            
            long startTime = System.nanoTime();
            XMLEventReader eventReader = factory.createXMLEventReader(new StringReader(xmlBuilder.toString()));
            
            while (eventReader.hasNext()) {
                XMLEvent event = eventReader.nextEvent();
                processor.processEvent(event);
            }
            
            eventReader.close();
            long endTime = System.nanoTime();
            
            double duration = (endTime - startTime) / 1_000_000.0;
            
            System.out.println("  ✓ Processed 5,000 items in " + String.format("%.2f", duration) + " ms");
            System.out.println("  Events processed: " + processor.getEventCount());
            System.out.println("  Elements processed: " + processor.getElementCount());
            
        } catch (Exception e) {
            System.out.println("  Performance test error: " + e.getMessage());
        }
    }
    
    private static class PerformanceEventProcessor {
        private int eventCount = 0;
        private int elementCount = 0;
        
        public void processEvent(XMLEvent event) {
            eventCount++;
            if (event.getEventType() == XMLStreamConstants.START_ELEMENT) {
                elementCount++;
            }
        }
        
        public int getEventCount() { return eventCount; }
        public int getElementCount() { return elementCount; }
    }
}