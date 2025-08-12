package com.migration.java8.removed;

import sun.font.FontManager;
import sun.font.FontManagerFactory;
import java.awt.Font;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: sun.font.FontManager and related classes accessible
 * JDK 11 BEHAVIOR: Classes not accessible, IllegalAccessError
 * 
 * ERROR TYPE: IllegalAccessError
 * ERROR MESSAGE: class cannot access class sun.font.FontManager
 * 
 * MIGRATION FIX: Use standard java.awt.Font APIs or GraphicsEnvironment
 * EFFORT LEVEL: Moderate
 */
public class Example12_SunFontFontManager {
    
    public static void main(String[] args) {
        try {
            // Access font manager directly
            FontManager fontManager = FontManagerFactory.getInstance();
            
            // Get font information using internal APIs
            System.out.println("Font manager: " + fontManager.getClass().getName());
            
            // Access internal font methods (will fail in JDK 11)
            String[] fontNames = fontManager.getInstalledFontFamilyNames();
            System.out.println("Available fonts: " + fontNames.length);
            
            for (int i = 0; i < Math.min(5, fontNames.length); i++) {
                System.out.println("Font: " + fontNames[i]);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    public static void migrationFix() {
        // Use standard GraphicsEnvironment API
        java.awt.GraphicsEnvironment ge = 
            java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
        
        String[] fontFamilies = ge.getAvailableFontFamilyNames();
        System.out.println("Available font families: " + fontFamilies.length);
        
        for (int i = 0; i < Math.min(5, fontFamilies.length); i++) {
            System.out.println("Font family: " + fontFamilies[i]);
        }
        
        // Get system fonts
        Font[] allFonts = ge.getAllFonts();
        System.out.println("Total fonts: " + allFonts.length);
        
        // Create font with standard API
        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        System.out.println("Created font: " + font.getFontName());
    }
    */
}