package jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiPertama {
    private static final String URL = "jdbc:mysql://localhost:3306/praktikum_pbo";
    private static final String USER = "root";
    // PENTING: Isi password MySQL Workbench kamu di dalam tanda kutip di bawah ini!
    private static final String PASS = "JIYAsukaMATCHA18_"; 

    public static void main(String[] args) {
        System.out.println("Mencoba koneksi ke " + URL + " ...");
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.println("BERHASIL terhubung!");
            System.out.println("Database: " + conn.getCatalog());
            System.out.println("Driver  : " +
                conn.getMetaData().getDriverName() + " " +
                conn.getMetaData().getDriverVersion());
        } catch (SQLException e) {
            System.err.println("GAGAL koneksi: " + e.getMessage());
            System.err.println("Kode error: " + e.getErrorCode());
            e.printStackTrace();
        }
    }
}