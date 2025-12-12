import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/RendezVousAPI")
public class RendezVousAPI extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/hopital_la_paix";
    private static final String USER = "root";
    private static final String PASSWORD = "C2A0R0l1";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL non trouvé !", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        try (PrintWriter out = response.getWriter()) {

            // Récupération des paramètres
            String nomPatient = request.getParameter("NomCompletPatient");
            String nomMedecin = request.getParameter("NomCompletMedecin");
            String dateRdv = request.getParameter("dateRendezvous");

            // Vérification basique
            if (nomPatient == null || nomMedecin == null || dateRdv == null ||
                    nomPatient.isEmpty() || nomMedecin.isEmpty() || dateRdv.isEmpty()) {
                out.print("{\"status\":\"error\",\"message\":\"Paramètres manquants\"}");
                return;
            }

            try (Connection con = getConnection()) {
                String sql = "INSERT INTO rendezvous_enligne (NomCompletPatient, NomCompletMedecin, dateRendezvous) VALUES (?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nomPatient);
                ps.setString(2, nomMedecin);
                ps.setString(3, dateRdv);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    out.print("{\"status\":\"success\",\"message\":\"Rendez-vous enregistré\"}");
                } else {
                    out.print("{\"status\":\"error\",\"message\":\"Échec de l'enregistrement\"}");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                out.print("{\"status\":\"error\",\"message\":\"Erreur SQL : " + e.getMessage() + "\"}");
            }
        }
    }
}
