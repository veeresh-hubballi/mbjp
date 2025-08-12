package com.migration.java8.strings;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Uses Unicode 6.2.0
 * JDK 11 BEHAVIOR: Uses Unicode 10.0.0 (or later)
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different Unicode property results, character classification changes
 * 
 * MIGRATION FIX: Review Unicode-dependent code, test with newer Unicode standards
 * EFFORT LEVEL: Moderate
 */
public class Example63_UnicodeVersionDifferences {
    
    public static void main(String[] args) {
        testUnicodeVersionInfo();
        testNewUnicodeCharacters();
        testCharacterProperties();
        testEmojiHandling();
        testNormalizationChanges();
    }
    
    private static void testUnicodeVersionInfo() {
        System.out.println("=== Unicode Version Information ===");
        
        // Get Unicode version info (available in newer JDKs)
        try {
            // This is available in JDK 11+
            // Character.UnicodeBlock and Character.UnicodeScript provide version info
            System.out.println("Testing Unicode version-dependent features...");
            
            // Test some characters that were added in different Unicode versions
            int[] testCodePoints = {
                0x1F600, // 😀 GRINNING FACE (Unicode 6.1)
                0x1F910, // 🤐 ZIPPER-MOUTH FACE (Unicode 8.0)
                0x1F920, // 🤠 COWBOY HAT FACE (Unicode 9.0)
                0x1F973, // 🥳 PARTYING FACE (Unicode 11.0)
                0x1F9DA, // 🧚 FAIRY (Unicode 10.0)
            };
            
            for (int codePoint : testCodePoints) {
                if (Character.isValidCodePoint(codePoint)) {
                    String character = new String(Character.toChars(codePoint));
                    System.out.println("U+" + Integer.toHexString(codePoint).toUpperCase() + 
                                     ": " + character + " - Valid: " + Character.isDefined(codePoint));
                    
                    // Test character properties
                    System.out.println("  Type: " + Character.getType(codePoint));
                    System.out.println("  Name: " + Character.getName(codePoint));
                } else {
                    System.out.println("U+" + Integer.toHexString(codePoint).toUpperCase() + ": Invalid code point");
                }
            }
            
        } catch (Exception e) {
            System.out.println("Unicode version test failed: " + e.getMessage());
        }
    }
    
    private static void testNewUnicodeCharacters() {
        System.out.println("\n=== New Unicode Characters ===");
        
        // Characters that might not be available in older Unicode versions
        String[] newCharacters = {
            "🤔", // THINKING FACE (Unicode 8.0)
            "🙄", // FACE WITH ROLLING EYES (Unicode 8.0)
            "🤷", // SHRUGGING (Unicode 9.0)
            "🤦", // FACE PALM (Unicode 9.0)
            "🥰", // SMILING FACE WITH HEARTS (Unicode 11.0)
            "🥺", // PLEADING FACE (Unicode 11.0)
            "👨‍💻", // MAN TECHNOLOGIST (Unicode 8.0 with ZWJ sequence)
            "👩‍🚀", // WOMAN ASTRONAUT (Unicode 8.0 with ZWJ sequence)
        };
        
        for (String character : newCharacters) {
            System.out.println("Character: " + character);
            
            // Analyze each code point in the character
            int[] codePoints = character.codePoints().toArray();
            System.out.println("  Code points: " + codePoints.length);
            
            for (int i = 0; i < codePoints.length; i++) {
                int cp = codePoints[i];
                System.out.println("    " + i + ": U+" + Integer.toHexString(cp).toUpperCase() + 
                                 " (" + Character.getName(cp) + ")");
                System.out.println("       Defined: " + Character.isDefined(cp));
                System.out.println("       Type: " + getCharacterTypeName(Character.getType(cp)));
            }
            
            // Test string properties
            System.out.println("  String length: " + character.length());
            System.out.println("  Code point count: " + character.codePointCount(0, character.length()));
            System.out.println();
        }
    }
    
    private static void testCharacterProperties() {
        System.out.println("=== Character Properties Testing ===");
        
        // Test characters that might have different properties in different Unicode versions
        char[] testChars = {
            'A', 'a', '1', ' ', '\n', '\t',
            'ñ', 'ü', 'α', 'β', 'π',
            '₹', '€', '¥', '$',
            '🌟', '❤', '✅', '⚠',
        };
        
        for (char c : testChars) {
            System.out.println("Character: '" + c + "' (U+" + Integer.toHexString(c).toUpperCase() + ")");
            System.out.println("  Letter: " + Character.isLetter(c));
            System.out.println("  Digit: " + Character.isDigit(c));
            System.out.println("  Whitespace: " + Character.isWhitespace(c));
            System.out.println("  Uppercase: " + Character.isUpperCase(c));
            System.out.println("  Lowercase: " + Character.isLowerCase(c));
            System.out.println("  Letter or Digit: " + Character.isLetterOrDigit(c));
            System.out.println("  Alphabetic: " + Character.isAlphabetic(c));
            System.out.println("  Ideographic: " + Character.isIdeographic(c));
            System.out.println("  Type: " + getCharacterTypeName(Character.getType(c)));
            System.out.println();
        }
    }
    
    private static void testEmojiHandling() {
        System.out.println("=== Emoji Handling ===");
        
        String[] emojiTests = {
            "😀",        // Simple emoji
            "👨‍💻",      // Compound emoji (man + ZWJ + computer)
            "👨🏽‍💻",    // Compound with skin tone
            "🏳️‍🌈",     // Flag with ZWJ sequence
            "🤷🏻‍♀️",    // Shrugging woman with skin tone
            "👨‍👩‍👧‍👦", // Family emoji
        };
        
        for (String emoji : emojiTests) {
            System.out.println("Emoji: " + emoji);
            System.out.println("  String length (UTF-16 code units): " + emoji.length());
            System.out.println("  Code point count: " + emoji.codePointCount(0, emoji.length()));
            
            // Show individual code points
            int[] codePoints = emoji.codePoints().toArray();
            System.out.println("  Code points:");
            for (int i = 0; i < codePoints.length; i++) {
                int cp = codePoints[i];
                String name = Character.getName(cp);
                if (name == null) {
                    name = "<unnamed>";
                }
                System.out.println("    " + i + ": U+" + Integer.toHexString(cp).toUpperCase() + " " + name);
            }
            
            // Test if recognized as emoji (this is implementation-dependent)
            boolean hasEmojiProperty = emoji.codePoints()
                .anyMatch(cp -> Character.getType(cp) == Character.OTHER_SYMBOL);
            System.out.println("  Contains symbol characters: " + hasEmojiProperty);
            System.out.println();
        }
    }
    
    private static void testNormalizationChanges() {
        System.out.println("=== Unicode Normalization ===");
        
        // Test strings that might normalize differently
        String[] testStrings = {
            "café",           // é as single character
            "cafe\u0301",     // e + combining acute accent
            "Åström",         // Å as single character  
            "A\u030Astro\u0308m", // A + combining ring + o + combining diaeresis
        };
        
        for (String str : testStrings) {
            System.out.println("Original: '" + str + "'");
            System.out.println("  Length: " + str.length());
            System.out.println("  Code point count: " + str.codePointCount(0, str.length()));
            
            // Show code points
            int[] codePoints = str.codePoints().toArray();
            System.out.print("  Code points: ");
            for (int cp : codePoints) {
                System.out.print("U+" + Integer.toHexString(cp).toUpperCase() + " ");
            }
            System.out.println();
            
            // Test normalization (basic check)
            try {
                String normalized = java.text.Normalizer.normalize(str, java.text.Normalizer.Form.NFC);
                boolean isNormalized = str.equals(normalized);
                System.out.println("  NFC normalized: " + isNormalized);
                if (!isNormalized) {
                    System.out.println("  NFC result: '" + normalized + "' (length: " + normalized.length() + ")");
                }
                
                String decomposed = java.text.Normalizer.normalize(str, java.text.Normalizer.Form.NFD);
                System.out.println("  NFD result: '" + decomposed + "' (length: " + decomposed.length() + ")");
                
            } catch (Exception e) {
                System.out.println("  Normalization error: " + e.getMessage());
            }
            System.out.println();
        }
    }
    
    private static String getCharacterTypeName(int type) {
        switch (type) {
            case Character.UPPERCASE_LETTER: return "UPPERCASE_LETTER";
            case Character.LOWERCASE_LETTER: return "LOWERCASE_LETTER";
            case Character.TITLECASE_LETTER: return "TITLECASE_LETTER";
            case Character.MODIFIER_LETTER: return "MODIFIER_LETTER";
            case Character.OTHER_LETTER: return "OTHER_LETTER";
            case Character.NON_SPACING_MARK: return "NON_SPACING_MARK";
            case Character.ENCLOSING_MARK: return "ENCLOSING_MARK";
            case Character.COMBINING_SPACING_MARK: return "COMBINING_SPACING_MARK";
            case Character.DECIMAL_DIGIT_NUMBER: return "DECIMAL_DIGIT_NUMBER";
            case Character.LETTER_NUMBER: return "LETTER_NUMBER";
            case Character.OTHER_NUMBER: return "OTHER_NUMBER";
            case Character.SPACE_SEPARATOR: return "SPACE_SEPARATOR";
            case Character.LINE_SEPARATOR: return "LINE_SEPARATOR";
            case Character.PARAGRAPH_SEPARATOR: return "PARAGRAPH_SEPARATOR";
            case Character.CONTROL: return "CONTROL";
            case Character.FORMAT: return "FORMAT";
            case Character.PRIVATE_USE: return "PRIVATE_USE";
            case Character.SURROGATE: return "SURROGATE";
            case Character.DASH_PUNCTUATION: return "DASH_PUNCTUATION";
            case Character.START_PUNCTUATION: return "START_PUNCTUATION";
            case Character.END_PUNCTUATION: return "END_PUNCTUATION";
            case Character.CONNECTOR_PUNCTUATION: return "CONNECTOR_PUNCTUATION";
            case Character.OTHER_PUNCTUATION: return "OTHER_PUNCTUATION";
            case Character.MATH_SYMBOL: return "MATH_SYMBOL";
            case Character.CURRENCY_SYMBOL: return "CURRENCY_SYMBOL";
            case Character.MODIFIER_SYMBOL: return "MODIFIER_SYMBOL";
            case Character.OTHER_SYMBOL: return "OTHER_SYMBOL";
            case Character.INITIAL_QUOTE_PUNCTUATION: return "INITIAL_QUOTE_PUNCTUATION";
            case Character.FINAL_QUOTE_PUNCTUATION: return "FINAL_QUOTE_PUNCTUATION";
            default: return "UNKNOWN (" + type + ")";
        }
    }
}