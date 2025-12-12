import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/RendezVousMedecinAPI")
public class RendezVousMedecinAPI extends HttpServlet {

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
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("nomComplet") == null) {
                out.print("{\"status\":\"error\",\"message\":\"Médecin non connecté\"}");
                return;
            }

            String nomMedecin = (String) session.getAttribute("nomComplet");

            try (Connection con = getConnection()) {
                // Sélectionner tous les rendez-vous du médecin connecté
                String sql = "SELECT * FROM rendezvous_enligne WHERE NomCompletMedecin = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nomMedecin);
                ResultSet rs = ps.executeQuery();

                StringBuilder json = new StringBuilder();
                json.append("[");
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    json.append("{")
                        .append("\"idRendezvous\":").append(rs.getInt("idRendezvous")).append(",")
                        .append("\"NomCompletPatient\":\"").append(rs.getString("NomCompletPatient")).append("\",")
                        .append("\"NomCompletMedecin\":\"").append(rs.getString("NomCompletMedecin")).append("\",")
                        .append("\"dateActuelle\":\"").append(rs.getString("dateActuelle")).append("\",")
                        .append("\"dateRendezvous\":\"").append(rs.getString("dateRendezvous")).append("\"")
                        .append("}");
                    first = false;
                }
                json.append("]");
                out.print(json.toString());

            } catch (SQLException e) {
                out.print("{\"status\":\"error\",\"message\":\"Erreur SQL : " + e.getMessage() + "\"}");
            }
        }
    }
}
