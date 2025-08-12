package com.migration.java8.strings;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * BREAKING CHANGE TYPE: Default Behavior
 * 
 * JAVA 8 BEHAVIOR: Platform-dependent default charset, potential encoding inconsistencies
 * JDK 11 BEHAVIOR: More consistent UTF-8 defaults, improved charset handling
 * 
 * ERROR TYPE: CharacterEncodingException, UnsupportedEncodingException
 * ERROR MESSAGE: Unsupported encoding, character conversion errors
 * 
 * MIGRATION FIX: Explicitly specify charset, use StandardCharsets constants
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example69_CharacterEncodingDefaults {
    
    public static void main(String[] args) {
        demonstrateDefaultCharsetChanges();
        testFileEncodingBehavior();
        testPropertyFileEncoding();
        testStreamEncodingDefaults();
        showMigrationStrategies();
    }
    
    private static void demonstrateDefaultCharsetChanges() {
        System.out.println("=== Default Charset Changes ===");
        
        // Check current default charset
        Charset defaultCharset = Charset.defaultCharset();
        System.out.println("Current default charset: " + defaultCharset.name());
        System.out.println("Default charset display name: " + defaultCharset.displayName());
        
        // Show system properties related to encoding
        System.out.println("\nEncoding-related system properties:");
        System.out.println("file.encoding: " + System.getProperty("file.encoding"));
        System.out.println("sun.jnu.encoding: " + System.getProperty("sun.jnu.encoding"));
        
        System.out.println("\nKey changes from Java 8 to JDK 11:");
        System.out.println("1. More consistent UTF-8 adoption");
        System.out.println("2. Better handling of encoding edge cases");
        System.out.println("3. Improved charset detection algorithms");
        System.out.println("4. Enhanced Unicode support");
        
        // Test with different character sets
        testCharacterSetBehavior();
    }
    
    private static void testCharacterSetBehavior() {
        System.out.println("\n=== Character Set Behavior ===");
        
        String testString = "Hello 世界 🌍 Ñoël";
        System.out.println("Test string: " + testString);
        
        // Test encoding with different charsets
        Charset[] charsets = {
            StandardCharsets.UTF_8,
            StandardCharsets.UTF_16,
            StandardCharsets.ISO_8859_1,
            Charset.defaultCharset()
        };
        
        for (Charset charset : charsets) {
            try {
                byte[] encoded = testString.getBytes(charset);
                String decoded = new String(encoded, charset);
                
                System.out.println("\nCharset: " + charset.name());
                System.out.println("  Encoded length: " + encoded.length + " bytes");
                System.out.println("  Round-trip successful: " + testString.equals(decoded));
                
                if (!testString.equals(decoded)) {
                    System.out.println("  ⚠️  Data loss detected with " + charset.name());
                }
                
            } catch (Exception e) {
                System.out.println("  ❌ Error with " + charset.name() + ": " + e.getMessage());
            }
        }
    }
    
    private static void testFileEncodingBehavior() {
        System.out.println("\n=== File Encoding Behavior ===");
        
        try {
            String content = "Test file with unicode: 测试 🚀 café";
            Path tempFile = Paths.get("test_encoding.txt");
            
            System.out.println("Testing file encoding behavior:");
            
            // Java 8 vs JDK 11 file writing behavior
            System.out.println("\n1. Default file writing (platform dependent in Java 8):");
            Files.write(tempFile, content.getBytes());
            byte[] readBytes = Files.readAllBytes(tempFile);
            String readContent = new String(readBytes);
            System.out.println("   Written and read successfully: " + content.equals(readContent));
            
            System.out.println("\n2. Explicit UTF-8 encoding (recommended):");
            Files.write(tempFile, content.getBytes(StandardCharsets.UTF_8));
            readBytes = Files.readAllBytes(tempFile);
            readContent = new String(readBytes, StandardCharsets.UTF_8);
            System.out.println("   Written and read successfully: " + content.equals(readContent));
            
            // Clean up
            Files.deleteIfExists(tempFile);
            
        } catch (Exception e) {
            System.out.println("File encoding test failed: " + e.getMessage());
        }
    }
    
    private static void testPropertyFileEncoding() {
        System.out.println("\n=== Property File Encoding ===");
        
        try {
            Properties props = new Properties();
            props.setProperty("message.english", "Hello World");
            props.setProperty("message.chinese", "你好世界");
            props.setProperty("message.emoji", "Hello 🌍");
            
            System.out.println("Testing Properties file encoding:");
            
            // Test with different output streams
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            // Default encoding (may vary between Java 8 and JDK 11)
            props.store(baos, "Test properties");
            System.out.println("Default encoding size: " + baos.size() + " bytes");
            
            // Explicit UTF-8 encoding
            baos.reset();
            OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
            props.store(writer, "Test properties with UTF-8");
            writer.flush();
            System.out.println("UTF-8 encoding size: " + baos.size() + " bytes");
            
            System.out.println("\nRecommendation: Always specify charset explicitly");
            
        } catch (Exception e) {
            System.out.println("Properties encoding test failed: " + e.getMessage());
        }
    }
    
    private static void testStreamEncodingDefaults() {
        System.out.println("\n=== Stream Encoding Defaults ===");
        
        try {
            String testData = "Stream test: Café ñoël 测试 🎯";
            
            System.out.println("Testing stream encoding defaults:");
            
            // ByteArrayOutputStream with different writers
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            // Default encoding writer (platform dependent)
            try (OutputStreamWriter defaultWriter = new OutputStreamWriter(baos)) {
                System.out.println("Default writer encoding: " + defaultWriter.getEncoding());
                defaultWriter.write(testData);
                defaultWriter.flush();
                
                byte[] defaultBytes = baos.toByteArray();
                System.out.println("Default encoding result: " + defaultBytes.length + " bytes");
            }
            
            // Explicit UTF-8 writer
            baos.reset();
            try (OutputStreamWriter utf8Writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {
                System.out.println("UTF-8 writer encoding: " + utf8Writer.getEncoding());
                utf8Writer.write(testData);
                utf8Writer.flush();
                
                byte[] utf8Bytes = baos.toByteArray();
                System.out.println("UTF-8 encoding result: " + utf8Bytes.length + " bytes");
            }
            
        } catch (Exception e) {
            System.out.println("Stream encoding test failed: " + e.getMessage());
        }
    }
    
    private static void showMigrationStrategies() {
        System.out.println("\n=== Migration Strategies ===");
        
        System.out.println("Character encoding migration best practices:");
        System.out.println("1. Always specify charset explicitly");
        System.out.println("2. Use StandardCharsets constants instead of string names");
        System.out.println("3. Test with international characters");
        System.out.println("4. Review file I/O operations");
        System.out.println("5. Check property file handling");
        
        System.out.println("\nJDK 11 improvements:");
        System.out.println("1. Better UTF-8 support by default");
        System.out.println("2. More consistent charset behavior");
        System.out.println("3. Improved Unicode handling");
        System.out.println("4. Better error reporting for encoding issues");
        
        migrationFixExamples();
    }
    
    private static void migrationFixExamples() {
        System.out.println("\n=== Migration Fix Examples ===");
        
        System.out.println("❌ Problematic Java 8 code:");
        System.out.println("   String content = new String(bytes); // Uses platform default");
        System.out.println("   Files.write(path, content.getBytes()); // Platform dependent");
        
        System.out.println("\n✅ Fixed JDK 11 code:");
        System.out.println("   String content = new String(bytes, StandardCharsets.UTF_8);");
        System.out.println("   Files.write(path, content.getBytes(StandardCharsets.UTF_8));");
        
        // Demonstrate proper usage
        try {
            String example = "Proper encoding: café 测试 🎉";
            
            // Correct way to handle encoding
            byte[] encoded = example.getBytes(StandardCharsets.UTF_8);
            String decoded = new String(encoded, StandardCharsets.UTF_8);
            
            System.out.println("\nProper encoding example:");
            System.out.println("  Original: " + example);
            System.out.println("  Decoded:  " + decoded);
            System.out.println("  Success:  " + example.equals(decoded));
            
        } catch (Exception e) {
            System.out.println("Migration fix example failed: " + e.getMessage());
        }
    }
}