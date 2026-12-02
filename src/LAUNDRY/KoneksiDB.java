package LAUNDRY;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {
    private static final String URL = "jdbc:mysql://localhost:3306/laundryvera";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getKoneksi() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.err.println("Gagal terkoneksi ke Database: " + e.getMessage());
            return null;
        }
    }
}



