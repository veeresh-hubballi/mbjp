package com.migration.java8.reflection;

import java.lang.annotation.*;
import java.lang.reflect.Method;

/**
 * BREAKING CHANGE TYPE: Behavioral
 * 
 * JAVA 8 BEHAVIOR: Annotation processing works with all accessible classes
 * JDK 11 BEHAVIOR: Module system affects annotation visibility and processing
 * 
 * ERROR TYPE: IllegalAccessError
 * ERROR MESSAGE: Annotations may not be accessible across module boundaries
 * 
 * MIGRATION FIX: Properly configure module access for annotation processing
 * EFFORT LEVEL: Moderate
 */
public class Example37_AnnotationProcessingChanges {
    
    // Test annotations
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    public @interface TestAnnotation {
        String value() default "";
        int count() default 1;
    }
    
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MethodAnnotation {
        String description();
    }
    
    @TestAnnotation(value = "Class level annotation", count = 5)
    public static class AnnotatedTestClass {
        
        @MethodAnnotation(description = "Test method")
        @TestAnnotation("Method level annotation")
        public void annotatedMethod() {
            System.out.println("Annotated method called");
        }
        
        @Deprecated
        public void deprecatedMethod() {
            System.out.println("Deprecated method called");
        }
        
        public void plainMethod() {
            System.out.println("Plain method called");
        }
    }
    
    public static void main(String[] args) {
        testClassAnnotations();
        testMethodAnnotations();
        testJDKAnnotations();
        testAnnotationInheritance();
    }
    
    private static void testClassAnnotations() {
        System.out.println("=== Class Annotation Processing ===");
        
        Class<?> testClass = AnnotatedTestClass.class;
        
        // Get all annotations
        Annotation[] annotations = testClass.getAnnotations();
        System.out.println("Class annotations count: " + annotations.length);
        
        for (Annotation annotation : annotations) {
            System.out.println("Annotation: " + annotation.annotationType().getSimpleName());
            System.out.println("  Value: " + annotation.toString());
        }
        
        // Test specific annotation
        TestAnnotation testAnnotation = testClass.getAnnotation(TestAnnotation.class);
        if (testAnnotation != null) {
            System.out.println("TestAnnotation found:");
            System.out.println("  value: " + testAnnotation.value());
            System.out.println("  count: " + testAnnotation.count());
        } else {
            System.out.println("TestAnnotation not found on class");
        }
        
        // Test annotation presence
        boolean hasTestAnnotation = testClass.isAnnotationPresent(TestAnnotation.class);
        System.out.println("Has TestAnnotation: " + hasTestAnnotation);
    }
    
    private static void testMethodAnnotations() {
        System.out.println("\n=== Method Annotation Processing ===");
        
        Method[] methods = AnnotatedTestClass.class.getDeclaredMethods();
        
        for (Method method : methods) {
            System.out.println("Method: " + method.getName());
            
            Annotation[] methodAnnotations = method.getAnnotations();
            System.out.println("  Annotations count: " + methodAnnotations.length);
            
            for (Annotation annotation : methodAnnotations) {
                System.out.println("  - " + annotation.annotationType().getSimpleName());
                
                if (annotation instanceof TestAnnotation) {
                    TestAnnotation ta = (TestAnnotation) annotation;
                    System.out.println("    value: " + ta.value());
                    System.out.println("    count: " + ta.count());
                } else if (annotation instanceof MethodAnnotation) {
                    MethodAnnotation ma = (MethodAnnotation) annotation;
                    System.out.println("    description: " + ma.description());
                } else if (annotation instanceof Deprecated) {
                    System.out.println("    This method is deprecated");
                }
            }
            
            // Test specific annotation lookup
            TestAnnotation methodTestAnnotation = method.getAnnotation(TestAnnotation.class);
            if (methodTestAnnotation != null) {
                System.out.println("  Direct TestAnnotation access successful");
            }
        }
    }
    
    private static void testJDKAnnotations() {
        System.out.println("\n=== JDK Annotation Access ===");
        
        // Test accessing JDK class annotations
        Class<?>[] jdkClasses = {
            String.class,
            java.util.ArrayList.class,
            java.lang.Deprecated.class,
            java.lang.Override.class,
            java.lang.FunctionalInterface.class
        };
        
        for (Class<?> clazz : jdkClasses) {
            try {
                System.out.println("Class: " + clazz.getName());
                
                Annotation[] annotations = clazz.getAnnotations();
                System.out.println("  Annotations: " + annotations.length);
                
                for (Annotation annotation : annotations) {
                    System.out.println("  - " + annotation.annotationType().getName());
                }
                
                // Check for specific common annotations
                if (clazz.isAnnotationPresent(Deprecated.class)) {
                    System.out.println("  Class is deprecated");
                }
                
                if (clazz.isAnnotationPresent(FunctionalInterface.class)) {
                    System.out.println("  Class is functional interface");
                }
                
            } catch (Exception e) {
                System.out.println("  Error accessing annotations: " + e.getMessage());
            }
        }
    }
    
    private static void testAnnotationInheritance() {
        System.out.println("\n=== Annotation Inheritance ===");
        
        // Create child class
        class ChildTestClass extends AnnotatedTestClass {
            @Override
            @TestAnnotation("Overridden method")
            public void annotatedMethod() {
                super.annotatedMethod();
            }
        }
        
        Class<?> childClass = ChildTestClass.class;
        Class<?> parentClass = AnnotatedTestClass.class;
        
        System.out.println("Parent class annotations:");
        Annotation[] parentAnnotations = parentClass.getAnnotations();
        for (Annotation annotation : parentAnnotations) {
            System.out.println("  " + annotation.annotationType().getSimpleName());
        }
        
        System.out.println("Child class annotations:");
        Annotation[] childAnnotations = childClass.getAnnotations();
        for (Annotation annotation : childAnnotations) {
            System.out.println("  " + annotation.annotationType().getSimpleName());
        }
        
        // Test method annotation inheritance
        try {
            Method parentMethod = parentClass.getMethod("annotatedMethod");
            Method childMethod = childClass.getMethod("annotatedMethod");
            
            System.out.println("Parent method annotations: " + parentMethod.getAnnotations().length);
            System.out.println("Child method annotations: " + childMethod.getAnnotations().length);
            
            TestAnnotation parentTA = parentMethod.getAnnotation(TestAnnotation.class);
            TestAnnotation childTA = childMethod.getAnnotation(TestAnnotation.class);
            
            if (parentTA != null) {
                System.out.println("Parent TestAnnotation: " + parentTA.value());
            }
            if (childTA != null) {
                System.out.println("Child TestAnnotation: " + childTA.value());
            }
            
        } catch (NoSuchMethodException e) {
            System.out.println("Method not found: " + e.getMessage());
        }
    }
}