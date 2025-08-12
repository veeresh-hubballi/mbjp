package com.migration.java8.removed;

import sun.jdbc.rowset.CachedRowSet;
import sun.jdbc.rowset.WebRowSet;
import javax.sql.rowset.RowSetFactory;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: sun.jdbc.rowset classes provide RowSet implementations
 * JDK 11 BEHAVIOR: Classes not accessible, use standard javax.sql.rowset
 * 
 * ERROR TYPE: IllegalAccessError
 * ERROR MESSAGE: class cannot access class sun.jdbc.rowset.CachedRowSet
 * 
 * MIGRATION FIX: Use standard javax.sql.rowset APIs
 * EFFORT LEVEL: Simple
 */
public class Example13_SunJdbcRowset {
    
    public static void main(String[] args) {
        try {
            // Using internal sun.jdbc.rowset classes (fails in JDK 11)
            CachedRowSet cachedRowSet = new CachedRowSet();
            cachedRowSet.setUrl("jdbc:h2:mem:test");
            cachedRowSet.setCommand("SELECT * FROM users");
            
            System.out.println("CachedRowSet created: " + cachedRowSet.getClass().getName());
            
            // WebRowSet usage
            WebRowSet webRowSet = new WebRowSet();
            webRowSet.setUrl("jdbc:h2:mem:test");
            System.out.println("WebRowSet created: " + webRowSet.getClass().getName());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Migration fix example (commented out for Java 8 compilation)
    /*
    public static void migrationFix() {
        try {
            // Use standard javax.sql.rowset APIs
            RowSetFactory factory = javax.sql.rowset.RowSetProvider.newFactory();
            
            // Create CachedRowSet using factory
            javax.sql.rowset.CachedRowSet cachedRowSet = factory.createCachedRowSet();
            cachedRowSet.setUrl("jdbc:h2:mem:test");
            cachedRowSet.setCommand("SELECT * FROM users");
            
            System.out.println("Standard CachedRowSet: " + cachedRowSet.getClass().getName());
            
            // Create WebRowSet using factory
            javax.sql.rowset.WebRowSet webRowSet = factory.createWebRowSet();
            webRowSet.setUrl("jdbc:h2:mem:test");
            
            System.out.println("Standard WebRowSet: " + webRowSet.getClass().getName());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}