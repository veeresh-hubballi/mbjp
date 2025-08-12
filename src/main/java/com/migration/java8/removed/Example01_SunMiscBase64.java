package com.migration.java8.removed;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: sun.misc.BASE64Encoder compiles and runs successfully
 * JDK 11 BEHAVIOR: Class not found compilation error
 * 
 * ERROR TYPE: CompilationError
 * ERROR MESSAGE: package sun.misc does not exist
 * 
 * MIGRATION FIX: Use java.util.Base64 instead
 * EFFORT LEVEL: Simple
 */
public class Example01_SunMiscBase64 {
    public static void main(String[] args) {
        sun.misc.BASE64Encoder encoder = new sun.misc.BASE64Encoder();
        String encoded = encoder.encode("Hello World".getBytes());
        System.out.println("Encoded: " + encoded);
        
        sun.misc.BASE64Decoder decoder = new sun.misc.BASE64Decoder();
        try {
            byte[] decoded = decoder.decodeBuffer(encoded);
            System.out.println("Decoded: " + new String(decoded));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    public static void migrationFix() {
        String original = "Hello World";
        String encoded = java.util.Base64.getEncoder().encodeToString(original.getBytes());
        System.out.println("Encoded: " + encoded);
        
        byte[] decoded = java.util.Base64.getDecoder().decode(encoded);
        System.out.println("Decoded: " + new String(decoded));
    }
    */
}