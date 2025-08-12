package com.migration.java8.strings;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/**
 * BREAKING CHANGE TYPE: Implementation
 * 
 * JAVA 8 BEHAVIOR: Strings use char[] internally (UTF-16)
 * JDK 11 BEHAVIOR: Strings use byte[] with encoding flag (compact strings)
 * 
 * ERROR TYPE: ClassCastException
 * ERROR MESSAGE: Cannot cast [B to [C (byte array to char array)
 * 
 * MIGRATION FIX: Use public String APIs instead of accessing internal representation
 * EFFORT LEVEL: Simple
 */
public class Example61_StringInternals {
    
    public static void main(String[] args) {
        testStringInternalStructure();
        testStringMemoryUsage();
        testStringConcatenation();
        testStringEncoding();
    }
    
    private static void testStringInternalStructure() {
        System.out.println("=== String Internal Structure ===");
        
        String str = "Hello World";
        System.out.println("Test string: '" + str + "'");
        
        try {
            // Try to access the internal value field
            Field valueField = String.class.getDeclaredField("value");
            valueField.setAccessible(true);
            
            Object value = valueField.get(str);
            System.out.println("Internal value type: " + value.getClass().getName());
            System.out.println("Internal value: " + value);
            
            if (value instanceof char[]) {
                char[] charArray = (char[]) value;
                System.out.println("✓ String uses char[] (Java 8 style)");
                System.out.println("Character array length: " + charArray.length);
                System.out.println("String length: " + str.length());
                
                // Show character contents
                System.out.print("Characters: ");
                for (int i = 0; i < Math.min(10, charArray.length); i++) {
                    System.out.print("'" + charArray[i] + "' ");
                }
                System.out.println();
                
            } else if (value instanceof byte[]) {
                byte[] byteArray = (byte[]) value;
                System.out.println("✓ String uses byte[] (JDK 9+ compact strings)");
                System.out.println("Byte array length: " + byteArray.length);
                System.out.println("String length: " + str.length());
                
                // Try to determine encoding
                try {
                    Field coderField = String.class.getDeclaredField("coder");
                    coderField.setAccessible(true);
                    Object coder = coderField.get(str);
                    System.out.println("String coder: " + coder + " (0=LATIN1, 1=UTF16)");
                } catch (NoSuchFieldException e) {
                    System.out.println("Coder field not found");
                }
                
                // Show byte contents
                System.out.print("Bytes: ");
                for (int i = 0; i < Math.min(10, byteArray.length); i++) {
                    System.out.print(byteArray[i] + " ");
                }
                System.out.println();
                
            } else {
                System.out.println("Unknown internal representation: " + value.getClass().getName());
            }
            
        } catch (Exception e) {
            System.out.println("✗ Cannot access string internals: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
    
    private static void testStringMemoryUsage() {
        System.out.println("\n=== String Memory Usage ===");
        
        // Test ASCII-only strings (should use compact representation in JDK 9+)
        String asciiString = "Hello World ASCII";
        System.out.println("ASCII string: '" + asciiString + "'");
        analyzeStringMemory(asciiString);
        
        // Test Unicode strings (should use UTF-16 representation)
        String unicodeString = "Hello 世界 Unicode";
        System.out.println("Unicode string: '" + unicodeString + "'");
        analyzeStringMemory(unicodeString);
        
        // Test Latin-1 compatible string
        String latin1String = "Café résumé";
        System.out.println("Latin-1 string: '" + latin1String + "'");
        analyzeStringMemory(latin1String);
    }
    
    private static void analyzeStringMemory(String str) {
        try {
            Field valueField = String.class.getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(str);
            
            int memorySize = 0;
            String encoding = "unknown";
            
            if (value instanceof char[]) {
                char[] chars = (char[]) value;
                memorySize = chars.length * 2; // 2 bytes per char
                encoding = "UTF-16 (char[])";
            } else if (value instanceof byte[]) {
                byte[] bytes = (byte[]) value;
                memorySize = bytes.length;
                
                try {
                    Field coderField = String.class.getDeclaredField("coder");
                    coderField.setAccessible(true);
                    byte coder = (Byte) coderField.get(str);
                    encoding = coder == 0 ? "LATIN-1 (byte[])" : "UTF-16 (byte[])";
                } catch (Exception e) {
                    encoding = "byte[] (unknown encoding)";
                }
            }
            
            System.out.println("  String length: " + str.length() + " characters");
            System.out.println("  Memory usage: " + memorySize + " bytes");
            System.out.println("  Encoding: " + encoding);
            System.out.println("  Bytes per character: " + ((double) memorySize / str.length()));
            
        } catch (Exception e) {
            System.out.println("  Cannot analyze memory usage: " + e.getMessage());
        }
    }
    
    private static void testStringConcatenation() {
        System.out.println("\n=== String Concatenation Performance ===");
        
        // Test different concatenation methods
        int iterations = 1000;
        
        // Method 1: String concatenation with +
        long startTime = System.nanoTime();
        String result1 = "";
        for (int i = 0; i < iterations; i++) {
            result1 += "a";
        }
        long time1 = System.nanoTime() - startTime;
        
        // Method 2: StringBuilder
        startTime = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < iterations; i++) {
            sb.append("a");
        }
        String result2 = sb.toString();
        long time2 = System.nanoTime() - startTime;
        
        // Method 3: StringBuffer (synchronized)
        startTime = System.nanoTime();
        StringBuffer sbuf = new StringBuffer();
        for (int i = 0; i < iterations; i++) {
            sbuf.append("a");
        }
        String result3 = sbuf.toString();
        long time3 = System.nanoTime() - startTime;
        
        System.out.println("Concatenation performance (" + iterations + " iterations):");
        System.out.println("String + operator: " + (time1 / 1_000_000) + " ms");
        System.out.println("StringBuilder: " + (time2 / 1_000_000) + " ms");
        System.out.println("StringBuffer: " + (time3 / 1_000_000) + " ms");
        System.out.println("StringBuilder vs String+: " + (time1 / time2) + "x faster");
    }
    
    private static void testStringEncoding() {
        System.out.println("\n=== String Encoding Tests ===");
        
        // Test various character sets
        String[] testStrings = {
            "ASCII",
            "Latin-1: café",
            "UTF-8: 你好",
            "Emoji: 😀🌟",
            "Mixed: Hello 世界 café 😀"
        };
        
        for (String testStr : testStrings) {
            System.out.println("Testing: '" + testStr + "'");
            
            // Test encoding to different charsets
            byte[] utf8Bytes = testStr.getBytes(StandardCharsets.UTF_8);
            byte[] latin1Bytes = testStr.getBytes(StandardCharsets.ISO_8859_1);
            byte[] utf16Bytes = testStr.getBytes(StandardCharsets.UTF_16);
            
            System.out.println("  UTF-8 bytes: " + utf8Bytes.length);
            System.out.println("  ISO-8859-1 bytes: " + latin1Bytes.length);
            System.out.println("  UTF-16 bytes: " + utf16Bytes.length);
            
            // Test round-trip conversion
            String utf8Roundtrip = new String(utf8Bytes, StandardCharsets.UTF_8);
            boolean utf8Ok = testStr.equals(utf8Roundtrip);
            System.out.println("  UTF-8 round-trip: " + (utf8Ok ? "✓" : "✗"));
            
            try {
                String latin1Roundtrip = new String(latin1Bytes, StandardCharsets.ISO_8859_1);
                boolean latin1Ok = testStr.equals(latin1Roundtrip);
                System.out.println("  ISO-8859-1 round-trip: " + (latin1Ok ? "✓" : "✗"));
            } catch (Exception e) {
                System.out.println("  ISO-8859-1 round-trip: ✗ (encoding error)");
            }
        }
    }
}