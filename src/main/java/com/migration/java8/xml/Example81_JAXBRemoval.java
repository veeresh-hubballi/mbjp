package com.migration.java8.xml;

import javax.xml.bind.*;
import javax.xml.bind.annotation.*;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: JAXB included in JDK, available by default
 * JDK 11 BEHAVIOR: JAXB removed from JDK, must add external dependency
 * 
 * ERROR TYPE: ClassNotFoundException
 * ERROR MESSAGE: Package javax.xml.bind does not exist
 * 
 * MIGRATION FIX: Add JAXB dependency or migrate to alternative XML libraries
 * EFFORT LEVEL: Simple
 */

@XmlRootElement(name = "person")
@XmlAccessorType(XmlAccessType.FIELD)
class Person {
    @XmlElement(name = "firstName")
    private String firstName;
    
    @XmlElement(name = "lastName") 
    private String lastName;
    
    @XmlElement(name = "age")
    private int age;
    
    @XmlElementWrapper(name = "addresses")
    @XmlElement(name = "address")
    private java.util.List<Address> addresses;
    
    public Person() {} // Required for JAXB
    
    public Person(String firstName, String lastName, int age) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.addresses = new java.util.ArrayList<>();
    }
    
    // Getters and setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public java.util.List<Address> getAddresses() { return addresses; }
    public void setAddresses(java.util.List<Address> addresses) { this.addresses = addresses; }
}

@XmlRootElement(name = "address")
@XmlAccessorType(XmlAccessType.FIELD)
class Address {
    @XmlElement(name = "street")
    private String street;
    
    @XmlElement(name = "city")
    private String city;
    
    @XmlElement(name = "zipCode")
    private String zipCode;
    
    public Address() {} // Required for JAXB
    
    public Address(String street, String city, String zipCode) {
        this.street = street;
        this.city = city;
        this.zipCode = zipCode;
    }
    
    // Getters and setters
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
}

public class Example81_JAXBRemoval {
    
    public static void main(String[] args) {
        testJAXBMarshalling();
        testJAXBUnmarshalling();
        testJAXBValidation();
        testJAXBCustomization();
    }
    
    private static void testJAXBMarshalling() {
        System.out.println("=== JAXB Marshalling Test ===");
        
        try {
            // Create test data
            Person person = new Person("John", "Doe", 30);
            person.getAddresses().add(new Address("123 Main St", "New York", "10001"));
            person.getAddresses().add(new Address("456 Oak Ave", "Boston", "02101"));
            
            // Create JAXB context
            JAXBContext context = JAXBContext.newInstance(Person.class);
            Marshaller marshaller = context.createMarshaller();
            
            // Configure marshaller
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            
            // Marshal to string
            StringWriter writer = new StringWriter();
            marshaller.marshal(person, writer);
            String xml = writer.toString();
            
            System.out.println("✓ JAXB marshalling successful");
            System.out.println("Generated XML:");
            System.out.println(xml);
            
        } catch (JAXBException e) {
            System.out.println("✗ JAXB marshalling failed: " + e.getMessage());
            if (e.getLinkedException() != null) {
                System.out.println("Linked exception: " + e.getLinkedException().getMessage());
            }
        } catch (Exception e) {
            System.out.println("✗ Marshalling error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testJAXBUnmarshalling() {
        System.out.println("\n=== JAXB Unmarshalling Test ===");
        
        String sampleXML = 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<person>\n" +
            "    <firstName>Jane</firstName>\n" +
            "    <lastName>Smith</lastName>\n" +
            "    <age>25</age>\n" +
            "    <addresses>\n" +
            "        <address>\n" +
            "            <street>789 Pine St</street>\n" +
            "            <city>Seattle</city>\n" +
            "            <zipCode>98101</zipCode>\n" +
            "        </address>\n" +
            "    </addresses>\n" +
            "</person>";
        
        try {
            // Create JAXB context
            JAXBContext context = JAXBContext.newInstance(Person.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            // Unmarshal from string
            StringReader reader = new StringReader(sampleXML);
            Person person = (Person) unmarshaller.unmarshal(reader);
            
            System.out.println("✓ JAXB unmarshalling successful");
            System.out.println("Parsed person:");
            System.out.println("  Name: " + person.getFirstName() + " " + person.getLastName());
            System.out.println("  Age: " + person.getAge());
            System.out.println("  Addresses: " + person.getAddresses().size());
            
            for (Address addr : person.getAddresses()) {
                System.out.println("    " + addr.getStreet() + ", " + addr.getCity() + " " + addr.getZipCode());
            }
            
        } catch (JAXBException e) {
            System.out.println("✗ JAXB unmarshalling failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Unmarshalling error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testJAXBValidation() {
        System.out.println("\n=== JAXB Validation Test ===");
        
        try {
            JAXBContext context = JAXBContext.newInstance(Person.class);
            
            // Test schema generation (if supported)
            context.generateSchema(new javax.xml.bind.SchemaOutputResolver() {
                @Override
                public javax.xml.transform.Result createOutput(String namespaceUri, String suggestedFileName) {
                    System.out.println("  Schema namespace: " + namespaceUri);
                    System.out.println("  Suggested filename: " + suggestedFileName);
                    
                    // Return a dummy result
                    return new javax.xml.transform.stream.StreamResult(new StringWriter());
                }
            });
            
            System.out.println("✓ JAXB schema generation successful");
            
        } catch (Exception e) {
            System.out.println("✗ JAXB validation test failed: " + e.getMessage());
        }
    }
    
    private static void testJAXBCustomization() {
        System.out.println("\n=== JAXB Customization Test ===");
        
        try {
            JAXBContext context = JAXBContext.newInstance(Person.class);
            Marshaller marshaller = context.createMarshaller();
            
            // Test various JAXB properties
            System.out.println("Testing JAXB properties:");
            
            // Formatted output
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            System.out.println("  ✓ JAXB_FORMATTED_OUTPUT set");
            
            // Encoding
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            System.out.println("  ✓ JAXB_ENCODING set");
            
            // Fragment (no XML declaration)
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, false);
            System.out.println("  ✓ JAXB_FRAGMENT set");
            
            // Schema location
            marshaller.setProperty(Marshaller.JAXB_SCHEMA_LOCATION, "http://example.com person.xsd");
            System.out.println("  ✓ JAXB_SCHEMA_LOCATION set");
            
            System.out.println("✓ JAXB customization successful");
            
        } catch (Exception e) {
            System.out.println("✗ JAXB customization failed: " + e.getMessage());
        }
    }
    
    // Migration alternatives (commented out)
    /*
    // Alternative 1: Add JAXB dependency to pom.xml
    <dependency>
        <groupId>javax.xml.bind</groupId>
        <artifactId>jaxb-api</artifactId>
        <version>2.3.1</version>
    </dependency>
    <dependency>
        <groupId>org.glassfish.jaxb</groupId>
        <artifactId>jaxb-runtime</artifactId>
        <version>2.3.1</version>
    </dependency>
    
    // Alternative 2: Use Jackson for XML
    public static void useJacksonXML() {
        try {
            com.fasterxml.jackson.dataformat.xml.XmlMapper xmlMapper = 
                new com.fasterxml.jackson.dataformat.xml.XmlMapper();
            
            Person person = new Person("John", "Doe", 30);
            String xml = xmlMapper.writeValueAsString(person);
            System.out.println("Jackson XML: " + xml);
            
            Person parsed = xmlMapper.readValue(xml, Person.class);
            System.out.println("Parsed: " + parsed.getFirstName());
            
        } catch (Exception e) {
            System.out.println("Jackson XML failed: " + e.getMessage());
        }
    }
    
    // Alternative 3: Use DOM/SAX parsing
    public static void useStandardXMLAPIs() {
        try {
            javax.xml.parsers.DocumentBuilderFactory factory = 
                javax.xml.parsers.DocumentBuilderFactory.newInstance();
            javax.xml.parsers.DocumentBuilder builder = factory.newDocumentBuilder();
            
            // Manual XML creation and parsing
            System.out.println("Using standard XML APIs");
            
        } catch (Exception e) {
            System.out.println("Standard XML APIs failed: " + e.getMessage());
        }
    }
    */
}