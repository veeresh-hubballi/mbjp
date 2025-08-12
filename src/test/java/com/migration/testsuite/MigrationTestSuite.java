package com.migration.testsuite;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.condition.EnabledOnJre;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Comprehensive test suite for Java 8 to JDK 11+ migration examples.
 * 
 * This test suite validates all 100 examples across 9 categories:
 * 1. Removed APIs and Internal Classes (20 examples)
 * 2. Nashorn JavaScript Engine (10 examples)
 * 3. Class Loading and Reflection Changes (15 examples)
 * 4. Security and Crypto Changes (10 examples)
 * 5. GC and Memory Management (8 examples)
 * 6. String and Character Handling (8 examples)
 * 7. Module System Conflicts (12 examples)
 * 8. XML and Web Services (10 examples)
 * 9. Tool and Command Changes (7 examples)
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Java 8 to JDK 11+ Migration Test Suite")
public class MigrationTestSuite {
    
    private TestExecutionTracker tracker;
    private Map<String, Class<?>> exampleClasses;
    
    @BeforeAll
    void setupTestSuite() {
        System.out.println("=== Java 8 to JDK 11+ Migration Test Suite ===");
        System.out.println("Initializing comprehensive validation of 100 migration examples");
        
        tracker = new TestExecutionTracker();
        exampleClasses = new HashMap<>();
        
        loadExampleClasses();
        printEnvironmentInfo();
    }
    
    private void loadExampleClasses() {
        System.out.println("\nLoading example classes for testing...");
        
        // Define all example classes by category
        String[][] categoryClasses = {
            // Category 1: Removed APIs (Examples 1-20)
            {"com.migration.java8.removed.Example01_SunMiscBase64", 
             "com.migration.java8.removed.Example02_ThreadStopDestroy",
             "com.migration.java8.removed.Example03_AWTSystemColorDesktop",
             "com.migration.java8.removed.Example04_SecurityPolicyRefresh",
             "com.migration.java8.removed.Example05_RMIRegistryStubs",
             "com.migration.java8.removed.Example06_CORBARemoval",
             "com.migration.java8.removed.Example07_ObserverObservable",
             "com.migration.java8.removed.Example08_LogManagerReset",
             "com.migration.java8.removed.Example09_SecurityManagerCheckMethods",
             "com.migration.java8.removed.Example10_ThreadGroupMethods",
             "com.migration.java8.removed.Example11_RuntimeTracingMethods",
             "com.migration.java8.removed.Example12_SystemRunFinalizersExit",
             "com.migration.java8.removed.Example13_ClassLoaderSystemExtension",
             "com.migration.java8.removed.Example14_FileDescriptorSync",
             "com.migration.java8.removed.Example15_ReferenceClone",
             "com.migration.java8.removed.Example16_ThreadLocalInitialValue",
             "com.migration.java8.removed.Example17_PackageImplementationVersion",
             "com.migration.java8.removed.Example18_CollectionsSynchronized",
             "com.migration.java8.removed.Example19_ReflectionCallerSensitive",
             "com.migration.java8.removed.Example20_SystemLoadLibrary"},
            
            // Category 2: Nashorn (Examples 21-30)
            {"com.migration.java8.nashorn.Example21_NashornEngine",
             "com.migration.java8.nashorn.Example22_ScriptEngineFactory",
             "com.migration.java8.nashorn.Example23_JavaScriptExecution",
             "com.migration.java8.nashorn.Example24_ScriptContext",
             "com.migration.java8.nashorn.Example25_JavaObjectAccess",
             "com.migration.java8.nashorn.Example26_JSObjectConversion",
             "com.migration.java8.nashorn.Example27_CompiledScript",
             "com.migration.java8.nashorn.Example28_InvocableInterface",
             "com.migration.java8.nashorn.Example29_BindingsScope",
             "com.migration.java8.nashorn.Example30_MigrationToGraalVM"},
            
            // Category 3: Class Loading (Examples 31-45)
            {"com.migration.java8.classloading.Example31_ClassLoaderHierarchy",
             "com.migration.java8.classloading.Example32_ExtensionClassLoader",
             "com.migration.java8.classloading.Example33_BootstrapClassLoader",
             "com.migration.java8.classloading.Example34_URLClassLoader",
             "com.migration.java8.classloading.Example35_ReflectionWarnings",
             "com.migration.java8.classloading.Example36_IllegalAccessException",
             "com.migration.java8.classloading.Example37_ModuleReflection",
             "com.migration.java8.classloading.Example38_MethodHandles",
             "com.migration.java8.classloading.Example39_InternalAPIAccess",
             "com.migration.java8.classloading.Example40_WeakReference",
             "com.migration.java8.classloading.Example41_ServiceLoader",
             "com.migration.java8.classloading.Example42_StackWalkerAPI",
             "com.migration.java8.classloading.Example43_CallerClass",
             "com.migration.java8.classloading.Example44_ProxyGeneration",
             "com.migration.java8.classloading.Example45_AnnotationProcessing"},
            
            // Category 4: Security (Examples 46-55)
            {"com.migration.java8.security.Example46_TLSVersions",
             "com.migration.java8.security.Example47_CertificateValidation",
             "com.migration.java8.security.Example48_CryptoAlgorithms",
             "com.migration.java8.security.Example49_SecurityManagerDeprecation",
             "com.migration.java8.security.Example50_DNSCacheBehavior",
             "com.migration.java8.security.Example51_KeyStoreTypes",
             "com.migration.java8.security.Example52_SecureRandomProviders",
             "com.migration.java8.security.Example53_CipherSuiteChanges",
             "com.migration.java8.security.Example54_PKIXValidation",
             "com.migration.java8.security.Example55_SecurityPolicyFiles"},
            
            // Category 5: GC (Examples 56-63)
            {"com.migration.java8.gc.Example56_GCAlgorithmChanges",
             "com.migration.java8.gc.Example57_MetaspaceChanges",
             "com.migration.java8.gc.Example58_CompactStringsMemoryImpact",
             "com.migration.java8.gc.Example59_GCLoggingChanges",
             "com.migration.java8.gc.Example60_ConcurrentMarkSweepDeprecation",
             "com.migration.java8.gc.Example61_G1GCDefault",
             "com.migration.java8.gc.Example62_FinalizerDeprecation",
             "com.migration.java8.gc.Example63_MemoryLayoutChanges"},
            
            // Category 6: Strings (Examples 64-71)
            {"com.migration.java8.strings.Example64_CompactStrings",
             "com.migration.java8.strings.Example65_StringDeduplication",
             "com.migration.java8.strings.Example66_CharacterEncodingEdgeCases",
             "com.migration.java8.strings.Example67_StringBuilderCapacity",
             "com.migration.java8.strings.Example68_StringPoolBehavior",
             "com.migration.java8.strings.Example69_RegexPatternUpdates",
             "com.migration.java8.strings.Example70_NormalizationChanges",
             "com.migration.java8.strings.Example71_LocaleStringHandling"},
            
            // Category 7: Modules (Examples 72-83)
            {"com.migration.java8.modules.Example72_ModuleAccessRestrictions",
             "com.migration.java8.modules.Example73_IllegalAccessWarnings",
             "com.migration.java8.modules.Example74_ModulePathVsClasspath",
             "com.migration.java8.modules.Example75_SplitPackageIssues",
             "com.migration.java8.modules.Example76_AutomaticModuleNames",
             "com.migration.java8.modules.Example77_ServiceLoaderModuleChanges",
             "com.migration.java8.modules.Example78_AddExportsRequirements",
             "com.migration.java8.modules.Example79_ReflectionModuleRestrictions",
             "com.migration.java8.modules.Example80_ClassloaderHierarchyChanges",
             "com.migration.java8.modules.Example81_ModuleInfoRequirements",
             "com.migration.java8.modules.Example82_UnnamedModuleInteractions",
             "com.migration.java8.modules.Example83_ModuleVersioningIssues"},
            
            // Category 8: XML (Examples 84-93)
            {"com.migration.java8.xml.Example84_XMLSchemaValidationChanges",
             "com.migration.java8.xml.Example85_XPathChanges",
             "com.migration.java8.xml.Example86_XMLTransformationChanges",
             "com.migration.java8.xml.Example87_DOMParserChanges",
             "com.migration.java8.xml.Example88_SAXParserEvolution",
             "com.migration.java8.xml.Example89_XMLEventReaderChanges",
             "com.migration.java8.xml.Example90_WebServicesChanges"},
            
            // Category 9: Tools (Examples 94-100)
            {"com.migration.java8.tools.Example94_JavacChanges",
             "com.migration.java8.tools.Example95_JavapChanges",
             "com.migration.java8.tools.Example96_JarToolChanges",
             "com.migration.java8.tools.Example97_JavadocChanges",
             "com.migration.java8.tools.Example98_JshellIntroduction",
             "com.migration.java8.tools.Example99_JlinkTool",
             "com.migration.java8.tools.Example100_JdepsChanges"}
        };
        
        int totalLoaded = 0;
        for (int category = 0; category < categoryClasses.length; category++) {
            for (String className : categoryClasses[category]) {
                try {
                    Class<?> clazz = Class.forName(className);
                    exampleClasses.put(className, clazz);
                    totalLoaded++;
                } catch (ClassNotFoundException e) {
                    System.err.println("Warning: Could not load class " + className);
                    tracker.recordLoadingFailure(className, e);
                }
            }
        }
        
        System.out.println("Successfully loaded " + totalLoaded + " example classes");
        if (totalLoaded < 100) {
            System.out.println("Warning: Expected 100 classes, only loaded " + totalLoaded);
        }
    }
    
    private void printEnvironmentInfo() {
        System.out.println("\n=== Test Environment Information ===");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Java Vendor: " + System.getProperty("java.vendor"));
        System.out.println("Java Home: " + System.getProperty("java.home"));
        System.out.println("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        System.out.println("Architecture: " + System.getProperty("os.arch"));
        
        // Determine JDK version for conditional tests
        String version = System.getProperty("java.version");
        int majorVersion = getMajorVersion(version);
        System.out.println("Major Version: " + majorVersion);
        
        if (majorVersion >= 11) {
            System.out.println("✓ Running on JDK 11+ - All features available");
        } else if (majorVersion >= 9) {
            System.out.println("⚠ Running on JDK 9-10 - Some JDK 11+ features unavailable");
        } else {
            System.out.println("⚠ Running on JDK 8 - Many modern features unavailable");
        }
        
        System.out.println("===========================================\n");
    }
    
    private int getMajorVersion(String version) {
        if (version.startsWith("1.")) {
            return Integer.parseInt(version.substring(2, 3));
        } else {
            return Integer.parseInt(version.split("\\.")[0]);
        }
    }
    
    @TestFactory
    @DisplayName("Dynamic Tests for All Migration Examples")
    Stream<DynamicTest> testAllExamples() {
        return exampleClasses.entrySet().stream()
            .map(entry -> dynamicTest(
                "Test: " + getSimpleClassName(entry.getKey()),
                () -> testExampleClass(entry.getKey(), entry.getValue())
            ));
    }
    
    private String getSimpleClassName(String fullClassName) {
        return fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
    }
    
    private void testExampleClass(String className, Class<?> clazz) {
        tracker.startTest(className);
        
        try {
            // Test 1: Verify class has main method
            assertMainMethodExists(clazz, className);
            
            // Test 2: Execute main method and capture output
            String output = executeMainMethod(clazz);
            assertNotNull(output, "Main method should produce output");
            assertFalse(output.trim().isEmpty(), "Output should not be empty");
            
            // Test 3: Verify expected content patterns
            validateOutputContent(className, output);
            
            tracker.recordSuccess(className);
            
        } catch (Exception e) {
            tracker.recordFailure(className, e);
            throw new AssertionError("Test failed for " + className + ": " + e.getMessage(), e);
        }
    }
    
    private void assertMainMethodExists(Class<?> clazz, String className) {
        try {
            Method mainMethod = clazz.getMethod("main", String[].class);
            assertNotNull(mainMethod, "Class " + className + " should have main method");
            assertTrue(java.lang.reflect.Modifier.isStatic(mainMethod.getModifiers()), 
                      "Main method should be static");
            assertTrue(java.lang.reflect.Modifier.isPublic(mainMethod.getModifiers()), 
                      "Main method should be public");
        } catch (NoSuchMethodException e) {
            fail("Class " + className + " is missing main method");
        }
    }
    
    private String executeMainMethod(Class<?> clazz) throws Exception {
        // Capture System.out during execution
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        
        try {
            System.setOut(new PrintStream(baos));
            System.setErr(new PrintStream(baos));
            
            Method mainMethod = clazz.getMethod("main", String[].class);
            mainMethod.invoke(null, (Object) new String[0]);
            
            return baos.toString();
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
    
    private void validateOutputContent(String className, String output) {
        // Common patterns that should appear in migration examples
        List<String> commonPatterns = Arrays.asList(
            "===", // Section headers
            "Test", // Test sections
            "JAVA", // Java version references
            "JDK"   // JDK references
        );
        
        boolean hasExpectedPattern = commonPatterns.stream()
            .anyMatch(pattern -> output.toUpperCase().contains(pattern));
        
        assertTrue(hasExpectedPattern, 
                  "Output should contain expected migration example patterns. Output: " + 
                  output.substring(0, Math.min(200, output.length())) + "...");
        
        // Category-specific validations
        validateCategorySpecificContent(className, output);
    }
    
    private void validateCategorySpecificContent(String className, String output) {
        if (className.contains("removed")) {
            assertTrue(output.contains("removed") || output.contains("deprecated") || 
                      output.contains("not available"), 
                      "Removed API examples should mention removal/deprecation");
        }
        
        if (className.contains("nashorn")) {
            assertTrue(output.contains("JavaScript") || output.contains("Script") || 
                      output.contains("nashorn") || output.contains("GraalVM"), 
                      "Nashorn examples should mention JavaScript/scripting");
        }
        
        if (className.contains("classloading")) {
            assertTrue(output.contains("ClassLoader") || output.contains("class") || 
                      output.contains("reflection") || output.contains("module"), 
                      "Class loading examples should mention classes/loading/reflection");
        }
        
        if (className.contains("security")) {
            assertTrue(output.contains("security") || output.contains("TLS") || 
                      output.contains("certificate") || output.contains("cipher"), 
                      "Security examples should mention security concepts");
        }
        
        if (className.contains("gc")) {
            assertTrue(output.contains("GC") || output.contains("memory") || 
                      output.contains("garbage") || output.contains("heap"), 
                      "GC examples should mention garbage collection/memory");
        }
        
        if (className.contains("strings")) {
            assertTrue(output.contains("String") || output.contains("character") || 
                      output.contains("encoding") || output.contains("compact"), 
                      "String examples should mention string/character handling");
        }
        
        if (className.contains("modules")) {
            assertTrue(output.contains("module") || output.contains("Module") || 
                      output.contains("access") || output.contains("export"), 
                      "Module examples should mention module system");
        }
        
        if (className.contains("xml")) {
            assertTrue(output.contains("XML") || output.contains("xml") || 
                      output.contains("parser") || output.contains("validation"), 
                      "XML examples should mention XML processing");
        }
        
        if (className.contains("tools")) {
            assertTrue(output.contains("tool") || output.contains("command") || 
                      output.contains("javac") || output.contains("jshell"), 
                      "Tool examples should mention tools/commands");
        }
    }
    
    @Nested
    @DisplayName("Category-Specific Test Groups")
    class CategoryTests {
        
        @Test
        @DisplayName("Category 1: Removed APIs (20 examples)")
        void testRemovedAPIsCategory() {
            long removedCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("removed"))
                .count();
            assertEquals(20, removedCount, "Should have exactly 20 removed API examples");
        }
        
        @Test
        @DisplayName("Category 2: Nashorn Engine (10 examples)")
        void testNashornCategory() {
            long nashornCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("nashorn"))
                .count();
            assertEquals(10, nashornCount, "Should have exactly 10 Nashorn examples");
        }
        
        @Test
        @DisplayName("Category 3: Class Loading (15 examples)")
        void testClassLoadingCategory() {
            long classLoadingCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("classloading"))
                .count();
            assertEquals(15, classLoadingCount, "Should have exactly 15 class loading examples");
        }
        
        @Test
        @DisplayName("Category 4: Security (10 examples)")
        void testSecurityCategory() {
            long securityCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("security"))
                .count();
            assertEquals(10, securityCount, "Should have exactly 10 security examples");
        }
        
        @Test
        @DisplayName("Category 5: GC and Memory (8 examples)")
        void testGCCategory() {
            long gcCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("gc"))
                .count();
            assertEquals(8, gcCount, "Should have exactly 8 GC examples");
        }
        
        @Test
        @DisplayName("Category 6: Strings (8 examples)")
        void testStringsCategory() {
            long stringsCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("strings"))
                .count();
            assertEquals(8, stringsCount, "Should have exactly 8 string examples");
        }
        
        @Test
        @DisplayName("Category 7: Modules (12 examples)")
        void testModulesCategory() {
            long modulesCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("modules"))
                .count();
            assertEquals(12, modulesCount, "Should have exactly 12 module examples");
        }
        
        @Test
        @DisplayName("Category 8: XML (10 examples)")
        void testXMLCategory() {
            long xmlCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("xml"))
                .count();
            assertEquals(10, xmlCount, "Should have exactly 10 XML examples");
        }
        
        @Test
        @DisplayName("Category 9: Tools (7 examples)")
        void testToolsCategory() {
            long toolsCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains("tools"))
                .count();
            assertEquals(7, toolsCount, "Should have exactly 7 tool examples");
        }
    }
    
    @Nested
    @DisplayName("JDK Version-Specific Tests")
    class VersionSpecificTests {
        
        @Test
        @EnabledOnJre({JRE.JAVA_8})
        @DisplayName("Java 8 Compatibility Tests")
        void testJava8Compatibility() {
            System.out.println("Running Java 8 compatibility tests...");
            
            // On Java 8, many JDK 11+ features should fail gracefully
            long java8CompatibleCount = exampleClasses.keySet().stream()
                .filter(name -> !name.contains("modules") && !name.contains("tools"))
                .count();
            
            assertTrue(java8CompatibleCount > 0, "Should have Java 8 compatible examples");
        }
        
        @Test
        @EnabledOnJre({JRE.JAVA_11, JRE.JAVA_17, JRE.JAVA_21})
        @DisplayName("JDK 11+ Feature Tests")
        void testJDK11PlusFeatures() {
            System.out.println("Running JDK 11+ feature tests...");
            
            // All examples should work on JDK 11+
            assertEquals(100, exampleClasses.size(), "All 100 examples should be available on JDK 11+");
        }
        
        @Test
        @DisplayName("Module System Availability")
        void testModuleSystemAvailability() {
            int majorVersion = getMajorVersion(System.getProperty("java.version"));
            
            if (majorVersion >= 9) {
                // Module system should be available
                assertDoesNotThrow(() -> {
                    Module.class.getName(); // Module class should exist
                }, "Module system should be available in JDK 9+");
            } else {
                // Module system not available in Java 8
                System.out.println("Module system not available in Java 8 - this is expected");
            }
        }
    }
    
    @Test
    @DisplayName("Complete Test Suite Summary")
    void printTestSummary() {
        System.out.println("\n" + tracker.generateSummaryReport());
        
        // Verify we have exactly 100 examples
        assertEquals(100, exampleClasses.size(), "Should have exactly 100 migration examples");
        
        // Verify all categories are represented
        Map<String, Long> categoryCounts = Map.of(
            "removed", 20L,
            "nashorn", 10L,
            "classloading", 15L,
            "security", 10L,
            "gc", 8L,
            "strings", 8L,
            "modules", 12L,
            "xml", 10L,
            "tools", 7L
        );
        
        categoryCounts.forEach((category, expectedCount) -> {
            long actualCount = exampleClasses.keySet().stream()
                .filter(name -> name.contains(category))
                .count();
            assertEquals(expectedCount, actualCount, 
                        "Category " + category + " should have " + expectedCount + " examples");
        });
        
        System.out.println("✅ All 100 migration examples validated successfully!");
    }
}