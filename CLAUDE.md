# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Java 8 to JDK 11 Migration Breaking Changes Test Suite - a collection of **96 examples** (currently) demonstrating breaking changes, deprecated features, and behavioral differences when migrating from Java 8 to JDK 11. The project is designed to help developers understand and test migration challenges.

**Project Status:** Work in Progress - 96/100 examples completed, with 4 examples missing and the memory category empty.

## Commands

### Build and Compilation
```bash
# Build with Java 8 (default profile)
mvn clean compile

# Build with Java 11
mvn clean compile -Pjava11

# Build with Java 11 strict mode (illegal access denied)
mvn clean compile -Pjava11-strict

# Run tests
mvn test

# Package the project
mvn package
```

### Running Examples
```bash
# Run individual examples with Java 8
java -cp target/classes com.migration.java8.removed.Example01_SunMiscBase64

# Run with Java 11 to see breaking changes
java -cp target/classes --add-opens java.base/java.lang=ALL-UNNAMED com.migration.java8.removed.Example01_SunMiscBase64

# Run with strict module enforcement
java -cp target/classes --illegal-access=deny com.migration.java8.removed.Example01_SunMiscBase64

# Use Maven exec plugin to run examples
mvn compile exec:java -Dexec.mainClass="com.migration.java8.removed.Example01_SunMiscBase64"

# Run with specific Maven profile
mvn compile exec:java -Pjava11 -Dexec.mainClass="com.migration.java8.removed.Example01_SunMiscBase64"
```

### Test Suite Commands
```bash
# Run the comprehensive automated test script
./run-tests.sh

# Run specific test categories
mvn test -Dtest=MigrationTestSuite#testRemovedAPIsCategory
mvn test -Dtest=MigrationTestSuite#testModulesCategory

# Generate detailed reports with automated test runner
mvn exec:java -Dexec.mainClass="com.migration.testsuite.AutomatedTestRunner"

# Run all JUnit tests
mvn test

# Run tests with specific profile
mvn test -Pjava8
mvn test -Pjava11
mvn test -Pjava11-strict
```

## Architecture

The project is organized into 9 categories of breaking changes, each containing multiple examples:

### Package Structure (Current Status)
- `com.migration.java8.removed` - APIs and classes removed in JDK 11 (20 examples) ✅ Examples 1-20
- `com.migration.java8.nashorn` - Nashorn JavaScript engine deprecation (10 examples) ✅ Examples 21-30
- `com.migration.java8.reflection` - Class loading and reflection changes (10 examples) ✅ Examples 31-40
- `com.migration.java8.security` - Security and cryptographic changes (10 examples) ✅ Examples 41-50
- `com.migration.java8.gc` - Garbage collection and memory management (8 examples) ✅ Examples 51-58
- `com.migration.java8.strings` - String and character handling changes (8 examples) ✅ Examples 61-68
- `com.migration.java8.modules` - Module system conflicts (12 examples) ✅ Examples 71-82
- `com.migration.java8.xml` - XML and web services removal (10 examples) ✅ Examples 81-90
- `com.migration.java8.tools` - Tool and command changes (8 examples) ✅ Examples 91-97
- `com.migration.java8.memory` - Memory management changes (0 examples) ❌ **EMPTY - NOT IMPLEMENTED**

**Note:** There's a gap in numbering (Examples 59-60, 69-70, 98-100 are missing), and the memory package exists but contains no examples.

### Test Suite Architecture
- `com.migration.testsuite.MigrationTestSuite` - Main JUnit 5 test suite with dynamic test discovery
- `com.migration.testsuite.AutomatedTestRunner` - Comprehensive test runner with detailed reporting (HTML, JSON, CSV, text)
- `com.migration.testsuite.TestExecutionTracker` - Test execution tracking and metrics collection
- `com.migration.testsuite.JDKVersionTestConditions` - Version-specific test conditions and annotations
- `com.migration.testsuite.MigrationExampleValidator` - Deep validation logic for example content and behavior

### Example Structure
Each example follows a consistent format:
- **Breaking Change Type**: Classification (API Removal, Deprecation, Behavioral, etc.)
- **Java 8 Behavior**: How it worked in Java 8
- **JDK 11 Behavior**: What changed in JDK 11
- **Error Type**: Type of error encountered
- **Error Message**: Actual error message
- **Migration Fix**: How to resolve the issue
- **Effort Level**: Simple/Moderate/Complex

### Maven Profiles
- `java8` (default): Compiles with Java 8 compatibility
- `java11`: Compiles with Java 11, allows illegal access with warnings
- `java11-strict`: Compiles with Java 11, denies illegal access

### Dependencies
The project includes specific dependencies that were removed from JDK 11:
- JAXB API (javax.xml.bind)
- JAX-WS API (javax.xml.ws) 
- Activation API (javax.activation)

These are marked as `provided` scope to demonstrate the breaking changes when they're missing.

## Testing and Validation

### Automated Test Execution
The project includes a comprehensive test script (`run-tests.sh`) that:
- Detects Java version automatically
- Runs appropriate Maven profiles based on JDK version
- Tests sample examples from each category
- Generates detailed reports in `migration-test-reports/` directory
- Provides colored console output with success/failure indicators

### Expected Test Behavior
- **Java 8**: Examples 1-58 should mostly work; modules (71-82) and some tools (91-97) examples expected to fail
- **JDK 9-10**: Examples 1-82 should work; some tool examples may be limited  
- **JDK 11+**: All 96 existing examples should work; Nashorn examples may show deprecation warnings
- **JDK 15+**: Nashorn examples (21-30) will fail (engine removed) - this is expected behavior

**Missing Examples:** 59-60, 69-70, 98-100, and entire memory category need implementation

### Generated Reports
After running tests, check `migration-test-reports/` for:
- `report_<timestamp>.html` - Interactive HTML report with compatibility matrix
- `summary_<timestamp>.txt` - Executive summary with pass/fail counts
- `data_<timestamp>.csv` - Raw test data for analysis
- `report_<timestamp>.json` - Machine-readable results for CI/CD integration

## Development Guidelines

### Adding New Examples
When creating new migration examples:
1. Follow the consistent format with proper documentation headers
2. Include BREAKING CHANGE TYPE, Java 8/JDK 11 behavior, error details, and migration fix
3. Classify effort level as Simple/Moderate/Complex
4. Add validation rules in `MigrationExampleValidator.java`
5. Update test counts in `MigrationTestSuite.java`

### Running Single Tests
```bash
# Test specific example categories
mvn test -Dtest=MigrationTestSuite#testRemovedAPIsCategory
mvn test -Dtest=MigrationTestSuite#testNashornCategory
mvn test -Dtest=MigrationTestSuite#testSecurityCategory

# Run with timeout for long-running tests
timeout 30s java -cp target/classes com.migration.java8.example.ExampleClass
```