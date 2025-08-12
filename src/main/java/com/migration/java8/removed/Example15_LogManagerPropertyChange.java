package com.migration.java8.removed;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeEvent;
import java.util.logging.LogManager;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: LogManager.addPropertyChangeListener() method exists
 * JDK 11 BEHAVIOR: Method removed completely
 * 
 * ERROR TYPE: CompilationError
 * ERROR MESSAGE: cannot find symbol: method addPropertyChangeListener(PropertyChangeListener)
 * 
 * MIGRATION FIX: Use alternative monitoring or custom implementation
 * EFFORT LEVEL: Moderate
 */
public class Example15_LogManagerPropertyChange {
    
    public static void main(String[] args) {
        LogManager logManager = LogManager.getLogManager();
        
        // Add property change listener (removed in JDK 11)
        PropertyChangeListener listener = new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                System.out.println("Logging property changed: " + 
                    evt.getPropertyName() + " = " + evt.getNewValue());
            }
        };
        
        logManager.addPropertyChangeListener(listener);
        
        // Simulate configuration change
        System.setProperty("java.util.logging.config.file", "logging.properties");
        
        try {
            logManager.readConfiguration();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Remove listener (also removed)
        logManager.removePropertyChangeListener(listener);
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    static class MigrationExample {
        // Custom monitoring approach
        private static volatile String lastConfigFile = null;
        
        public static void monitorLoggingChanges() {
            // Poll for changes instead
            Thread monitor = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    String currentConfigFile = System.getProperty("java.util.logging.config.file");
                    if (!Objects.equals(lastConfigFile, currentConfigFile)) {
                        System.out.println("Logging config changed from " + 
                            lastConfigFile + " to " + currentConfigFile);
                        lastConfigFile = currentConfigFile;
                    }
                    
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            
            monitor.setDaemon(true);
            monitor.start();
        }
        
        // Alternative: Use file watching service
        public static void watchConfigFile() {
            try {
                WatchService watchService = FileSystems.getDefault().newWatchService();
                Path configPath = Paths.get(System.getProperty("java.util.logging.config.file", ""));
                Path dir = configPath.getParent();
                
                if (dir != null) {
                    dir.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    */
}