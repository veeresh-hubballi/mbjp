package com.migration.java8.strings;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: String.split() behavior with certain edge cases
 * JDK 11 BEHAVIOR: Minor changes in split behavior and performance optimizations
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different array results from String.split() in edge cases
 * 
 * MIGRATION FIX: Review and test split() usage, especially with empty strings and limits
 * EFFORT LEVEL: Simple
 */
public class Example62_StringSplitBehavior {
    
    public static void main(String[] args) {
        testBasicSplitBehavior();
        testEmptyStringSplit();
        testLimitParameterBehavior();
        testRegexOptimizations();
        testSpecialCharacters();
    }
    
    private static void testBasicSplitBehavior() {
        System.out.println("=== Basic Split Behavior ===");
        
        String[] testStrings = {
            "apple,banana,cherry",
            "a,b,c,",
            ",a,b,c",
            ",,a,,b,,",
            "",
            ","
        };
        
        for (String testStr : testStrings) {
            System.out.println("Input: '" + testStr + "'");
            
            String[] result = testStr.split(",");
            System.out.println("  split(','): " + Arrays.toString(result));
            System.out.println("  Length: " + result.length);
            
            // Test with limit
            String[] resultWithLimit = testStr.split(",", -1);
            System.out.println("  split(',', -1): " + Arrays.toString(resultWithLimit));
            System.out.println("  Length with -1 limit: " + resultWithLimit.length);
            
            System.out.println();
        }
    }
    
    private static void testEmptyStringSplit() {
        System.out.println("=== Empty String Split Behavior ===");
        
        String emptyString = "";
        
        // Test different delimiters with empty string
        String[] delimiters = {",", "\\s+", "\\.", "a", ""};
        
        for (String delimiter : delimiters) {
            try {
                String[] result = emptyString.split(delimiter);
                System.out.println("Empty string split by '" + delimiter + "': " + Arrays.toString(result));
                System.out.println("  Length: " + result.length);
                
                // Test with -1 limit
                String[] resultWithLimit = emptyString.split(delimiter, -1);
                System.out.println("  With -1 limit: " + Arrays.toString(resultWithLimit));
                System.out.println("  Length with -1 limit: " + resultWithLimit.length);
                
            } catch (Exception e) {
                System.out.println("Error splitting empty string by '" + delimiter + "': " + e.getMessage());
            }
            System.out.println();
        }
    }
    
    private static void testLimitParameterBehavior() {
        System.out.println("=== Limit Parameter Behavior ===");
        
        String testString = "a,b,c,d,e";
        System.out.println("Input: '" + testString + "'");
        
        // Test different limit values
        int[] limits = {-1, 0, 1, 2, 3, 4, 5, 10};
        
        for (int limit : limits) {
            String[] result = testString.split(",", limit);
            System.out.println("  limit " + limit + ": " + Arrays.toString(result) + " (length: " + result.length + ")");
        }
        
        // Test with trailing empty strings
        String trailingEmpty = "a,b,c,,,";
        System.out.println("\nInput with trailing empties: '" + trailingEmpty + "'");
        
        for (int limit : new int[]{-1, 0, 10}) {
            String[] result = trailingEmpty.split(",", limit);
            System.out.println("  limit " + limit + ": " + Arrays.toString(result) + " (length: " + result.length + ")");
        }
    }
    
    private static void testRegexOptimizations() {
        System.out.println("\n=== Regex Optimizations ===");
        
        String testString = "The quick brown fox jumps over the lazy dog";
        System.out.println("Input: '" + testString + "'");
        
        // Test performance of different split approaches
        int iterations = 100000;
        
        // Method 1: String.split() - optimized for simple cases
        long startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            testString.split(" ");
        }
        long stringSplitTime = System.nanoTime() - startTime;
        
        // Method 2: Pattern.split() - full regex engine
        Pattern pattern = Pattern.compile(" ");
        startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            pattern.split(testString);
        }
        long patternSplitTime = System.nanoTime() - startTime;
        
        // Method 3: Manual string parsing (baseline)
        startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            testString.split(" ", -1); // Force array allocation
        }
        long manualTime = System.nanoTime() - startTime;
        
        System.out.println("Performance comparison (" + iterations + " iterations):");
        System.out.println("  String.split(' '): " + (stringSplitTime / 1_000_000) + " ms");
        System.out.println("  Pattern.split(): " + (patternSplitTime / 1_000_000) + " ms");
        System.out.println("  Manual parsing: " + (manualTime / 1_000_000) + " ms");
        
        if (stringSplitTime > 0) {
            System.out.println("  Pattern vs String split: " + ((double) patternSplitTime / stringSplitTime) + "x");
        }
        
        // Test different types of delimiters
        testDelimiterOptimization(testString, " ");      // Simple character
        testDelimiterOptimization(testString, "\\s+");   // Regex
        testDelimiterOptimization(testString, "[aeiou]"); // Character class
    }
    
    private static void testDelimiterOptimization(String input, String delimiter) {
        try {
            String[] result = input.split(delimiter);
            System.out.println("Split by '" + delimiter + "': " + result.length + " parts");
            
            if (result.length <= 5) {
                System.out.println("  Result: " + Arrays.toString(result));
            } else {
                System.out.println("  First few: " + Arrays.toString(Arrays.copyOf(result, 3)) + " ...");
            }
        } catch (Exception e) {
            System.out.println("Error with delimiter '" + delimiter + "': " + e.getMessage());
        }
    }
    
    private static void testSpecialCharacters() {
        System.out.println("\n=== Special Character Handling ===");
        
        // Test special regex characters
        String[] specialCases = {
            "a.b.c",     // Dot (special in regex)
            "a*b*c",     // Asterisk (special in regex) 
            "a+b+c",     // Plus (special in regex)
            "a?b?c",     // Question mark (special in regex)
            "a|b|c",     // Pipe (special in regex)
            "a[b]c",     // Brackets (special in regex)
            "a(b)c",     // Parentheses (special in regex)
            "a{b}c",     // Braces (special in regex)
            "a\\b\\c",   // Backslashes
            "a$b^c"      // Dollar and caret (special in regex)
        };
        
        for (String testCase : specialCases) {
            System.out.println("Input: '" + testCase + "'");
            
            // Extract the special character (middle character)
            if (testCase.length() >= 3) {
                String delimiter = String.valueOf(testCase.charAt(1));
                
                try {
                    String[] result = testCase.split(Pattern.quote(delimiter));
                    System.out.println("  Quoted split: " + Arrays.toString(result));
                } catch (Exception e) {
                    System.out.println("  Quoted split error: " + e.getMessage());
                }
                
                try {
                    String[] result = testCase.split(delimiter);
                    System.out.println("  Direct split: " + Arrays.toString(result));
                } catch (Exception e) {
                    System.out.println("  Direct split error: " + e.getMessage());
                }
            }
            System.out.println();
        }
    }
}