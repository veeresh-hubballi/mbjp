package com.migration.java8.strings;

import java.text.Collator;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * BREAKING CHANGE TYPE: Data/Behavioral
 * 
 * JAVA 8 BEHAVIOR: Different locale data, CLDR version, formatting rules
 * JDK 11 BEHAVIOR: Updated locale data provider, newer CLDR version, changed formatting
 * 
 * ERROR TYPE: Formatting differences, missing locale data
 * ERROR MESSAGE: Different formatting output, locale not available
 * 
 * MIGRATION FIX: Update locale handling code, test formatting outputs, verify locale availability
 * EFFORT LEVEL: Moderate
 */
public class Example70_LocaleAndInternationalization {
    
    public static void main(String[] args) {
        demonstrateLocaleChanges();
        testDateTimeFormatting();
        testNumberFormatting();
        testCurrencyFormatting();
        testCollationChanges();
        testResourceBundleChanges();
        showMigrationGuidance();
    }
    
    private static void demonstrateLocaleChanges() {
        System.out.println("=== Locale Changes Overview ===");
        
        System.out.println("Locale and internationalization changes from Java 8 to JDK 11:");
        System.out.println("1. Updated CLDR (Common Locale Data Repository) version");
        System.out.println("2. Changes in locale data provider");
        System.out.println("3. Different formatting rules for some locales");
        System.out.println("4. Updated currency and timezone data");
        
        // Show available locales
        Locale[] availableLocales = Locale.getAvailableLocales();
        System.out.println("\nTotal available locales: " + availableLocales.length);
        
        // Test specific locales that may have changed
        List<Locale> testLocales = Arrays.asList(
            Locale.US,
            Locale.GERMANY,
            Locale.JAPAN,
            Locale.CHINA,
            new Locale("ar", "SA"), // Arabic (Saudi Arabia)
            new Locale("hi", "IN")  // Hindi (India)
        );
        
        System.out.println("\nTesting key locales:");
        for (Locale locale : testLocales) {
            System.out.println("  " + locale + " - " + locale.getDisplayName());
        }
    }
    
    private static void testDateTimeFormatting() {
        System.out.println("\n=== Date/Time Formatting Changes ===");
        
        LocalDateTime testDateTime = LocalDateTime.of(2023, 12, 25, 14, 30, 0);
        System.out.println("Test date/time: " + testDateTime);
        
        List<Locale> testLocales = Arrays.asList(
            Locale.US,
            Locale.GERMANY,
            Locale.JAPAN,
            new Locale("ar", "SA")
        );
        
        for (Locale locale : testLocales) {
            System.out.println("\nLocale: " + locale.getDisplayName());
            
            try {
                // Test different formatting styles
                DateTimeFormatter shortFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(locale);
                DateTimeFormatter mediumFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(locale);
                DateTimeFormatter longFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG).withLocale(locale);
                
                System.out.println("  Short:  " + testDateTime.format(shortFormatter));
                System.out.println("  Medium: " + testDateTime.format(mediumFormatter));
                System.out.println("  Long:   " + testDateTime.format(longFormatter));
                
                // Test legacy DateFormat for comparison
                DateFormat legacyFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, locale);
                java.util.Date legacyDate = java.sql.Timestamp.valueOf(testDateTime);
                System.out.println("  Legacy: " + legacyFormat.format(legacyDate));
                
            } catch (Exception e) {
                System.out.println("  Error formatting for " + locale + ": " + e.getMessage());
            }
        }
    }
    
    private static void testNumberFormatting() {
        System.out.println("\n=== Number Formatting Changes ===");
        
        double testNumber = 1234567.89;
        System.out.println("Test number: " + testNumber);
        
        List<Locale> testLocales = Arrays.asList(
            Locale.US,
            Locale.GERMANY,
            Locale.FRANCE,
            new Locale("hi", "IN")
        );
        
        for (Locale locale : testLocales) {
            System.out.println("\nLocale: " + locale.getDisplayName());
            
            try {
                NumberFormat numberFormat = NumberFormat.getNumberInstance(locale);
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
                NumberFormat percentFormat = NumberFormat.getPercentInstance(locale);
                
                System.out.println("  Number:   " + numberFormat.format(testNumber));
                System.out.println("  Currency: " + currencyFormat.format(testNumber));
                System.out.println("  Percent:  " + percentFormat.format(testNumber / 100));
                
            } catch (Exception e) {
                System.out.println("  Error formatting for " + locale + ": " + e.getMessage());
            }
        }
    }
    
    private static void testCurrencyFormatting() {
        System.out.println("\n=== Currency Formatting Changes ===");
        
        double amount = 1234.56;
        System.out.println("Test amount: " + amount);
        
        // Test currencies that may have changed
        String[] currencyCodes = {"USD", "EUR", "JPY", "GBP", "CNY", "INR"};
        
        for (String currencyCode : currencyCodes) {
            try {
                Currency currency = Currency.getInstance(currencyCode);
                System.out.println("\nCurrency: " + currencyCode + " (" + currency.getDisplayName() + ")");
                System.out.println("  Symbol: " + currency.getSymbol());
                System.out.println("  Default fraction digits: " + currency.getDefaultFractionDigits());
                
                // Format with different locales
                List<Locale> locales = Arrays.asList(Locale.US, Locale.GERMANY, Locale.JAPAN);
                for (Locale locale : locales) {
                    try {
                        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
                        currencyFormat.setCurrency(currency);
                        System.out.println("  " + locale.getCountry() + ": " + currencyFormat.format(amount));
                    } catch (Exception e) {
                        System.out.println("  " + locale.getCountry() + ": Error - " + e.getMessage());
                    }
                }
                
            } catch (Exception e) {
                System.out.println("Currency " + currencyCode + " error: " + e.getMessage());
            }
        }
    }
    
    private static void testCollationChanges() {
        System.out.println("\n=== Collation Changes ===");
        
        String[] testStrings = {
            "café", "cafe", "naïve", "naive", 
            "résumé", "resume", "Åpfel", "Apfel",
            "测试", "測試", "テスト", "테스트"
        };
        
        System.out.println("Test strings: " + Arrays.toString(testStrings));
        
        List<Locale> testLocales = Arrays.asList(
            Locale.US,
            Locale.FRANCE,
            Locale.GERMANY,
            new Locale("zh", "CN")
        );
        
        for (Locale locale : testLocales) {
            System.out.println("\nCollation for " + locale.getDisplayName() + ":");
            
            try {
                Collator collator = Collator.getInstance(locale);
                String[] sorted = testStrings.clone();
                Arrays.sort(sorted, collator);
                
                System.out.println("  Sorted: " + Arrays.toString(sorted));
                
                // Test specific comparisons that might have changed
                int cafeComparison = collator.compare("café", "cafe");
                System.out.println("  'café' vs 'cafe': " + cafeComparison);
                
            } catch (Exception e) {
                System.out.println("  Error with collation: " + e.getMessage());
            }
        }
    }
    
    private static void testResourceBundleChanges() {
        System.out.println("\n=== Resource Bundle Changes ===");
        
        System.out.println("Testing resource bundle behavior changes:");
        
        // Test system resource bundles that might have changed
        String[] bundleNames = {
            "sun.util.resources.LocaleNames",
            "sun.util.resources.TimeZoneNames",
            "sun.util.resources.CurrencyNames"
        };
        
        for (String bundleName : bundleNames) {
            try {
                System.out.println("\nTesting bundle: " + bundleName);
                
                // Try to load with different locales
                List<Locale> testLocales = Arrays.asList(Locale.US, Locale.GERMANY, Locale.JAPAN);
                
                for (Locale locale : testLocales) {
                    try {
                        ResourceBundle bundle = ResourceBundle.getBundle(bundleName, locale);
                        System.out.println("  " + locale + ": Available (" + bundle.keySet().size() + " keys)");
                    } catch (Exception e) {
                        System.out.println("  " + locale + ": " + e.getClass().getSimpleName());
                    }
                }
                
            } catch (Exception e) {
                System.out.println("Bundle " + bundleName + " error: " + e.getMessage());
            }
        }
    }
    
    private static void showMigrationGuidance() {
        System.out.println("\n=== Migration Guidance ===");
        
        System.out.println("Locale and internationalization migration steps:");
        System.out.println("1. Test all locale-dependent formatting outputs");
        System.out.println("2. Verify currency and number formatting");
        System.out.println("3. Check date/time formatting across locales");
        System.out.println("4. Validate collation and sorting behavior");
        System.out.println("5. Test resource bundle loading");
        
        System.out.println("\nPotential issues to watch for:");
        System.out.println("1. Different formatting output for same locale");
        System.out.println("2. Changed currency symbols or names");
        System.out.println("3. Modified date/time patterns");
        System.out.println("4. Updated collation rules");
        System.out.println("5. Missing or changed locale data");
        
        System.out.println("\nJDK 11 improvements:");
        System.out.println("1. Updated CLDR data (more accurate locale information)");
        System.out.println("2. Better Unicode support");
        System.out.println("3. Improved timezone handling");
        System.out.println("4. Enhanced currency support");
        
        migrationFixExamples();
    }
    
    private static void migrationFixExamples() {
        System.out.println("\n=== Migration Fix Examples ===");
        
        System.out.println("❌ Problematic code (assumptions about formatting):");
        System.out.println("   if (dateFormat.format(date).contains(\"/\")) { ... }");
        System.out.println("   String currency = NumberFormat.getCurrencyInstance().format(amount);");
        
        System.out.println("\n✅ Robust code (explicit formatting):");
        System.out.println("   DateTimeFormatter formatter = DateTimeFormatter.ofPattern(\"yyyy-MM-dd\");");
        System.out.println("   NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);");
        
        // Demonstrate proper locale handling
        System.out.println("\nProper locale handling example:");
        try {
            double amount = 1234.56;
            LocalDateTime now = LocalDateTime.now();
            
            // Explicit locale specification
            Locale targetLocale = Locale.US;
            
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(targetLocale);
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
                    .withLocale(targetLocale);
            
            System.out.println("  Amount: " + currencyFormat.format(amount));
            System.out.println("  Date: " + now.format(dateFormatter));
            System.out.println("  ✅ Consistent formatting with explicit locale");
            
        } catch (Exception e) {
            System.out.println("Migration fix example failed: " + e.getMessage());
        }
    }
}