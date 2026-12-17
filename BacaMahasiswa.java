package jdbc;

import java.sql.*;

public class BacaMahasiswa {
    private static final String URL = "jdbc:mysql://localhost:3306/praktikum_pbo";
    private static final String USER = "root";
    // Samakan passwordnya dengan KoneksiPertama.java tadi ya!
    private static final String PASS = "JIYAsukaMATCHA18_";

    public static void main(String[] args) {
        String sql = "SELECT nim, nama, jurusan, ipk FROM mahasiswa ORDER BY nama";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("+------------+------------------+--------+------+");
            System.out.printf("| %-10s | %-16s | %-6s | %-4s |\n", "NIM", "NAMA", "JUR", "IPK");
            System.out.println("+------------+------------------+--------+------+");

            int jumlah = 0;
            while (rs.next()) {
                String nim = rs.getString("nim");
                String nama = rs.getString("nama");
                String jurusan = rs.getString("jurusan");
                double ipk = rs.getDouble("ipk");

                System.out.printf("| %-10s | %-16s | %-6s | %.2f |\n",
                    nim, nama, jurusan, ipk);
                jumlah++;
            }
            System.out.println("+------------+------------------+--------+------+");
            System.out.println("Total: " + jumlah + " mahasiswa.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}