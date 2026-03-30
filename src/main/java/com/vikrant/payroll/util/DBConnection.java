package com.vikrant.payroll.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {

    private static DBConnection instance;
    private Connection connection;
    private String url;
    private String user;
    private String password;

    private DBConnection() {
        try {
            // load properties from db.properties file
            Properties props = new Properties();
            InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties");

            if (input == null) {
                System.out.println("ERROR: db.properties not found in classpath!");
                return;
            }

            props.load(input);
            this.url = props.getProperty("db.url");
            this.user = props.getProperty("db.user");
            this.password = props.getProperty("db.password");

            // load the mysql driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("DB driver loaded successfully");

            this.connection = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to database: " + url);

        } catch (Exception e) {
            System.out.println("Failed to connect to database");
            e.printStackTrace();
        }
    }

    // singleton pattern - only one connection
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        } else {
            try {
                // reconnect if connection is closed
                if (instance.getConnection() == null || instance.getConnection().isClosed()) {
                    instance = new DBConnection();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
