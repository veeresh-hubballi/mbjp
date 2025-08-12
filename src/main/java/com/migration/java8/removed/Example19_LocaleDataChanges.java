package com.migration.java8.removed;

import java.util.Locale;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.text.NumberFormat;
import java.util.Currency;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Uses older locale data (LDML 2.0)
 * JDK 11 BEHAVIOR: Uses updated CLDR locale data, different formatting
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different output format for same locale operations
 * 
 * MIGRATION FIX: Update application to handle new locale data or use compatibility flags
 * EFFORT LEVEL: Moderate
 */
public class Example19_LocaleDataChanges {
    
    public static void main(String[] args) {
        demonstrateDateFormatChanges();
        demonstrateNumberFormatChanges();
        demonstrateLocaleDisplayChanges();
        demonstrateCurrencyChanges();
    }
    
    public static void demonstrateDateFormatChanges() {
        System.out.println("=== Date Format Changes ===");
        
        Date testDate = new Date();
        Locale[] testLocales = {
            Locale.GERMAN,
            Locale.FRENCH,
            new Locale("ar", "SA"), // Arabic Saudi Arabia
            new Locale("zh", "CN")  // Chinese China
        };
        
        for (Locale locale : testLocales) {
            DateFormat shortFormat = DateFormat.getDateInstance(DateFormat.SHORT, locale);
            DateFormat mediumFormat = DateFormat.getDateInstance(DateFormat.MEDIUM, locale);
            
            System.out.println("Locale: " + locale);
            System.out.println("  Short: " + shortFormat.format(testDate));
            System.out.println("  Medium: " + mediumFormat.format(testDate));
        }
    }
    
    public static void demonstrateNumberFormatChanges() {
        System.out.println("\n=== Number Format Changes ===");
        
        double testNumber = 1234567.89;
        Locale[] testLocales = {
            Locale.GERMAN,
            Locale.FRENCH,
            new Locale("hi", "IN"), // Hindi India
            new Locale("ar", "EG")  // Arabic Egypt
        };
        
        for (Locale locale : testLocales) {
            NumberFormat numberFormat = NumberFormat.getInstance(locale);
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
            
            System.out.println("Locale: " + locale);
            System.out.println("  Number: " + numberFormat.format(testNumber));
            try {
                System.out.println("  Currency: " + currencyFormat.format(testNumber));
            } catch (Exception e) {
                System.out.println("  Currency: Error - " + e.getMessage());
            }
        }
    }
    
    public static void demonstrateLocaleDisplayChanges() {
        System.out.println("\n=== Locale Display Changes ===");
        
        Locale[] testLocales = {
            new Locale("zh", "Hans", "CN"), // Chinese Simplified China
            new Locale("zh", "Hant", "TW"), // Chinese Traditional Taiwan
            new Locale("sr", "Latn", "RS"), // Serbian Latin Serbia
            new Locale("sr", "Cyrl", "RS")  // Serbian Cyrillic Serbia
        };
        
        for (Locale locale : testLocales) {
            System.out.println("Locale: " + locale);
            System.out.println("  Display Name: " + locale.getDisplayName());
            System.out.println("  Display Country: " + locale.getDisplayCountry());
            System.out.println("  Display Language: " + locale.getDisplayLanguage());
            if (!locale.getScript().isEmpty()) {
                System.out.println("  Display Script: " + locale.getDisplayScript());
            }
        }
    }
    
    public static void demonstrateCurrencyChanges() {
        System.out.println("\n=== Currency Changes ===");
        
        String[] currencyCodes = {"EUR", "USD", "JPY", "INR", "CNY"};
        
        for (String code : currencyCodes) {
            try {
                Currency currency = Currency.getInstance(code);
                System.out.println("Currency: " + code);
                System.out.println("  Display Name: " + currency.getDisplayName());
                System.out.println("  Symbol: " + currency.getSymbol());
                System.out.println("  Fraction Digits: " + currency.getDefaultFractionDigits());
            } catch (Exception e) {
                System.out.println("Currency " + code + " error: " + e.getMessage());
            }
        }
    }
    
    // Migration considerations (commented out)
    /*
    // To use old behavior in JDK 11, set system property:
    // -Djava.locale.providers=COMPAT,CLDR
    // or
    // -Djava.locale.providers=JRE,SPI
    
    public static void migrationOptions() {
        // Check which locale providers are being used
        System.out.println("Locale providers: " + 
            System.getProperty("java.locale.providers", "default"));
            
        // For consistent behavior across JDK versions, consider:
        // 1. Using ICU4J library for consistent locale behavior
        // 2. Explicitly formatting with known patterns
        // 3. Testing locale-sensitive code on target JDK version
    }
    */
}