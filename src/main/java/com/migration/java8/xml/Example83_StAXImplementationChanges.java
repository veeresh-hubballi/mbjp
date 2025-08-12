package com.migration.java8.xml;

import javax.xml.stream.*;
import javax.xml.stream.events.*;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * BREAKING CHANGE TYPE: Implementation
 * 
 * JAVA 8 BEHAVIOR: StAX implementation with specific behavior characteristics
 * JDK 11 BEHAVIOR: Updated StAX implementation with different performance/behavior
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different StAX parsing behavior or performance characteristics
 * 
 * MIGRATION FIX: Test StAX code thoroughly, adjust for any behavioral differences
 * EFFORT LEVEL: Simple
 */
public class Example83_StAXImplementationChanges {
    
    public static void main(String[] args) {
        testStAXStreamReader();
        testStAXEventReader();
        testStAXWriter();
        testStAXProperties();
    }
    
    private static void testStAXStreamReader() {
        System.out.println("=== StAX Stream Reader Test ===");
        
        String xmlData = 
            "<?xml version='1.0' encoding='UTF-8'?>\n" +
            "<books>\n" +
            "    <book id='1' genre='fiction'>\n" +
            "        <title>The Great Gatsby</title>\n" +
            "        <author>F. Scott Fitzgerald</author>\n" +
            "        <price>12.99</price>\n" +
            "    </book>\n" +
            "    <book id='2' genre='science'>\n" +
            "        <title>A Brief History of Time</title>\n" +
            "        <author>Stephen Hawking</author>\n" +
            "        <price>15.99</price>\n" +
            "    </book>\n" +
            "</books>";
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLStreamReader reader = factory.createXMLStreamReader(new StringReader(xmlData));
            
            System.out.println("✓ StAX XMLStreamReader created");
            System.out.println("Factory implementation: " + factory.getClass().getName());
            System.out.println("Reader implementation: " + reader.getClass().getName());
            
            int bookCount = 0;
            while (reader.hasNext()) {
                int event = reader.next();
                
                if (event == XMLStreamConstants.START_ELEMENT) {
                    String localName = reader.getLocalName();
                    
                    if ("book".equals(localName)) {
                        bookCount++;
                        String id = reader.getAttributeValue(null, "id");
                        String genre = reader.getAttributeValue(null, "genre");
                        System.out.println("Book " + bookCount + ": ID=" + id + ", Genre=" + genre);
                    } else if ("title".equals(localName)) {
                        String title = reader.getElementText();
                        System.out.println("  Title: " + title);
                    } else if ("author".equals(localName)) {
                        String author = reader.getElementText();
                        System.out.println("  Author: " + author);
                    } else if ("price".equals(localName)) {
                        String price = reader.getElementText();
                        System.out.println("  Price: $" + price);
                    }
                }
            }
            
            reader.close();
            System.out.println("✓ Parsed " + bookCount + " books successfully");
            
        } catch (XMLStreamException e) {
            System.out.println("✗ StAX Stream Reader failed: " + e.getMessage());
        }
    }
    
    private static void testStAXEventReader() {
        System.out.println("\n=== StAX Event Reader Test ===");
        
        String xmlData = "<message><text>Hello World</text><priority>high</priority></message>";
        
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLEventReader eventReader = factory.createXMLEventReader(new StringReader(xmlData));
            
            System.out.println("✓ StAX XMLEventReader created");
            System.out.println("Event reader implementation: " + eventReader.getClass().getName());
            
            while (eventReader.hasNext()) {
                XMLEvent event = eventReader.nextEvent();
                
                if (event.isStartElement()) {
                    StartElement startElement = event.asStartElement();
                    String name = startElement.getName().getLocalPart();
                    System.out.println("Start element: " + name);
                    
                    // Check for attributes
                    java.util.Iterator<?> attributes = startElement.getAttributes();
                    while (attributes.hasNext()) {
                        Attribute attr = (Attribute) attributes.next();
                        System.out.println("  Attribute: " + attr.getName() + "=" + attr.getValue());
                    }
                    
                } else if (event.isCharacters()) {
                    Characters characters = event.asCharacters();
                    if (!characters.isWhiteSpace()) {
                        System.out.println("Text content: '" + characters.getData().trim() + "'");
                    }
                    
                } else if (event.isEndElement()) {
                    EndElement endElement = event.asEndElement();
                    System.out.println("End element: " + endElement.getName().getLocalPart());
                }
            }
            
            eventReader.close();
            System.out.println("✓ Event parsing completed");
            
        } catch (XMLStreamException e) {
            System.out.println("✗ StAX Event Reader failed: " + e.getMessage());
        }
    }
    
    private static void testStAXWriter() {
        System.out.println("\n=== StAX Writer Test ===");
        
        try {
            XMLOutputFactory factory = XMLOutputFactory.newInstance();
            StringWriter stringWriter = new StringWriter();
            XMLStreamWriter writer = factory.createXMLStreamWriter(stringWriter);
            
            System.out.println("✓ StAX XMLStreamWriter created");
            System.out.println("Factory implementation: " + factory.getClass().getName());
            System.out.println("Writer implementation: " + writer.getClass().getName());
            
            // Write XML document
            writer.writeStartDocument("UTF-8", "1.0");
            writer.writeStartElement("catalog");
            writer.writeAttribute("version", "1.0");
            
            writer.writeStartElement("product");
            writer.writeAttribute("id", "p001");
            
            writer.writeStartElement("name");
            writer.writeCharacters("Laptop Computer");
            writer.writeEndElement();
            
            writer.writeStartElement("price");
            writer.writeAttribute("currency", "USD");
            writer.writeCharacters("999.99");
            writer.writeEndElement();
            
            writer.writeEndElement(); // product
            writer.writeEndElement(); // catalog
            writer.writeEndDocument();
            
            writer.close();
            
            String xml = stringWriter.toString();
            System.out.println("✓ XML generation successful");
            System.out.println("Generated XML:");
            System.out.println(xml);
            
        } catch (XMLStreamException e) {
            System.out.println("✗ StAX Writer failed: " + e.getMessage());
        }
    }
    
    private static void testStAXProperties() {
        System.out.println("\n=== StAX Properties Test ===");
        
        try {
            XMLInputFactory inputFactory = XMLInputFactory.newInstance();
            XMLOutputFactory outputFactory = XMLOutputFactory.newInstance();
            
            System.out.println("Input Factory Properties:");
            testFactoryProperty(inputFactory, XMLInputFactory.IS_NAMESPACE_AWARE);
            testFactoryProperty(inputFactory, XMLInputFactory.IS_VALIDATING);
            testFactoryProperty(inputFactory, XMLInputFactory.IS_COALESCING);
            testFactoryProperty(inputFactory, XMLInputFactory.IS_REPLACING_ENTITY_REFERENCES);
            testFactoryProperty(inputFactory, XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES);
            testFactoryProperty(inputFactory, XMLInputFactory.SUPPORT_DTD);
            
            System.out.println("\nOutput Factory Properties:");
            testFactoryProperty(outputFactory, XMLOutputFactory.IS_REPAIRING_NAMESPACES);
            
            // Test custom properties
            System.out.println("\nTesting property modification:");
            try {
                inputFactory.setProperty(XMLInputFactory.IS_COALESCING, true);
                System.out.println("✓ IS_COALESCING set to true");
                
                Object value = inputFactory.getProperty(XMLInputFactory.IS_COALESCING);
                System.out.println("✓ IS_COALESCING value: " + value);
                
            } catch (Exception e) {
                System.out.println("✗ Property modification failed: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.out.println("✗ StAX properties test failed: " + e.getMessage());
        }
    }
    
    private static void testFactoryProperty(XMLInputFactory factory, String propertyName) {
        try {
            Object value = factory.getProperty(propertyName);
            System.out.println("  " + propertyName + ": " + value);
        } catch (Exception e) {
            System.out.println("  " + propertyName + ": error - " + e.getMessage());
        }
    }
    
    private static void testFactoryProperty(XMLOutputFactory factory, String propertyName) {
        try {
            Object value = factory.getProperty(propertyName);
            System.out.println("  " + propertyName + ": " + value);
        } catch (Exception e) {
            System.out.println("  " + propertyName + ": error - " + e.getMessage());
        }
    }
}