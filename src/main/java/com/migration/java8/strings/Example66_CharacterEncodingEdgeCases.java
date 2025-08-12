package com.migration.java8.strings;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Character encoding edge cases handled differently
 * JDK 11 BEHAVIOR: Updated charset handling and error reporting
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different encoding/decoding behavior for malformed input
 * 
 * MIGRATION FIX: Review charset handling code, test edge cases thoroughly
 * EFFORT LEVEL: Moderate
 */
public class Example66_CharacterEncodingEdgeCases {
    
    public static void main(String[] args) {
        testMalformedUTF8();
        testCharsetEncodingLimits();
        testBOMHandling();
        testSurrogateHandling();
    }
    
    private static void testMalformedUTF8() {
        System.out.println("=== Malformed UTF-8 Test ===");
        
        // Various malformed UTF-8 byte sequences
        byte[][] malformedSequences = {
            {(byte) 0xC0, (byte) 0x80},           // Overlong encoding of NULL
            {(byte) 0xE0, (byte) 0x80, (byte) 0x80}, // Overlong encoding
            {(byte) 0xF0, (byte) 0x80, (byte) 0x80, (byte) 0x80}, // 4-byte overlong
            {(byte) 0xFF, (byte) 0xFE},           // Invalid UTF-8 bytes
            {(byte) 0xED, (byte) 0xA0, (byte) 0x80}, // High surrogate in UTF-8
            {(byte) 0x80, (byte) 0x81, (byte) 0x82}, // Continuation bytes without start
        };
        
        String[] descriptions = {
            "Overlong NULL encoding",
            "3-byte overlong sequence", 
            "4-byte overlong sequence",
            "Invalid UTF-8 bytes",
            "High surrogate in UTF-8",
            "Orphaned continuation bytes"
        };
        
        for (int i = 0; i < malformedSequences.length; i++) {
            byte[] sequence = malformedSequences[i];
            String description = descriptions[i];
            
            System.out.println("Testing: " + description);
            System.out.print("  Bytes: ");
            for (byte b : sequence) {
                System.out.printf("0x%02X ", b);
            }
            System.out.println();
            
            // Test with different error handling strategies
            testMalformedSequence(sequence, "Replace", CodingErrorAction.REPLACE);
            testMalformedSequence(sequence, "Ignore", CodingErrorAction.IGNORE);
            testMalformedSequence(sequence, "Report", CodingErrorAction.REPORT);
            
            System.out.println();
        }
    }
    
    private static void testMalformedSequence(byte[] sequence, String strategy, CodingErrorAction action) {
        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder();
            decoder.onMalformedInput(action);
            decoder.onUnmappableCharacter(action);
            
            ByteBuffer byteBuffer = ByteBuffer.wrap(sequence);
            CharBuffer charBuffer = decoder.decode(byteBuffer);
            
            String result = charBuffer.toString();
            System.out.println("    " + strategy + ": '" + result + "' (length: " + result.length() + ")");
            
            // Show character codes
            if (result.length() > 0 && result.length() < 10) {
                System.out.print("      Chars: ");
                for (int j = 0; j < result.length(); j++) {
                    System.out.printf("U+%04X ", (int) result.charAt(j));
                }
                System.out.println();
            }
            
        } catch (Exception e) {
            System.out.println("    " + strategy + ": Exception - " + e.getClass().getSimpleName() + 
                             " (" + e.getMessage() + ")");
        }
    }
    
    private static void testCharsetEncodingLimits() {
        System.out.println("=== Charset Encoding Limits Test ===");
        
        // Test characters that can't be encoded in certain charsets
        String[] testStrings = {
            "Hello World",           // ASCII compatible
            "Café résumé",          // Latin-1 compatible
            "Здравствуй мир",       // Cyrillic
            "こんにちは世界",          // Japanese
            "🌍🚀💻",               // Emojis
            "𝒜𝓑𝒞",                 // Mathematical symbols
        };
        
        Charset[] testCharsets = {
            StandardCharsets.US_ASCII,
            StandardCharsets.ISO_8859_1,
            StandardCharsets.UTF_8,
            StandardCharsets.UTF_16
        };
        
        for (String testString : testStrings) {
            System.out.println("String: '" + testString + "'");
            
            for (Charset charset : testCharsets) {
                try {
                    CharsetEncoder encoder = charset.newEncoder();
                    encoder.onUnmappableCharacter(CodingErrorAction.REPORT);
                    
                    boolean canEncode = encoder.canEncode(testString);
                    System.out.println("  " + charset.name() + ": " + 
                        (canEncode ? "✓ Can encode" : "✗ Cannot encode"));
                    
                    if (canEncode) {
                        byte[] encoded = testString.getBytes(charset);
                        System.out.println("    Encoded length: " + encoded.length + " bytes");
                        
                        // Test round-trip
                        String decoded = new String(encoded, charset);
                        boolean roundTripOK = testString.equals(decoded);
                        System.out.println("    Round-trip: " + (roundTripOK ? "✓" : "✗"));
                        
                        if (!roundTripOK) {
                            System.out.println("    Decoded: '" + decoded + "'");
                        }
                    }
                    
                } catch (Exception e) {
                    System.out.println("  " + charset.name() + ": Error - " + e.getMessage());
                }
            }
            System.out.println();
        }
    }
    
    private static void testBOMHandling() {
        System.out.println("=== BOM (Byte Order Mark) Handling ===");
        
        // UTF-8 BOM
        byte[] utf8WithBOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'H', 'e', 'l', 'l', 'o'};
        byte[] utf8WithoutBOM = {'H', 'e', 'l', 'l', 'o'};
        
        System.out.println("Testing UTF-8 BOM handling:");
        
        // Test with BOM
        String withBOM = new String(utf8WithBOM, StandardCharsets.UTF_8);
        System.out.println("  With BOM: '" + withBOM + "' (length: " + withBOM.length() + ")");
        if (withBOM.length() > 0) {
            System.out.printf("    First char: U+%04X%n", (int) withBOM.charAt(0));
        }
        
        // Test without BOM
        String withoutBOM = new String(utf8WithoutBOM, StandardCharsets.UTF_8);
        System.out.println("  Without BOM: '" + withoutBOM + "' (length: " + withoutBOM.length() + ")");
        
        // UTF-16 BOM handling
        System.out.println("\nTesting UTF-16 BOM handling:");
        
        byte[] utf16BE_BOM = {(byte) 0xFE, (byte) 0xFF, 0x00, 'H', 0x00, 'i'};
        byte[] utf16LE_BOM = {(byte) 0xFF, (byte) 0xFE, 'H', 0x00, 'i', 0x00};
        
        String utf16BE = new String(utf16BE_BOM, StandardCharsets.UTF_16);
        String utf16LE = new String(utf16LE_BOM, StandardCharsets.UTF_16);
        
        System.out.println("  UTF-16 BE with BOM: '" + utf16BE + "'");
        System.out.println("  UTF-16 LE with BOM: '" + utf16LE + "'");
        
        // Test BOM detection
        if (utf16BE.length() > 0 && utf16BE.charAt(0) == '\uFEFF') {
            System.out.println("    BOM character preserved in BE string");
        } else {
            System.out.println("    BOM character stripped from BE string");
        }
    }
    
    private static void testSurrogateHandling() {
        System.out.println("\n=== Surrogate Pair Handling ===");
        
        // Test various surrogate scenarios
        char highSurrogate = '\uD800';  // High surrogate
        char lowSurrogate = '\uDC00';   // Low surrogate
        
        // Valid surrogate pair (represents U+10000)
        String validPair = new String(new char[]{highSurrogate, lowSurrogate});
        System.out.println("Valid surrogate pair:");
        System.out.println("  String: '" + validPair + "' (length: " + validPair.length() + ")");
        System.out.println("  Code point count: " + validPair.codePointCount(0, validPair.length()));
        int codePoint = validPair.codePointAt(0);
        System.out.printf("  Code point: U+%04X%n", codePoint);
        
        // Unpaired surrogates
        String unpairedHigh = new String(new char[]{highSurrogate});
        String unpairedLow = new String(new char[]{lowSurrogate});
        
        System.out.println("\nUnpaired surrogates:");
        System.out.println("  High surrogate alone: '" + unpairedHigh + "' (length: " + unpairedHigh.length() + ")");
        System.out.println("  Low surrogate alone: '" + unpairedLow + "' (length: " + unpairedLow.length() + ")");
        
        // Test encoding unpaired surrogates
        testSurrogateEncoding(unpairedHigh, "Unpaired high surrogate");
        testSurrogateEncoding(unpairedLow, "Unpaired low surrogate");
        testSurrogateEncoding(validPair, "Valid surrogate pair");
        
        // Wrong order surrogates
        String wrongOrder = new String(new char[]{lowSurrogate, highSurrogate});
        System.out.println("\nWrong order surrogates: '" + wrongOrder + "'");
        testSurrogateEncoding(wrongOrder, "Wrong order surrogates");
    }
    
    private static void testSurrogateEncoding(String input, String description) {
        System.out.println("  " + description + ":");
        
        Charset[] charsets = {StandardCharsets.UTF_8, StandardCharsets.UTF_16};
        
        for (Charset charset : charsets) {
            try {
                byte[] encoded = input.getBytes(charset);
                String decoded = new String(encoded, charset);
                
                boolean roundTripOK = input.equals(decoded);
                System.out.println("    " + charset.name() + ": " + 
                    encoded.length + " bytes, round-trip " + (roundTripOK ? "✓" : "✗"));
                
                if (!roundTripOK) {
                    System.out.println("      Original length: " + input.length());
                    System.out.println("      Decoded length: " + decoded.length());
                }
                
            } catch (Exception e) {
                System.out.println("    " + charset.name() + ": Error - " + e.getMessage());
            }
        }
    }
}