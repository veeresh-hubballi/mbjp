package com.migration.java8.nashorn;

import jdk.nashorn.api.tree.*;
import java.util.List;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: jdk.nashorn.api.tree package provides AST parsing capabilities
 * JDK 11 BEHAVIOR: Package deprecated with warning, removed in JDK 15+
 * 
 * ERROR TYPE: CompilationError (in JDK 15+), DeprecationWarning (JDK 11)
 * ERROR MESSAGE: package jdk.nashorn.api.tree does not exist
 * 
 * MIGRATION FIX: Use alternative JavaScript parsers or AST libraries
 * EFFORT LEVEL: Complex
 */
public class Example27_NashornParserAPI {
    
    public static void main(String[] args) {
        try {
            demonstrateBasicParsing();
            demonstrateASTTraversal();
            demonstrateParserDiagnostics();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void demonstrateBasicParsing() {
        System.out.println("=== Basic JavaScript Parsing ===");
        
        try {
            // Create parser instance
            Parser parser = Parser.create();
            
            // Parse simple JavaScript code
            String jsCode = "function hello(name) { return 'Hello, ' + name + '!'; }";
            CompilationUnitTree cu = parser.parse("test.js", jsCode, null);
            
            System.out.println("Parsed successfully: " + cu.getClass().getSimpleName());
            System.out.println("Source elements: " + cu.getSourceElements().size());
            
            // Traverse source elements
            for (Tree sourceElement : cu.getSourceElements()) {
                System.out.println("Element type: " + sourceElement.getKind());
                if (sourceElement instanceof FunctionDeclarationTree) {
                    FunctionDeclarationTree func = (FunctionDeclarationTree) sourceElement;
                    System.out.println("Function name: " + func.getName().getName());
                    System.out.println("Parameter count: " + func.getParameters().size());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Parser not available: " + e.getMessage());
        }
    }
    
    private static void demonstrateASTTraversal() {
        System.out.println("\n=== AST Traversal ===");
        
        try {
            Parser parser = Parser.create();
            
            // Parse more complex JavaScript
            String complexJS = 
                "var x = 10;\n" +
                "var y = 20;\n" +
                "function calculate(a, b) {\n" +
                "  var result = a + b;\n" +
                "  if (result > 25) {\n" +
                "    return result * 2;\n" +
                "  } else {\n" +
                "    return result;\n" +
                "  }\n" +
                "}\n" +
                "var output = calculate(x, y);";
            
            CompilationUnitTree cu = parser.parse("complex.js", complexJS, null);
            
            // Create a visitor to traverse the AST
            SimpleTreeVisitor<Void, Void> visitor = new SimpleTreeVisitor<Void, Void>() {
                @Override
                public Void visitVariable(VariableTree node, Void p) {
                    System.out.println("Variable: " + node.getName().getName());
                    return super.visitVariable(node, p);
                }
                
                @Override
                public Void visitFunctionDeclaration(FunctionDeclarationTree node, Void p) {
                    System.out.println("Function: " + node.getName().getName());
                    System.out.println("Parameters: " + node.getParameters().size());
                    return super.visitFunctionDeclaration(node, p);
                }
                
                @Override
                public Void visitIf(IfTree node, Void p) {
                    System.out.println("If statement found");
                    return super.visitIf(node, p);
                }
                
                @Override
                public Void visitBinary(BinaryTree node, Void p) {
                    System.out.println("Binary operation: " + node.getKind());
                    return super.visitBinary(node, p);
                }
            };
            
            // Traverse the AST
            for (Tree sourceElement : cu.getSourceElements()) {
                sourceElement.accept(visitor, null);
            }
            
        } catch (Exception e) {
            System.out.println("AST traversal failed: " + e.getMessage());
        }
    }
    
    private static void demonstrateParserDiagnostics() {
        System.out.println("\n=== Parser Diagnostics ===");
        
        try {
            Parser parser = Parser.create();
            
            // Parse JavaScript with syntax errors
            String invalidJS = 
                "function broken() {\n" +
                "  var x = ;\n" +  // Syntax error
                "  return x\n" +    // Missing semicolon
                "}\n" +
                "var y = broken(;\n"; // Missing closing parenthesis
            
            DiagnosticListener diagnosticListener = new DiagnosticListener() {
                @Override
                public void report(Diagnostic diagnostic) {
                    System.out.println("Diagnostic: " + diagnostic.getKind());
                    System.out.println("  Message: " + diagnostic.getMessage());
                    System.out.println("  Line: " + diagnostic.getLineNumber());
                    System.out.println("  Column: " + diagnostic.getColumnNumber());
                    
                    if (diagnostic.getSource() != null) {
                        System.out.println("  Source: " + diagnostic.getSource().getName());
                    }
                }
            };
            
            // Parse with diagnostic listener
            CompilationUnitTree cu = parser.parse("invalid.js", invalidJS, diagnosticListener);
            
            if (cu != null) {
                System.out.println("Parsing completed despite errors");
                System.out.println("Source elements found: " + cu.getSourceElements().size());
            } else {
                System.out.println("Parsing failed completely");
            }
            
        } catch (Exception e) {
            System.out.println("Diagnostic demonstration failed: " + e.getMessage());
        }
    }
    
    // Migration alternatives (commented out)
    /*
    // Alternative 1: Use Rhino's AST parser
    public static void useRhinoParser() {
        try {
            // Add dependency: org.mozilla:rhino
            org.mozilla.javascript.Context cx = org.mozilla.javascript.Context.enter();
            try {
                org.mozilla.javascript.ast.AstRoot root = 
                    cx.parse("function test() { return 42; }", "test.js", 1);
                
                // Traverse Rhino AST
                root.visit(new org.mozilla.javascript.ast.NodeVisitor() {
                    @Override
                    public boolean visit(org.mozilla.javascript.ast.AstNode node) {
                        System.out.println("Node type: " + node.getClass().getSimpleName());
                        return true;
                    }
                });
            } finally {
                org.mozilla.javascript.Context.exit();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Alternative 2: Use Esprima Java port
    public static void useEsprimaJava() {
        // Add dependency: com.github.javaparser:javaparser-core (for inspiration)
        // Or implement custom JavaScript parser
        
        // Note: There's no direct Java port of Esprima, but similar concepts apply
        System.out.println("Would use alternative JavaScript parser");
    }
    
    // Alternative 3: Use external JavaScript parser via ProcessBuilder
    public static void useExternalParser() throws Exception {
        // Use Node.js with Esprima or Acorn parser
        java.io.File jsFile = new java.io.File("parser.js");
        try (java.io.FileWriter writer = new java.io.FileWriter(jsFile)) {
            writer.write("const acorn = require('acorn');\n");
            writer.write("const code = process.argv[2];\n");
            writer.write("try {\n");
            writer.write("  const ast = acorn.parse(code, {ecmaVersion: 2020});\n");
            writer.write("  console.log(JSON.stringify(ast, null, 2));\n");
            writer.write("} catch (e) {\n");
            writer.write("  console.error('Parse error:', e.message);\n");
            writer.write("}\n");
        }
        
        ProcessBuilder pb = new ProcessBuilder("node", "parser.js", "function test() { return 42; }");
        Process process = pb.start();
        
        // Read output
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
        
        jsFile.delete();
    }
    
    // Alternative 4: Custom simple parser
    public static class SimpleJSParser {
        public static void parseBasicStructure(String jsCode) {
            String[] lines = jsCode.split("\n");
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.startsWith("function ")) {
                    System.out.println("Function found at line " + (i + 1));
                } else if (line.startsWith("var ")) {
                    System.out.println("Variable declaration at line " + (i + 1));
                } else if (line.contains("if (")) {
                    System.out.println("If statement at line " + (i + 1));
                }
            }
        }
    }
    */
}