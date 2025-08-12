package com.migration.java8.strings;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Regex patterns with older Unicode support
 * JDK 11 BEHAVIOR: Updated regex engine with Unicode 10.0+ support
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different pattern matching results due to Unicode updates
 * 
 * MIGRATION FIX: Test regex patterns with new Unicode characters
 * EFFORT LEVEL: Simple
 */
public class Example65_RegexPatternChanges {
    
    public static void main(String[] args) {
        testUnicodeCharacterClasses();
        testEmojiMatching();
        testPatternPerformance();
        testNewUnicodeProperties();
    }
    
    private static void testUnicodeCharacterClasses() {
        System.out.println("=== Unicode Character Classes ===");
        
        String[] testStrings = {
            "Hello123",
            "Café",
            "αβγ",
            "你好",
            "🙂😀",
            "test@example.com",
            "Price: $50.99"
        };
        
        String[] patterns = {
            "\\p{L}+",           // Unicode letters
            "\\p{Nd}+",          // Unicode decimal digits
            "\\p{P}",            // Unicode punctuation
            "\\p{S}",            // Unicode symbols
            "\\p{IsLatin}+",     // Latin script
            "\\p{IsGreek}+",     // Greek script
            "\\p{IsCJK}+"        // CJK scripts
        };
        
        for (String testStr : testStrings) {
            System.out.println("Testing: '" + testStr + "'");
            
            for (String pattern : patterns) {
                try {
                    Pattern p = Pattern.compile(pattern);
                    Matcher m = p.matcher(testStr);
                    boolean found = m.find();
                    
                    if (found) {
                        System.out.println("  " + pattern + " → '" + m.group() + "'");
                    } else {
                        System.out.println("  " + pattern + " → no match");
                    }
                } catch (Exception e) {
                    System.out.println("  " + pattern + " → error: " + e.getMessage());
                }
            }
            System.out.println();
        }
    }
    
    private static void testEmojiMatching() {
        System.out.println("=== Emoji Pattern Matching ===");
        
        String textWithEmojis = "Hello 😀 World 🌍! How are you? 🤔 Fine 👍";
        System.out.println("Text: " + textWithEmojis);
        
        // Different approaches to match emojis
        String[] emojiPatterns = {
            "[\\u1F600-\\u1F64F]",     // Emoticons block
            "[\\u1F300-\\u1F5FF]",     // Miscellaneous Symbols
            "[\\u1F680-\\u1F6FF]",     // Transport and Map
            "[\\u2600-\\u26FF]",       // Miscellaneous symbols
            "[\\u2700-\\u27BF]",       // Dingbats
            "\\p{So}",                  // Other symbols
            "[\\x{1F600}-\\x{1F64F}]"  // Unicode escape (may not work in older Java)
        };
        
        for (String pattern : emojiPatterns) {
            try {
                Pattern p = Pattern.compile(pattern);
                Matcher m = p.matcher(textWithEmojis);
                
                System.out.println("Pattern: " + pattern);
                int count = 0;
                while (m.find()) {
                    System.out.println("  Found: '" + m.group() + "' at position " + m.start());
                    count++;
                }
                System.out.println("  Total matches: " + count);
                
            } catch (Exception e) {
                System.out.println("Pattern " + pattern + " failed: " + e.getMessage());
            }
            System.out.println();
        }
    }
    
    private static void testPatternPerformance() {
        System.out.println("=== Pattern Performance ===");
        
        String testText = "The quick brown fox jumps over the lazy dog. " +
                         "Pack my box with five dozen liquor jugs. " +
                         "How razorback-jumping frogs can level six piqued gymnasts!";
        
        String[] patterns = {
            "\\b\\w+\\b",        // Word boundaries
            "[a-zA-Z]+",         // ASCII letters
            "\\p{L}+",           // Unicode letters
            "\\d+",              // Digits
            "[aeiou]",           // Vowels
            "qu\\w*"             // Words starting with 'qu'
        };
        
        int iterations = 10000;
        
        for (String patternStr : patterns) {
            System.out.println("Testing pattern: " + patternStr);
            
            // Compile once, use many times
            Pattern pattern = Pattern.compile(patternStr);
            
            long startTime = System.nanoTime();
            int totalMatches = 0;
            
            for (int i = 0; i < iterations; i++) {
                Matcher matcher = pattern.matcher(testText);
                while (matcher.find()) {
                    totalMatches++;
                }
            }
            
            long endTime = System.nanoTime();
            long duration = endTime - startTime;
            
            System.out.println("  Matches per iteration: " + (totalMatches / iterations));
            System.out.println("  Time: " + (duration / 1_000_000) + " ms");
            System.out.println("  Time per match: " + (duration / totalMatches) + " ns");
            System.out.println();
        }
    }
    
    private static void testNewUnicodeProperties() {
        System.out.println("=== New Unicode Properties ===");
        
        // Test newer Unicode properties that might not be available in Java 8
        String[] testStrings = {
            "𝒜ℬ𝒞",     // Mathematical script letters
            "①②③",      // Circled numbers
            "🔤🔥💯",   // Mixed symbols
            "👨‍💻",     // Compound emoji
        };
        
        // Properties that might be available in newer Java versions
        String[] unicodeProperties = {
            "\\p{IsAlphabetic}",
            "\\p{IsIdeographic}",
            "\\p{IsLowercase}",
            "\\p{IsUppercase}",
            "\\p{IsMath}",
            "\\p{IsEmoji}",          // Might not be available
            "\\p{IsEmoji_Presentation}" // Might not be available
        };
        
        for (String testStr : testStrings) {
            System.out.println("Testing: '" + testStr + "'");
            
            for (String property : unicodeProperties) {
                try {
                    Pattern pattern = Pattern.compile(property);
                    Matcher matcher = pattern.matcher(testStr);
                    
                    StringBuilder matches = new StringBuilder();
                    while (matcher.find()) {
                        if (matches.length() > 0) matches.append(", ");
                        matches.append("'").append(matcher.group()).append("'");
                    }
                    
                    if (matches.length() > 0) {
                        System.out.println("  " + property + " → " + matches);
                    } else {
                        System.out.println("  " + property + " → no matches");
                    }
                    
                } catch (Exception e) {
                    System.out.println("  " + property + " → not supported: " + e.getMessage());
                }
            }
            System.out.println();
        }
    }
}