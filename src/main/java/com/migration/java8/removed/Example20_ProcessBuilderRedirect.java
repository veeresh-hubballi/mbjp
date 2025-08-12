package com.migration.java8.removed;

import java.io.IOException;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: ProcessBuilder redirect to/from INHERIT works differently
 * JDK 11 BEHAVIOR: Changed behavior for ProcessBuilder.Redirect.INHERIT
 * 
 * ERROR TYPE: BehavioralChange
 * ERROR MESSAGE: Different process inheritance behavior
 * 
 * MIGRATION FIX: Explicitly handle process streams or use newer redirect methods
 * EFFORT LEVEL: Simple
 */
public class Example20_ProcessBuilderRedirect {
    
    public static void main(String[] args) {
        demonstrateInheritRedirect();
        demonstratePipeRedirect();
    }
    
    public static void demonstrateInheritRedirect() {
        System.out.println("=== ProcessBuilder INHERIT Redirect ===");
        try {
            ProcessBuilder pb = new ProcessBuilder();
            
            // Set up command based on OS
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                pb.command("cmd", "/c", "echo Hello from Windows && echo Error message >&2");
            } else {
                pb.command("sh", "-c", "echo 'Hello from Unix' && echo 'Error message' >&2");
            }
            
            // This behavior changed between Java 8 and 11
            pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
            pb.redirectError(ProcessBuilder.Redirect.INHERIT);
            pb.redirectInput(ProcessBuilder.Redirect.INHERIT);
            
            System.out.println("Starting process with INHERIT redirect...");
            Process process = pb.start();
            int exitCode = process.waitFor();
            System.out.println("Process exited with code: " + exitCode);
            
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    public static void demonstratePipeRedirect() {
        System.out.println("\n=== ProcessBuilder PIPE Redirect ===");
        try {
            ProcessBuilder pb = new ProcessBuilder();
            
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                pb.command("cmd", "/c", "dir");
            } else {
                pb.command("ls", "-la");
            }
            
            // PIPE behavior also has subtle differences
            pb.redirectOutput(ProcessBuilder.Redirect.PIPE);
            pb.redirectError(ProcessBuilder.Redirect.PIPE);
            
            Process process = pb.start();
            
            // Reading output - behavior may differ
            try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("OUT: " + line);
                }
            }
            
            // Reading error stream
            try (java.io.BufferedReader errorReader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errorReader.readLine()) != null) {
                    System.out.println("ERR: " + line);
                }
            }
            
            int exitCode = process.waitFor();
            System.out.println("Process exited with code: " + exitCode);
            
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    // Migration considerations (commented out)
    /*
    public static void migrationBestPractices() {
        try {
            ProcessBuilder pb = new ProcessBuilder("echo", "test");
            
            // More explicit approach for consistent behavior
            java.io.File outputFile = java.io.File.createTempFile("process_out", ".txt");
            java.io.File errorFile = java.io.File.createTempFile("process_err", ".txt");
            
            pb.redirectOutput(outputFile);
            pb.redirectError(errorFile);
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            // Read output files explicitly
            try (java.nio.file.Files.lines(outputFile.toPath())) {
                // Process output
            }
            
            // Cleanup
            outputFile.delete();
            errorFile.delete();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}