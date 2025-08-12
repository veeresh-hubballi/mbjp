package com.migration.java8.removed;

import com.sun.awt.AWTUtilities;
import javax.swing.*;
import java.awt.*;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: com.sun.awt.AWTUtilities provides window transparency
 * JDK 11 BEHAVIOR: Class not found compilation error
 * 
 * ERROR TYPE: CompilationError
 * ERROR MESSAGE: package com.sun.awt does not exist
 * 
 * MIGRATION FIX: Use standard JDK APIs like Window.setOpacity()
 * EFFORT LEVEL: Simple
 */
public class Example04_ComSunAWTUtilities {
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Transparency Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(300, 200);
            frame.add(new JLabel("Semi-transparent window", JLabel.CENTER));
            
            // This will fail in JDK 11
            AWTUtilities.setWindowOpacity(frame, 0.7f);
            
            // Window shape manipulation (also removed)
            Shape shape = new java.awt.geom.RoundRectangle2D.Float(0, 0, 300, 200, 20, 20);
            AWTUtilities.setWindowShape(frame, shape);
            
            frame.setVisible(true);
        });
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    public static void migrationFix() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Transparency Test - Fixed");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(300, 200);
            frame.add(new JLabel("Semi-transparent window", JLabel.CENTER));
            
            // Java 7+ standard API
            frame.setOpacity(0.7f);
            
            frame.setVisible(true);
        });
    }
    */
}