package com.migration.java8.removed;

import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * BREAKING CHANGE TYPE: Security
 * 
 * JAVA 8 BEHAVIOR: RMI registry accepts all objects by default
 * JDK 11 BEHAVIOR: RMI registry requires explicit filter configuration
 * 
 * ERROR TYPE: SecurityException
 * ERROR MESSAGE: Registry filter prohibits binding of class
 * 
 * MIGRATION FIX: Configure RMI registry filter or use security properties
 * EFFORT LEVEL: Moderate
 */
public class Example18_RMIRegistryFilter {
    
    public interface TestService extends Remote {
        String getMessage() throws RemoteException;
    }
    
    public static class TestServiceImpl implements TestService {
        @Override
        public String getMessage() throws RemoteException {
            return "Hello from RMI service";
        }
    }
    
    public static void main(String[] args) {
        try {
            // Create registry
            Registry registry = LocateRegistry.createRegistry(1099);
            
            // Create service
            TestService service = new TestServiceImpl();
            TestService stub = (TestService) UnicastRemoteObject.exportObject(service, 0);
            
            // This may fail in JDK 11 without proper filter configuration
            registry.bind("TestService", stub);
            System.out.println("Service bound successfully");
            
            // Lookup service
            TestService remoteService = (TestService) registry.lookup("TestService");
            System.out.println("Retrieved: " + remoteService.getMessage());
            
            // Cleanup
            registry.unbind("TestService");
            UnicastRemoteObject.unexportObject(service, true);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Migration fix example (commented out)
    /*
    public static void migrationFix() {
        // Set system property for RMI registry filter
        System.setProperty("sun.rmi.registry.registryFilter", 
            "com.migration.java8.removed.Example18_RMIRegistryFilter$TestService;" +
            "com.migration.java8.removed.Example18_RMIRegistryFilter$TestServiceImpl;" +
            "java.rmi.server.RemoteObjectInvocationHandler;" +
            "java.rmi.server.RemoteObject;" +
            "java.lang.reflect.Proxy;" +
            "java.rmi.Remote;" +
            "!*");
        
        // Alternative: Use jdk.serialFilter system property
        System.setProperty("jdk.serialFilter", 
            "com.migration.java8.removed.**;java.rmi.**;!*");
        
        // Then proceed with normal RMI operations
        try {
            Registry registry = LocateRegistry.createRegistry(1099);
            // ... rest of the code
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}