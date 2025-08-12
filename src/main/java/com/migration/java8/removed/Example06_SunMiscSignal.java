package com.migration.java8.removed;

import sun.misc.Signal;
import sun.misc.SignalHandler;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: sun.misc.Signal and SignalHandler work for signal handling
 * JDK 11 BEHAVIOR: Classes not accessible, IllegalAccessError
 * 
 * ERROR TYPE: IllegalAccessError
 * ERROR MESSAGE: class cannot access class sun.misc.Signal (in module java.base)
 * 
 * MIGRATION FIX: Use ProcessBuilder, shutdown hooks, or platform-specific solutions
 * EFFORT LEVEL: Complex
 */
public class Example06_SunMiscSignal {
    
    public static void main(String[] args) throws InterruptedException {
        // Install signal handler for SIGTERM
        Signal.handle(new Signal("TERM"), new SignalHandler() {
            @Override
            public void handle(Signal signal) {
                System.out.println("Received signal: " + signal.getName());
                System.exit(0);
            }
        });
        
        // Install signal handler for SIGINT (Ctrl+C)
        SignalHandler oldHandler = Signal.handle(new Signal("INT"), new SignalHandler() {
            @Override
            public void handle(Signal signal) {
                System.out.println("Caught Ctrl+C, cleaning up...");
                // Restore old handler
                Signal.handle(signal, oldHandler);
            }
        });
        
        System.out.println("Signal handlers installed. Press Ctrl+C to test.");
        Thread.sleep(30000); // Wait for 30 seconds
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    public static void migrationFix() {
        // Use shutdown hooks instead
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutdown hook executed - cleaning up...");
        }));
        
        System.out.println("Shutdown hook installed. Application running...");
    }
    */
}