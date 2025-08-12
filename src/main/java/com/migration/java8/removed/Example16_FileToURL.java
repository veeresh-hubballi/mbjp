package com.migration.java8.removed;

import java.io.File;
import java.net.URL;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: File.toURL() works but is deprecated
 * JDK 11 BEHAVIOR: Method removed completely
 * 
 * ERROR TYPE: CompilationError
 * ERROR MESSAGE: cannot find symbol: method toURL()
 * 
 * MIGRATION FIX: Use File.toURI().toURL() instead
 * EFFORT LEVEL: Trivial
 */
public class Example16_FileToURL {
    
    public static void main(String[] args) {
        try {
            File file = new File("test.txt");
            
            // This method is removed in JDK 11
            URL url = file.toURL();
            System.out.println("File URL: " + url);
            
            // Demonstrate the difference in encoding
            File fileWithSpaces = new File("test file.txt");
            URL urlWithSpaces = fileWithSpaces.toURL();
            System.out.println("File with spaces URL: " + urlWithSpaces);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    public static void migrationFix() {
        try {
            File file = new File("test.txt");
            
            // Correct way: use toURI().toURL()
            URL url = file.toURI().toURL();
            System.out.println("File URL (fixed): " + url);
            
            // This properly handles special characters and spaces
            File fileWithSpaces = new File("test file.txt");
            URL urlWithSpaces = fileWithSpaces.toURI().toURL();
            System.out.println("File with spaces URL (fixed): " + urlWithSpaces);
            
            // The URI conversion properly escapes special characters
            File specialFile = new File("test file with spaces & symbols.txt");
            URL specialUrl = specialFile.toURI().toURL();
            System.out.println("Special file URL: " + specialUrl);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}