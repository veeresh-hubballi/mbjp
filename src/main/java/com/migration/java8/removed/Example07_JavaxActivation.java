package com.migration.java8.removed;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.activation.MimeType;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: javax.activation package included in JDK
 * JDK 11 BEHAVIOR: Package not found, moved to separate module
 * 
 * ERROR TYPE: CompilationError
 * ERROR MESSAGE: package javax.activation does not exist
 * 
 * MIGRATION FIX: Add javax.activation dependency or use Jakarta Activation
 * EFFORT LEVEL: Simple
 */
public class Example07_JavaxActivation {
    
    public static void main(String[] args) {
        try {
            // Create a file data source
            DataSource dataSource = new FileDataSource("test.txt");
            DataHandler dataHandler = new DataHandler(dataSource);
            
            System.out.println("Content Type: " + dataHandler.getContentType());
            System.out.println("Name: " + dataHandler.getName());
            
            // MIME type handling
            MimeType mimeType = new MimeType("text/plain");
            System.out.println("Primary Type: " + mimeType.getPrimaryType());
            System.out.println("Sub Type: " + mimeType.getSubType());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Migration fix: Add to pom.xml
    /*
    <dependency>
        <groupId>com.sun.activation</groupId>
        <artifactId>javax.activation</artifactId>
        <version>1.2.0</version>
    </dependency>
    
    Or use Jakarta Activation:
    <dependency>
        <groupId>jakarta.activation</groupId>
        <artifactId>jakarta.activation-api</artifactId>
        <version>2.0.1</version>
    </dependency>
    */
}