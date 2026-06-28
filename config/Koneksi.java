package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class Koneksi {

    public static Connection connect() {
        Connection conn = null;
        try {
            // Load Driver explicitly to prevent issues in some environments
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Connect to db_seblak_hedon on port 3306
            String url = "jdbc:mysql://localhost:3306/db_seblak_hedon?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String pass = "";

            conn = DriverManager.getConnection(url, user, pass);
            System.out.println("[SUCCESS] Database Connected successfully.");
        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] MySQL Driver not found: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] Connection failed: " + e.getMessage());
        }
        return conn;
    }
}
