package org.example;

import org.example.entity.Car;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Hibernate Application Start ===");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("Java home: " + System.getProperty("java.home"));
        
        // Диагностика ClassLoader
        System.out.println("\n=== ClassLoader Diagnostics ===");
        System.out.println("Context ClassLoader: " + Thread.currentThread().getContextClassLoader());
        System.out.println("MySQL Driver ClassLoader: " + com.mysql.cj.jdbc.Driver.class.getClassLoader());
        System.out.println("java.sql.Driver ClassLoader: " + java.sql.Driver.class.getClassLoader());
        
        // Проверка зарегистрированных драйверов
        System.out.println("\n=== Registered JDBC Drivers ===");
        Enumeration<java.sql.Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            java.sql.Driver d = drivers.nextElement();
            System.out.println("  - " + d.getClass().getName() + " (loaded by: " + d.getClass().getClassLoader() + ")");
        }
        
        // Попытка зарегистрировать драйвер вручную
        try {
            System.out.println("\n🔧 Attempting manual driver registration...");
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver class loaded successfully");
            
            // Создаем драйвер через рефлексию
            java.sql.Driver driver = (java.sql.Driver) Class.forName("com.mysql.cj.jdbc.Driver")
                    .getDeclaredConstructor()
                    .newInstance();
            DriverManager.registerDriver(driver);
            System.out.println("✅ Driver registered manually");
            
        } catch (Exception e) {
            System.err.println("❌ Manual driver registration failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        SessionFactory factory = null;
        try {
            System.out.println("\n🔄 Initializing Hibernate...");
            
            factory = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Car.class)
                    .buildSessionFactory();
            
            System.out.println("✅ SessionFactory created successfully!");

            try (Session session = factory.getCurrentSession()) {
                Car car = new Car("Tesla", 2023, 79990.99, "Red", 250.0);
                System.out.println("🚗 Car object created: " + car);

                session.beginTransaction();
                System.out.println("📝 Transaction started, saving car...");
                
                session.persist(car);
                System.out.println("💾 Car persisted, committing transaction...");
                
                session.getTransaction().commit();
                System.out.println("✅ Transaction committed successfully!");
                System.out.println("🎉 Car saved successfully! ID: " + car.getId());
            }
            
        } catch (Exception e) {
            System.err.println("\n❌ ERROR: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (factory != null && !factory.isClosed()) {
                factory.close();
                System.out.println("🔒 SessionFactory closed.");
            }
        }
        
        System.out.println("\n=== Hibernate Application End ===");
    }
}