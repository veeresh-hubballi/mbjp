package com.migration.testsuite;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Tracks test execution results and provides detailed reporting
 * for the migration test suite.
 */
public class TestExecutionTracker {
    
    private final Map<String, TestResult> results = new LinkedHashMap<>();
    private final Map<String, Exception> loadingFailures = new HashMap<>();
    private final LocalDateTime startTime = LocalDateTime.now();
    
    public void startTest(String testName) {
        results.put(testName, new TestResult(testName, LocalDateTime.now()));
    }
    
    public void recordSuccess(String testName) {
        TestResult result = results.get(testName);
        if (result != null) {
            result.markSuccess();
        }
    }
    
    public void recordFailure(String testName, Exception exception) {
        TestResult result = results.get(testName);
        if (result != null) {
            result.markFailure(exception);
        }
    }
    
    public void recordLoadingFailure(String className, Exception exception) {
        loadingFailures.put(className, exception);
    }
    
    public String generateSummaryReport() {
        StringBuilder report = new StringBuilder();
        
        report.append("=== Migration Test Suite Execution Report ===\n");
        report.append("Execution Time: ").append(startTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n");
        report.append("Java Version: ").append(System.getProperty("java.version")).append("\n");
        report.append("Java Vendor: ").append(System.getProperty("java.vendor")).append("\n\n");
        
        // Summary statistics
        long totalTests = results.size();
        long successfulTests = results.values().stream()
            .mapToLong(r -> r.isSuccess() ? 1 : 0)
            .sum();
        long failedTests = totalTests - successfulTests;
        
        report.append("=== Test Results Summary ===\n");
        report.append("Total Tests: ").append(totalTests).append("\n");
        report.append("Successful: ").append(successfulTests).append(" (")
              .append(String.format("%.1f", (successfulTests * 100.0) / totalTests)).append("%)\n");
        report.append("Failed: ").append(failedTests).append(" (")
              .append(String.format("%.1f", (failedTests * 100.0) / totalTests)).append("%)\n");
        report.append("Loading Failures: ").append(loadingFailures.size()).append("\n\n");
        
        // Category breakdown
        report.append("=== Category Breakdown ===\n");
        generateCategoryBreakdown(report);
        
        // Failed tests details
        if (failedTests > 0) {
            report.append("\n=== Failed Tests Details ===\n");
            results.values().stream()
                .filter(r -> !r.isSuccess())
                .forEach(r -> {
                    report.append("❌ ").append(getSimpleClassName(r.getTestName())).append("\n");
                    if (r.getException() != null) {
                        report.append("   Error: ").append(r.getException().getMessage()).append("\n");
                    }
                });
        }
        
        // Loading failures
        if (!loadingFailures.isEmpty()) {
            report.append("\n=== Class Loading Failures ===\n");
            loadingFailures.forEach((className, exception) -> {
                report.append("❌ ").append(getSimpleClassName(className)).append("\n");
                report.append("   Error: ").append(exception.getMessage()).append("\n");
            });
        }
        
        // Performance metrics
        report.append("\n=== Performance Metrics ===\n");
        generatePerformanceMetrics(report);
        
        return report.toString();
    }
    
    private void generateCategoryBreakdown(StringBuilder report) {
        Map<String, CategoryStats> categoryStats = new HashMap<>();
        
        // Initialize categories
        String[] categories = {"removed", "nashorn", "classloading", "security", 
                              "gc", "strings", "modules", "xml", "tools"};
        for (String category : categories) {
            categoryStats.put(category, new CategoryStats(category));
        }
        
        // Populate statistics
        results.values().forEach(result -> {
            String testName = result.getTestName().toLowerCase();
            for (String category : categories) {
                if (testName.contains(category)) {
                    CategoryStats stats = categoryStats.get(category);
                    stats.incrementTotal();
                    if (result.isSuccess()) {
                        stats.incrementSuccess();
                    }
                    break;
                }
            }
        });
        
        // Generate report
        categoryStats.values().forEach(stats -> {
            if (stats.getTotal() > 0) {
                double successRate = (stats.getSuccessful() * 100.0) / stats.getTotal();
                report.append(String.format("%-15s: %2d/%2d tests (%.1f%%) %s\n", 
                    capitalizeFirst(stats.getCategoryName()),
                    stats.getSuccessful(),
                    stats.getTotal(),
                    successRate,
                    successRate == 100.0 ? "✅" : successRate >= 80.0 ? "⚠️" : "❌"));
            }
        });
    }
    
    private void generatePerformanceMetrics(StringBuilder report) {
        if (results.isEmpty()) {
            report.append("No performance data available\n");
            return;
        }
        
        List<Long> executionTimes = results.values().stream()
            .filter(r -> r.getExecutionTimeMs() > 0)
            .map(TestResult::getExecutionTimeMs)
            .sorted()
            .toList();
        
        if (executionTimes.isEmpty()) {
            report.append("No execution time data available\n");
            return;
        }
        
        long totalTime = executionTimes.stream().mapToLong(Long::longValue).sum();
        double avgTime = totalTime / (double) executionTimes.size();
        long medianTime = executionTimes.get(executionTimes.size() / 2);
        long maxTime = executionTimes.get(executionTimes.size() - 1);
        long minTime = executionTimes.get(0);
        
        report.append(String.format("Total Execution Time: %d ms\n", totalTime));
        report.append(String.format("Average Test Time: %.1f ms\n", avgTime));
        report.append(String.format("Median Test Time: %d ms\n", medianTime));
        report.append(String.format("Fastest Test: %d ms\n", minTime));
        report.append(String.format("Slowest Test: %d ms\n", maxTime));
        
        // Identify slow tests
        List<TestResult> slowTests = results.values().stream()
            .filter(r -> r.getExecutionTimeMs() > avgTime * 2)
            .sorted((a, b) -> Long.compare(b.getExecutionTimeMs(), a.getExecutionTimeMs()))
            .limit(5)
            .toList();
        
        if (!slowTests.isEmpty()) {
            report.append("\nSlowest Tests:\n");
            slowTests.forEach(test -> {
                report.append(String.format("  %s: %d ms\n", 
                    getSimpleClassName(test.getTestName()), 
                    test.getExecutionTimeMs()));
            });
        }
    }
    
    private String getSimpleClassName(String fullClassName) {
        return fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
    }
    
    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
    
    // Inner classes for data tracking
    private static class TestResult {
        private final String testName;
        private final LocalDateTime startTime;
        private LocalDateTime endTime;
        private boolean success = false;
        private Exception exception;
        
        public TestResult(String testName, LocalDateTime startTime) {
            this.testName = testName;
            this.startTime = startTime;
        }
        
        public void markSuccess() {
            this.success = true;
            this.endTime = LocalDateTime.now();
        }
        
        public void markFailure(Exception exception) {
            this.success = false;
            this.exception = exception;
            this.endTime = LocalDateTime.now();
        }
        
        public String getTestName() { return testName; }
        public boolean isSuccess() { return success; }
        public Exception getException() { return exception; }
        
        public long getExecutionTimeMs() {
            if (endTime == null) return 0;
            return java.time.Duration.between(startTime, endTime).toMillis();
        }
    }
    
    private static class CategoryStats {
        private final String categoryName;
        private int total = 0;
        private int successful = 0;
        
        public CategoryStats(String categoryName) {
            this.categoryName = categoryName;
        }
        
        public void incrementTotal() { total++; }
        public void incrementSuccess() { successful++; }
        
        public String getCategoryName() { return categoryName; }
        public int getTotal() { return total; }
        public int getSuccessful() { return successful; }
    }
}