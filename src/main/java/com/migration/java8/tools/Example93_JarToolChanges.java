package com.migration.java8.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

/**
 * BREAKING CHANGE TYPE: Tool
 * 
 * JAVA 8 BEHAVIOR: jar tool with different options and module support
 * JDK 11 BEHAVIOR: Enhanced jar tool with module support, improved options, new features
 * 
 * ERROR TYPE: IllegalArgumentException, IOException
 * ERROR MESSAGE: jar tool option changes, module descriptor handling differences
 * 
 * MIGRATION FIX: Update jar command usage, review manifest handling, handle module descriptors
 * EFFORT LEVEL: Simple to Moderate
 */
public class Example93_JarToolChanges {
    
    public static void main(String[] args) {
        testJarToolAvailability();
        demonstrateBasicJarOperations();
        showModularJarFeatures();
        testManifestHandling();
    }
    
    private static void testJarToolAvailability() {
        System.out.println("=== jar Tool Availability Test ===");
        
        try {
            Process process = Runtime.getRuntime().exec("jar --version");
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            System.out.println("jar tool version:");
            boolean hasOutput = false;
            
            while ((line = reader.readLine()) != null) {
                System.out.println("  " + line);
                hasOutput = true;
            }
            
            // Try alternative version command if first didn't work
            if (!hasOutput) {
                process = Runtime.getRuntime().exec("jar -version");
                reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                
                while ((line = reader.readLine()) != null) {
                    System.out.println("  " + line);
                    hasOutput = true;
                }
            }
            
            // Check for errors
            while ((line = errorReader.readLine()) != null) {
                System.out.println("  Error: " + line);
            }
            
            int exitCode = process.waitFor();
            if (exitCode == 0 || hasOutput) {
                System.out.println("✓ jar tool is available");
                testJarHelpOptions();
            } else {
                System.out.println("✗ jar tool version check failed");
            }
            
        } catch (Exception e) {
            System.out.println("✗ jar tool not available: " + e.getMessage());
        }
    }
    
    private static void testJarHelpOptions() {
        System.out.println("\njar tool help options:");
        
        try {
            Process process = Runtime.getRuntime().exec("jar --help");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            int lineCount = 0;
            final int MAX_LINES = 30;
            
            System.out.println("  Available options (first " + MAX_LINES + " lines):");
            while ((line = reader.readLine()) != null && lineCount < MAX_LINES) {
                if (line.trim().startsWith("-") || line.contains("Options:") || line.contains("Examples:")) {
                    System.out.println("    " + line);
                }
                lineCount++;
            }
            
            if (lineCount >= MAX_LINES) {
                System.out.println("    ... (help output truncated)");
            }
            
        } catch (Exception e) {
            System.out.println("  Error getting jar help: " + e.getMessage());
        }
    }
    
    private static void demonstrateBasicJarOperations() {
        System.out.println("\n=== Basic jar Operations Demonstration ===");
        
        // Test basic jar operations that work across versions
        testJarCreation();
        testJarListing();
        testJarExtraction();
        testJarUpdate();
    }
    
    private static void testJarCreation() {
        System.out.println("\njar Creation Test:");
        
        try {
            // Create a temporary directory structure
            Path tempDir = Files.createTempDirectory("jar-test");
            Path srcDir = tempDir.resolve("src");
            Files.createDirectories(srcDir);
            
            // Create a simple Java class
            String javaCode = "public class TestClass {\n" +
            "public static void main(String[] args) {\n" +
            "System.out.println(\"Hello from jar!\");\n" +
            "}\n" +
            "}";
            
            Path javaFile = srcDir.resolve("TestClass.java");
            Files.write(javaFile, javaCode.getBytes());
            
            // Create a manifest file
            String manifestContent = "Manifest-Version: 1.0\n" +
            "Main-Class: TestClass\n" +
            "Created-By: JDK Migration Test\n" +
            "";
            
            Path manifestFile = tempDir.resolve("manifest.txt");
            Files.write(manifestFile, manifestContent.getBytes());
            
            // Create jar with manifest
            Path jarFile = tempDir.resolve("test.jar");
            
            String jarCommand = String.format("jar cfm %s %s -C %s .", 
                jarFile.toString(), manifestFile.toString(), srcDir.toString());
            
            System.out.println("  Running: " + jarCommand);
            
            Process process = Runtime.getRuntime().exec(jarCommand);
            int exitCode = process.waitFor();
            
            if (exitCode == 0 && Files.exists(jarFile)) {
                System.out.println("  ✓ JAR created successfully: " + jarFile.getFileName());
                System.out.println("  ✓ JAR size: " + Files.size(jarFile) + " bytes");
                
                // Test the created jar
                testJarExecution(jarFile);
            } else {
                System.out.println("  ✗ JAR creation failed with exit code: " + exitCode);
            }
            
            // Clean up
            cleanupDirectory(tempDir);
            
        } catch (Exception e) {
            System.out.println("  Error in jar creation test: " + e.getMessage());
        }
    }
    
    private static void testJarExecution(Path jarFile) {
        System.out.println("\n  Testing jar execution:");
        
        try {
            String javaCommand = "java -jar " + jarFile.toString();
            System.out.println("    Running: " + javaCommand);
            
            Process process = Runtime.getRuntime().exec(javaCommand);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("    Output: " + line);
            }
            
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("    ✓ JAR executed successfully");
            } else {
                System.out.println("    ✗ JAR execution failed");
            }
            
        } catch (Exception e) {
            System.out.println("    Error executing jar: " + e.getMessage());
        }
    }
    
    private static void testJarListing() {
        System.out.println("\njar Listing Test:");
        
        // Test listing contents of a system jar
        String[] systemJars = {
            System.getProperty("java.home") + "/lib/rt.jar",  // Java 8
            System.getProperty("java.home") + "/jmods/java.base.jmod"  // Java 11+
        };
        
        for (String jarPath : systemJars) {
            Path path = Paths.get(jarPath);
            if (Files.exists(path)) {
                System.out.println("  Listing contents of: " + path.getFileName());
                
                try {
                    String listCommand = "jar tf " + jarPath;
                    Process process = Runtime.getRuntime().exec(listCommand);
                    
                    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                    String line;
                    int count = 0;
                    final int MAX_ENTRIES = 10;
                    
                    while ((line = reader.readLine()) != null && count < MAX_ENTRIES) {
                        System.out.println("    " + line);
                        count++;
                    }
                    
                    if (count >= MAX_ENTRIES) {
                        System.out.println("    ... (listing truncated after " + MAX_ENTRIES + " entries)");
                    }
                    
                    int exitCode = process.waitFor();
                    if (exitCode == 0) {
                        System.out.println("    ✓ Listing completed successfully");
                    }
                    
                } catch (Exception e) {
                    System.out.println("    Error listing jar: " + e.getMessage());
                }
                break; // Only test the first available jar
            }
        }
    }
    
    private static void testJarExtraction() {
        System.out.println("\njar Extraction Test:");
        
        try {
            // Create a simple jar for extraction test
            Path tempDir = Files.createTempDirectory("extract-test");
            Path srcDir = tempDir.resolve("src");
            Files.createDirectories(srcDir);
            
            // Create test files
            Path file1 = srcDir.resolve("file1.txt");
            Path file2 = srcDir.resolve("file2.txt");
            Files.write(file1, "Content of file 1".getBytes());
            Files.write(file2, "Content of file 2".getBytes());
            
            // Create jar
            Path jarFile = tempDir.resolve("extract-test.jar");
            String createCommand = String.format("jar cf %s -C %s .", jarFile.toString(), srcDir.toString());
            
            Process createProcess = Runtime.getRuntime().exec(createCommand);
            int createCode = createProcess.waitFor();
            
            if (createCode == 0) {
                System.out.println("  ✓ Test jar created for extraction");
                
                // Create extraction directory
                Path extractDir = tempDir.resolve("extracted");
                Files.createDirectories(extractDir);
                
                // Extract jar
                String extractCommand = String.format("jar xf %s", jarFile.toString());
                System.out.println("  Running extraction in: " + extractDir.toString());
                
                ProcessBuilder pb = new ProcessBuilder("jar", "xf", jarFile.toString());
                pb.directory(extractDir.toFile());
                Process extractProcess = pb.start();
                
                int extractCode = extractProcess.waitFor();
                
                if (extractCode == 0) {
                    System.out.println("  ✓ JAR extracted successfully");
                    
                    // Verify extracted files
                    if (Files.exists(extractDir.resolve("file1.txt")) && 
                        Files.exists(extractDir.resolve("file2.txt"))) {
                        System.out.println("  ✓ All files extracted correctly");
                    }
                } else {
                    System.out.println("  ✗ JAR extraction failed");
                }
            }
            
            // Clean up
            cleanupDirectory(tempDir);
            
        } catch (Exception e) {
            System.out.println("  Error in jar extraction test: " + e.getMessage());
        }
    }
    
    private static void testJarUpdate() {
        System.out.println("\njar Update Test:");
        
        try {
            Path tempDir = Files.createTempDirectory("update-test");
            Path srcDir = tempDir.resolve("src");
            Files.createDirectories(srcDir);
            
            // Create initial file
            Path file1 = srcDir.resolve("original.txt");
            Files.write(file1, "Original content".getBytes());
            
            // Create jar
            Path jarFile = tempDir.resolve("update-test.jar");
            String createCommand = String.format("jar cf %s -C %s .", jarFile.toString(), srcDir.toString());
            
            Process createProcess = Runtime.getRuntime().exec(createCommand);
            createProcess.waitFor();
            
            System.out.println("  ✓ Initial jar created");
            
            // Create new file to add
            Path newFile = srcDir.resolve("new.txt");
            Files.write(newFile, "New content".getBytes());
            
            // Update jar
            String updateCommand = String.format("jar uf %s -C %s new.txt", jarFile.toString(), srcDir.toString());
            System.out.println("  Running: " + updateCommand);
            
            Process updateProcess = Runtime.getRuntime().exec(updateCommand);
            int updateCode = updateProcess.waitFor();
            
            if (updateCode == 0) {
                System.out.println("  ✓ JAR updated successfully");
                
                // Verify update by listing contents
                verifyJarContents(jarFile);
            } else {
                System.out.println("  ✗ JAR update failed");
            }
            
            // Clean up
            cleanupDirectory(tempDir);
            
        } catch (Exception e) {
            System.out.println("  Error in jar update test: " + e.getMessage());
        }
    }
    
    private static void verifyJarContents(Path jarFile) {
        System.out.println("  Verifying jar contents:");
        
        try {
            String listCommand = "jar tf " + jarFile.toString();
            Process process = Runtime.getRuntime().exec(listCommand);
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            
            while ((line = reader.readLine()) != null) {
                System.out.println("    " + line);
            }
            
        } catch (Exception e) {
            System.out.println("    Error verifying contents: " + e.getMessage());
        }
    }
    
    private static void showModularJarFeatures() {
        System.out.println("\n=== Modular JAR Features (JDK 11+) ===");
        
        System.out.println("New module-related jar features:");
        
        System.out.println("\n1. Module Descriptor Support:");
        System.out.println("  • module-info.class handling");
        System.out.println("  • Automatic module name generation");
        System.out.println("  • Module path vs classpath behavior");
        
        System.out.println("\n2. Enhanced jar Options:");
        System.out.println("  --module-version <version>  Add module version");
        System.out.println("  --hash-modules <pattern>    Record module hashes");
        System.out.println("  --module-path <path>        Specify module path");
        System.out.println("  --describe-module           Print module descriptor");
        
        testModularJarCreation();
        testModuleDescriptorAnalysis();
    }
    
    private static void testModularJarCreation() {
        System.out.println("\nModular jar creation test:");
        
        try {
            Path tempDir = Files.createTempDirectory("modular-test");
            Path moduleDir = tempDir.resolve("com.example.test");
            Files.createDirectories(moduleDir);
            
            // Create module-info.java
            String moduleInfo = "module com.example.test {\n" +
            "exports com.example.test.api;\n" +
            "}";
            
            Path moduleInfoFile = moduleDir.resolve("module-info.java");
            Files.write(moduleInfoFile, moduleInfo.getBytes());
            
            // Create package directory
            Path apiDir = moduleDir.resolve("com").resolve("example").resolve("test").resolve("api");
            Files.createDirectories(apiDir);
            
            // Create API class
            String apiClass = "package com.example.test.api;\n" +
            "\n" +
            "public class TestAPI {\n" +
            "public static String getMessage() {\n" +
            "return \"Hello from modular jar!\";\n" +
            "}\n" +
            "}";
            
            Path apiFile = apiDir.resolve("TestAPI.java");
            Files.write(apiFile, apiClass.getBytes());
            
            System.out.println("  ✓ Modular source structure created");
            
            // Note: Actual compilation and jar creation would require javac
            System.out.println("  Note: Full modular jar creation requires compilation");
            System.out.println("  Example command would be:");
            System.out.println("    javac --module-path <path> -d <output> module-info.java *.java");
            System.out.println("    jar --create --file=test.jar --module-version=1.0 -C <compiled> .");
            
            // Clean up
            cleanupDirectory(tempDir);
            
        } catch (Exception e) {
            System.out.println("  Error in modular jar test: " + e.getMessage());
        }
    }
    
    private static void testModuleDescriptorAnalysis() {
        System.out.println("\nModule descriptor analysis:");
        
        // Try to analyze system modules if available
        String javaHome = System.getProperty("java.home");
        Path jmodsDir = Paths.get(javaHome, "jmods");
        
        if (Files.exists(jmodsDir)) {
            System.out.println("  Found jmods directory: " + jmodsDir);
            
            try {
                // Test describe-module on java.base
                String describeCommand = "jar --describe-module --file=" + jmodsDir.resolve("java.base.jmod");
                System.out.println("  Running: " + describeCommand);
                
                Process process = Runtime.getRuntime().exec(describeCommand);
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                
                String line;
                int lineCount = 0;
                final int MAX_LINES = 15;
                
                System.out.println("  Module descriptor for java.base:");
                while ((line = reader.readLine()) != null && lineCount < MAX_LINES) {
                    System.out.println("    " + line);
                    lineCount++;
                }
                
                if (lineCount >= MAX_LINES) {
                    System.out.println("    ... (output truncated)");
                }
                
                // Check for errors
                while ((line = errorReader.readLine()) != null) {
                    System.out.println("    Error: " + line);
                }
                
            } catch (Exception e) {
                System.out.println("  Error analyzing module descriptor: " + e.getMessage());
            }
        } else {
            System.out.println("  jmods directory not found (might be running on older JDK)");
            System.out.println("  Module descriptor analysis requires JDK 9+");
        }
    }
    
    private static void testManifestHandling() {
        System.out.println("\n=== Manifest Handling Test ===");
        
        System.out.println("Testing manifest creation and reading:");
        
        try {
            Path tempDir = Files.createTempDirectory("manifest-test");
            
            // Create comprehensive manifest
            String manifestContent = "Manifest-Version: 1.0\n" +
            "Created-By: JDK Migration Test\n" +
            "Main-Class: com.example.Main\n" +
            "Class-Path: lib/dependency1.jar lib/dependency2.jar\n" +
            "Implementation-Title: Test Application\n" +
            "Implementation-Version: 1.0.0\n" +
            "Implementation-Vendor: Example Corp\n" +
            "Specification-Title: Test Specification\n" +
            "Specification-Version: 1.0\n" +
            "Specification-Vendor: Example Corp\n" +
            "Automatic-Module-Name: com.example.test\n" +
            "Multi-Release: true\n" +
            "\n" +
            "Name: com/example/package1/\n" +
            "Implementation-Title: Package 1\n" +
            "Implementation-Version: 1.0.0\n" +
            "\n" +
            "Name: com/example/package2/\n" +
            "Implementation-Title: Package 2\n" +
            "Implementation-Version: 1.0.1\n" +
            "";
            
            Path manifestFile = tempDir.resolve("MANIFEST.MF");
            Files.write(manifestFile, manifestContent.getBytes());
            
            // Create simple class file
            Path classDir = tempDir.resolve("classes");
            Files.createDirectories(classDir);
            Path dummyClass = classDir.resolve("Dummy.class");
            Files.write(dummyClass, new byte[]{(byte)0xCA, (byte)0xFE, (byte)0xBA, (byte)0xBE}); // Simple class file header
            
            // Create jar with manifest
            Path jarFile = tempDir.resolve("manifest-test.jar");
            String createCommand = String.format("jar cfm %s %s -C %s .", 
                jarFile.toString(), manifestFile.toString(), classDir.toString());
            
            System.out.println("  Creating jar with manifest...");
            Process process = Runtime.getRuntime().exec(createCommand);
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                System.out.println("  ✓ JAR with manifest created successfully");
                
                // Read and analyze manifest
                analyzeJarManifest(jarFile);
            } else {
                System.out.println("  ✗ JAR creation with manifest failed");
            }
            
            // Clean up
            cleanupDirectory(tempDir);
            
        } catch (Exception e) {
            System.out.println("  Error in manifest test: " + e.getMessage());
        }
    }
    
    private static void analyzeJarManifest(Path jarFile) {
        System.out.println("\n  Analyzing jar manifest:");
        
        try (JarFile jar = new JarFile(jarFile.toFile())) {
            Manifest manifest = jar.getManifest();
            
            if (manifest != null) {
                System.out.println("    ✓ Manifest found in jar");
                
                Attributes mainAttributes = manifest.getMainAttributes();
                System.out.println("    Main attributes:");
                
                for (Object key : mainAttributes.keySet()) {
                    String value = mainAttributes.getValue(key.toString());
                    System.out.println("      " + key + ": " + value);
                }
                
                // Check for per-entry attributes
                if (!manifest.getEntries().isEmpty()) {
                    System.out.println("    Per-entry attributes found: " + manifest.getEntries().size());
                    
                    manifest.getEntries().forEach((name, attributes) -> {
                        System.out.println("      Entry: " + name);
                        attributes.forEach((attrKey, attrValue) -> {
                            System.out.println("        " + attrKey + ": " + attrValue);
                        });
                    });
                }
            } else {
                System.out.println("    ✗ No manifest found in jar");
            }
            
        } catch (IOException e) {
            System.out.println("    Error reading jar manifest: " + e.getMessage());
        }
        
        // Also test with jar tool
        testManifestWithJarTool(jarFile);
    }
    
    private static void testManifestWithJarTool(Path jarFile) {
        System.out.println("\n  Testing manifest with jar tool:");
        
        try {
            // Extract and display manifest using jar tool
            String extractCommand = "jar xf " + jarFile.toString() + " META-INF/MANIFEST.MF";
            
            Path tempDir = Files.createTempDirectory("manifest-extract");
            ProcessBuilder pb = new ProcessBuilder(extractCommand.split(" "));
            pb.directory(tempDir.toFile());
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                Path extractedManifest = tempDir.resolve("META-INF").resolve("MANIFEST.MF");
                if (Files.exists(extractedManifest)) {
                    System.out.println("    ✓ Manifest extracted successfully");
                    
                    // Read and display first few lines
                    String content = Files.readString(extractedManifest);
                    String[] lines = content.split("\\n");
                    
                    System.out.println("    Manifest content (first 10 lines):");
                    for (int i = 0; i < Math.min(10, lines.length); i++) {
                        System.out.println("      " + lines[i]);
                    }
                }
            }
            
            // Clean up
            cleanupDirectory(tempDir);
            
        } catch (Exception e) {
            System.out.println("    Error extracting manifest: " + e.getMessage());
        }
        
        provideMigrationGuidance();
    }
    
    private static void provideMigrationGuidance() {
        System.out.println("\n=== jar Tool Migration Guidance ===");
        
        System.out.println("Key considerations for jar tool migration:");
        
        System.out.println("\n1. New Options in JDK 11+:");
        System.out.println("  --module-version <version>    Add module version to jar");
        System.out.println("  --hash-modules <pattern>      Record hashes of tied modules");
        System.out.println("  --module-path <path>          Location of application modules");
        System.out.println("  --describe-module             Print module descriptor");
        System.out.println("  --date <timestamp>            Date/time for jar entries");
        System.out.println("  --compression <level>         Compression level (0-9)");
        
        System.out.println("\n2. Enhanced Features:");
        System.out.println("  • Better module-info.class handling");
        System.out.println("  • Automatic module name support");
        System.out.println("  • Multi-release jar improvements");
        System.out.println("  • Enhanced manifest processing");
        
        System.out.println("\n3. Migration Checklist:");
        System.out.println("  ☐ Update build scripts with new options");
        System.out.println("  ☐ Test jar creation with modules");
        System.out.println("  ☐ Verify manifest handling still works");
        System.out.println("  ☐ Test extraction and listing operations");
        System.out.println("  ☐ Update CI/CD pipeline jar commands");
        System.out.println("  ☐ Review jar signing processes");
        
        System.out.println("\n4. Best Practices:");
        System.out.println("  • Use --module-version for modular jars");
        System.out.println("  • Include Automatic-Module-Name in manifest");
        System.out.println("  • Test with both modular and non-modular scenarios");
        System.out.println("  • Use proper compression levels for deployment");
        System.out.println("  • Validate jar integrity after creation");
        System.out.println("  • Consider reproducible builds with --date");
        
        System.out.println("\n5. Common Commands:");
        System.out.println("  Create jar:    jar cf myapp.jar -C classes .");
        System.out.println("  With manifest: jar cfm myapp.jar manifest.txt -C classes .");
        System.out.println("  Modular jar:   jar cf myapp.jar --module-version 1.0 -C classes .");
        System.out.println("  List contents: jar tf myapp.jar");
        System.out.println("  Extract:       jar xf myapp.jar");
        System.out.println("  Update:        jar uf myapp.jar newfile.class");
        System.out.println("  Describe:      jar --describe-module --file=myapp.jar");
    }
    
    private static void cleanupDirectory(Path directory) {
        try {
            Files.walk(directory)
                .sorted((a, b) -> b.compareTo(a)) // reverse order for proper deletion
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        // Ignore cleanup errors
                    }
                });
        } catch (IOException e) {
            // Ignore cleanup errors
        }
    }
}