# Testing Guide: Java 8 to JDK 11+ Migration Test Suite

This guide explains how to run and interpret the comprehensive test suite for the Java 8 to JDK 11+ migration examples.

## 🎯 Quick Testing

### Simple Test Run
```bash
# Make the script executable (first time only)
chmod +x run-tests.sh

# Run the complete test suite
./run-tests.sh
```

### Maven-based Testing
```bash
# Run all JUnit tests
mvn test

# Run with specific JDK profile
mvn test -Pjava8
mvn test -Pjava11
mvn test -Pjava11-strict

# Generate comprehensive reports
mvn exec:java -Dexec.mainClass="com.migration.testsuite.AutomatedTestRunner"
```

## 🧪 Test Suite Components

### 1. Migration Test Suite (`MigrationTestSuite.java`)
**Purpose**: Main JUnit 5 test suite that validates all 100 examples

**Features**:
- Dynamic test discovery for all examples
- Category-specific validation
- JDK version-specific test conditions
- Output content validation
- Error scenario testing

**Usage**:
```bash
# Run the main test suite
mvn test -Dtest=MigrationTestSuite

# Run specific category tests
mvn test -Dtest=MigrationTestSuite#testRemovedAPIsCategory
mvn test -Dtest=MigrationTestSuite#testModulesCategory
```

### 2. Automated Test Runner (`AutomatedTestRunner.java`)
**Purpose**: Comprehensive test runner with detailed reporting

**Features**:
- Executes all examples across categories
- Generates HTML, JSON, CSV, and text reports
- Performance analysis and benchmarking
- Compatibility matrix generation
- Environment compatibility testing

**Usage**:
```bash
# Run automated test runner
mvn exec:java -Dexec.mainClass="com.migration.testsuite.AutomatedTestRunner"

# Run and save output
mvn exec:java -Dexec.mainClass="com.migration.testsuite.AutomatedTestRunner" > test-output.log 2>&1
```

### 3. Example Validator (`MigrationExampleValidator.java`)
**Purpose**: Deep validation of individual examples

**Features**:
- Content pattern validation
- Category-specific checks
- Output format verification
- Error handling validation
- Performance metrics collection

### 4. Version Test Conditions (`JDKVersionTestConditions.java`)
**Purpose**: Conditional test execution based on JDK features

**Annotations**:
- `@EnabledOnModuleSystem` - Only run if module system available
- `@RequiresTool({"jshell", "jlink"})` - Only run if tools available
- `@RequiresNashorn` - Only run if Nashorn is available
- `@EnabledOnJava8Only` - Only run on Java 8

## 📊 Understanding Test Results

### Test Categories

| Category | Examples | Purpose |
|----------|----------|---------|
| **Removed APIs** | 1-20 | Test deprecated/removed API detection |
| **Nashorn** | 21-30 | Test JavaScript engine changes |
| **Class Loading** | 31-45 | Test reflection/loading changes |
| **Security** | 46-55 | Test security enhancements |
| **GC & Memory** | 56-63 | Test garbage collection changes |
| **Strings** | 64-71 | Test string optimization changes |
| **Modules** | 72-83 | Test module system conflicts |
| **XML** | 84-93 | Test XML processing changes |
| **Tools** | 94-100 | Test development tool changes |

### Success Criteria

✅ **PASS**: Example executes without errors and produces expected output  
⚠️ **WARNING**: Example executes but with warnings or minor issues  
❌ **FAIL**: Example fails to execute or produces unexpected results  
⏭️ **SKIP**: Example skipped due to missing dependencies/features  

### Expected Behavior by JDK Version

#### Java 8
- ✅ Examples 1-71 should mostly work (with some warnings)
- ❌ Examples 72-83 (modules) will fail - expected
- ❌ Examples 94-100 (tools) may fail - expected
- ⚠️ Some security and GC examples may show warnings

#### JDK 9-10
- ✅ Examples 1-83 should work
- ⚠️ Some tool examples may be limited
- ✅ Module system examples work
- ❌ Some JDK 11+ specific features missing

#### JDK 11+
- ✅ All examples should work
- ✅ Full tool support available
- ✅ All security and module features work
- ⚠️ Some Nashorn examples may show deprecation warnings

#### JDK 15+
- ✅ All examples work
- ❌ Nashorn examples will fail (engine removed) - expected
- ✅ All other features fully supported

## 📈 Report Analysis

### HTML Report (`report_<timestamp>.html`)
Interactive report with:
- Executive summary with pass/fail counts
- Environment compatibility matrix
- Category breakdown with success rates
- Detailed failure analysis
- Performance metrics

### Text Summary (`summary_<timestamp>.txt`)
Concise text summary with:
- Overall statistics
- Environment information
- Category-wise results
- Failed test details

### CSV Data (`data_<timestamp>.csv`)
Machine-readable data for:
- Spreadsheet analysis
- Trend tracking
- Custom reporting
- Integration with other tools

### JSON Report (`report_<timestamp>.json`)
Structured data for:
- Automated processing
- CI/CD integration
- API consumption
- Custom dashboard creation

## 🔧 Troubleshooting

### Common Issues

#### Issue: "ClassNotFoundException" for examples
**Cause**: Project not compiled or incorrect classpath  
**Solution**: 
```bash
mvn clean compile
# Then retry tests
```

#### Issue: Module system tests fail on Java 8
**Cause**: Module system not available in Java 8  
**Solution**: This is expected behavior. Use JDK 9+ for module tests.

#### Issue: Tool tests fail
**Cause**: Development tools not in PATH or not available  
**Solution**: 
```bash
# Check tool availability
which javac javap jar javadoc jshell jlink jdeps

# Add JDK bin directory to PATH if needed
export PATH=$JAVA_HOME/bin:$PATH
```

#### Issue: Nashorn tests fail on JDK 15+
**Cause**: Nashorn removed in JDK 15+  
**Solution**: This is expected. Tests will show migration guidance to GraalVM.

#### Issue: OutOfMemoryError during tests
**Cause**: Large number of tests running simultaneously  
**Solution**: 
```bash
# Increase memory for Maven
export MAVEN_OPTS="-Xmx2g -XX:MaxMetaspaceSize=512m"
mvn test
```

### Performance Issues

#### Slow test execution
- Use `-q` flag for quieter output: `mvn test -q`
- Run subset of tests: `mvn test -Dtest=MigrationTestSuite#testRemovedAPIsCategory`
- Increase timeout values in test configuration

#### Memory usage
- Monitor with: `jcmd <pid> VM.memory_usage`
- Adjust JVM settings: `-Xmx4g -XX:MaxMetaspaceSize=1g`

## 🎯 Continuous Integration

### GitHub Actions Example
```yaml
name: Migration Test Suite
on: [push, pull_request]

jobs:
  test:
    strategy:
      matrix:
        java: [8, 11, 17, 21]
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    - uses: actions/setup-java@v3
      with:
        java-version: ${{ matrix.java }}
        distribution: 'temurin'
    
    - name: Run Migration Tests
      run: |
        chmod +x run-tests.sh
        ./run-tests.sh
    
    - name: Upload Reports
      uses: actions/upload-artifact@v3
      with:
        name: test-reports-java${{ matrix.java }}
        path: migration-test-reports/
```

### Jenkins Pipeline Example
```groovy
pipeline {
    agent any
    tools {
        maven 'Maven-3.8'
    }
    
    stages {
        stage('Test Java 8') {
            steps {
                sh 'mvn test -Pjava8'
            }
        }
        stage('Test JDK 11') {
            steps {
                sh 'mvn test -Pjava11'
            }
        }
        stage('Generate Reports') {
            steps {
                sh 'mvn exec:java -Dexec.mainClass="com.migration.testsuite.AutomatedTestRunner"'
            }
        }
    }
    
    post {
        always {
            archiveArtifacts artifacts: 'migration-test-reports/**', fingerprint: true
            publishHTML([
                allowMissing: false,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'migration-test-reports',
                reportFiles: '*.html',
                reportName: 'Migration Test Report'
            ])
        }
    }
}
```

## 📋 Test Checklist

Before major releases or migrations:

- [ ] Run complete test suite: `./run-tests.sh`
- [ ] Test on target JDK version
- [ ] Review HTML report for issues
- [ ] Check compatibility matrix
- [ ] Validate performance metrics
- [ ] Test with strict module settings (`-Pjava11-strict`)
- [ ] Review category-specific results
- [ ] Document any new issues found
- [ ] Update migration plans based on results

## 🚀 Advanced Testing

### Custom Test Scenarios
```bash
# Test specific migration paths
mvn test -Dtest=MigrationTestSuite -Djava.migration.source=8 -Djava.migration.target=11

# Test with specific JVM flags
mvn test -DargLine="--add-opens java.base/java.lang=ALL-UNNAMED"

# Test with external dependencies
mvn test -Dmaven.test.additionalClasspath=/path/to/extra/jars
```

### Performance Benchmarking
```bash
# Run performance analysis
mvn exec:java -Dexec.mainClass="com.migration.testsuite.AutomatedTestRunner" -Dperformance.benchmark=true

# Compare performance across versions
mvn test -Pjava8 -Dperformance.baseline=true
mvn test -Pjava11 -Dperformance.compare=true
```

This comprehensive testing approach ensures that your Java 8 to JDK 11+ migration is thoroughly validated and any issues are identified early in the process.