package com.migration.java8.nashorn;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: JavaImporter provides convenient way to import Java packages
 * JDK 11 BEHAVIOR: Deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: ReferenceError (in alternative engines), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: ReferenceError: "JavaImporter" is not defined
 * 
 * MIGRATION FIX: Use explicit Java.type() calls or alternative import mechanisms
 * EFFORT LEVEL: Simple
 */
public class Example28_JavaImporterUsage {
    
    public static void main(String[] args) {
        try {
            demonstrateBasicJavaImporter();
            demonstrateMultiplePackageImport();
            demonstrateNestedImports();
            demonstrateImportConflicts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void demonstrateBasicJavaImporter() throws ScriptException {
        System.out.println("=== Basic JavaImporter Usage ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Traditional way without JavaImporter
        engine.eval("var ArrayList = Java.type('java.util.ArrayList')");
        engine.eval("var HashMap = Java.type('java.util.HashMap')");
        engine.eval("var list1 = new ArrayList()");
        engine.eval("var map1 = new HashMap()");
        engine.eval("print('Traditional way - List: ' + list1.getClass().getSimpleName())");
        
        // Using JavaImporter for java.util package
        engine.eval("var JavaUtil = new JavaImporter(java.util)");
        engine.eval("with (JavaUtil) {");
        engine.eval("  var list2 = new ArrayList()");
        engine.eval("  var map2 = new HashMap()");
        engine.eval("  var set = new HashSet()");
        engine.eval("  list2.add('Item 1')");
        engine.eval("  list2.add('Item 2')");
        engine.eval("  map2.put('key1', 'value1')");
        engine.eval("  set.add('unique1')");
        engine.eval("  print('JavaImporter way - List size: ' + list2.size())");
        engine.eval("  print('JavaImporter way - Map: ' + map2)");
        engine.eval("  print('JavaImporter way - Set: ' + set)");
        engine.eval("}");
    }
    
    private static void demonstrateMultiplePackageImport() throws ScriptException {
        System.out.println("\n=== Multiple Package Import ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Import multiple packages at once
        engine.eval("var JavaImports = new JavaImporter(java.util, java.io, java.text)");
        engine.eval("with (JavaImports) {");
        
        // Use classes from java.util
        engine.eval("  var list = new ArrayList()");
        engine.eval("  var date = new Date()");
        
        // Use classes from java.io
        engine.eval("  var file = new File('test.txt')");
        engine.eval("  print('File exists: ' + file.exists())");
        
        // Use classes from java.text
        engine.eval("  var formatter = new SimpleDateFormat('yyyy-MM-dd')");
        engine.eval("  var formattedDate = formatter.format(date)");
        engine.eval("  print('Formatted date: ' + formattedDate)");
        
        // Use classes from java.util
        engine.eval("  list.add('Multi-package item 1')");
        engine.eval("  list.add('Multi-package item 2')");
        engine.eval("  print('List from multi-import: ' + list)");
        
        engine.eval("}");
    }
    
    private static void demonstrateNestedImports() throws ScriptException {
        System.out.println("\n=== Nested Imports ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Nested JavaImporter usage
        engine.eval("var OuterImports = new JavaImporter(java.util)");
        engine.eval("with (OuterImports) {");
        engine.eval("  var outerList = new ArrayList()");
        engine.eval("  outerList.add('Outer item')");
        
        // Nested import for different package
        engine.eval("  var InnerImports = new JavaImporter(java.io)");
        engine.eval("  with (InnerImports) {");
        engine.eval("    var file = new File('nested.txt')");
        engine.eval("    print('Nested file: ' + file.getName())");
        
        // Still can access outer scope
        engine.eval("    outerList.add('Added from inner scope')");
        engine.eval("    print('Outer list from inner: ' + outerList)");
        engine.eval("  }");
        
        engine.eval("  print('Back in outer scope: ' + outerList.size())");
        engine.eval("}");
    }
    
    private static void demonstrateImportConflicts() throws ScriptException {
        System.out.println("\n=== Import Conflicts ===");
        
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");
        
        if (engine == null) {
            System.out.println("Nashorn engine not available!");
            return;
        }
        
        // Demonstrate name conflicts and resolution
        engine.eval("var JavaImports = new JavaImporter(java.util, java.awt)");
        engine.eval("with (JavaImports) {");
        
        // Both java.util.List and java.awt.List exist
        // JavaImporter resolves to the first imported package
        try {
            engine.eval("  var list = new List()"); // This may fail as List is interface
        } catch (ScriptException e) {
            System.out.println("List conflict - cannot instantiate interface");
        }
        
        // Use concrete classes instead
        engine.eval("  var utilList = new ArrayList()"); // From java.util
        engine.eval("  utilList.add('Util list item')");
        engine.eval("  print('Util list: ' + utilList)");
        
        // Explicitly specify when there are conflicts
        engine.eval("  var awtList = new java.awt.List()"); // Explicit package
        engine.eval("  awtList.add('AWT item')");
        engine.eval("  print('AWT list items: ' + awtList.getItemCount())");
        
        engine.eval("}");
    }
    
    // Migration strategies (commented out)
    /*
    public static void migrationStrategies() throws ScriptException {
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("rhino"); // or alternative
        
        if (engine == null) {
            System.out.println("Alternative engine not available");
            return;
        }
        
        // Strategy 1: Use explicit Java.type() calls
        engine.eval("var ArrayList = Java.type('java.util.ArrayList')");
        engine.eval("var HashMap = Java.type('java.util.HashMap')");
        engine.eval("var File = Java.type('java.io.File')");
        engine.eval("var SimpleDateFormat = Java.type('java.text.SimpleDateFormat')");
        
        // Strategy 2: Create custom import function
        engine.eval("function importJava(packageName) {" +
                   "  var pkg = {};" +
                   "  pkg.ArrayList = Java.type(packageName + '.ArrayList');" +
                   "  pkg.HashMap = Java.type(packageName + '.HashMap');" +
                   "  pkg.HashSet = Java.type(packageName + '.HashSet');" +
                   "  return pkg;" +
                   "}");
        
        engine.eval("var javaUtil = importJava('java.util')");
        engine.eval("var list = new javaUtil.ArrayList()");
        
        // Strategy 3: Use Rhino's importPackage (if available)
        try {
            engine.eval("importPackage(java.util)");
            engine.eval("var rhinoList = new ArrayList()");
            engine.eval("rhinoList.add('Rhino item')");
            engine.eval("print('Rhino list: ' + rhinoList)");
        } catch (ScriptException e) {
            System.out.println("importPackage not available: " + e.getMessage());
        }
        
        // Strategy 4: Pre-define common imports
        engine.eval("var $ = {" +
                   "  ArrayList: Java.type('java.util.ArrayList')," +
                   "  HashMap: Java.type('java.util.HashMap')," +
                   "  File: Java.type('java.io.File')," +
                   "  Date: Java.type('java.util.Date')" +
                   "}");
        
        engine.eval("var list = new $.ArrayList()");
        engine.eval("var file = new $.File('test.txt')");
        engine.eval("print('Pre-defined imports work: ' + list.getClass().getSimpleName())");
    }
    */
}