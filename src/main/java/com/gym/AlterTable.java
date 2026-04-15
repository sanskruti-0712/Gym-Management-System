package com.gym;

import com.gym.db.DBConnection;
import java.sql.Connection;
import java.sql.Statement;

public class AlterTable {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("ALTER TABLE attendance ADD COLUMN check_out DATETIME NULL;");
            System.out.println("Table altered successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
