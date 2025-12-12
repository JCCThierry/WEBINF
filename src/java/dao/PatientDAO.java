package dao;

import model.Patient;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private static final String URL = "jdbc:mysql://localhost:3306/hopital_la_paix?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = "C2A0R0l1";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String query = "SELECT * FROM patient";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Patient p = new Patient(
                    rs.getString("idPat"),
                    rs.getString("NomComplet"),
                    rs.getString("Adresse"),
                    rs.getString("Sexe"),
                    rs.getInt("Tel"),
                    rs.getString("Role"),
                    rs.getString("Username"),
                    rs.getString("Password")
                );
                patients.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }

    public Patient loginPatient(String username, String password) {
        String query = "SELECT * FROM patient WHERE Username=? AND Password=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Patient(
                        rs.getString("idPat"),
                        rs.getString("NomComplet"),
                        rs.getString("Adresse"),
                        rs.getString("Sexe"),
                        rs.getInt("Tel"),
                        rs.getString("Role"),
                        rs.getString("Username"),
                        rs.getString("Password")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
