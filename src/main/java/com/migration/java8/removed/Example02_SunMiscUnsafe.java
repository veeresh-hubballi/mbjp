package com.migration.java8.removed;

import sun.misc.Unsafe;
import java.lang.reflect.Field;

/**
 * BREAKING CHANGE TYPE: Removal
 * 
 * JAVA 8 BEHAVIOR: sun.misc.Unsafe methods accessible via reflection
 * JDK 11 BEHAVIOR: IllegalAccessError or warnings with --illegal-access
 * 
 * ERROR TYPE: IllegalAccessError
 * ERROR MESSAGE: class com.migration.java8.removed.Example02_SunMiscUnsafe cannot access class sun.misc.Unsafe
 * 
 * MIGRATION FIX: Use VarHandle, MethodHandle, or standard Java APIs
 * EFFORT LEVEL: Complex
 */
public class Example02_SunMiscUnsafe {
    private static final Unsafe unsafe;
    
    static {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            unsafe = (Unsafe) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    public static void main(String[] args) throws Exception {
        // Direct memory allocation
        long memoryAddress = unsafe.allocateMemory(4);
        unsafe.putInt(memoryAddress, 42);
        int value = unsafe.getInt(memoryAddress);
        System.out.println("Value from direct memory: " + value);
        unsafe.freeMemory(memoryAddress);
        
        // Object field manipulation
        TestClass obj = new TestClass();
        Field privateField = TestClass.class.getDeclaredField("privateValue");
        long fieldOffset = unsafe.objectFieldOffset(privateField);
        unsafe.putInt(obj, fieldOffset, 123);
        System.out.println("Modified private field: " + obj.getPrivateValue());
    }
    
    static class TestClass {
        private int privateValue = 0;
        
        public int getPrivateValue() {
            return privateValue;
        }
    }
}