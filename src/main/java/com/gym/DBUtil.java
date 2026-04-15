package com.gym;

import java.sql.*;

import java.io.FileInputStream;
import java.util.Properties;

public class DBUtil {

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream("db.properties")) {
                props.load(fis);
            }
            
            return DriverManager.getConnection(
                props.getProperty("DB_URL"),
                props.getProperty("DB_USER"),
                props.getProperty("DB_PASS")
            );

        } catch (Exception e) {
            System.out.println(e);
            return null;
        }
    }
}