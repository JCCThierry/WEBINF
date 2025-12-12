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

@WebServlet("/PrescriptionMedecinAPI")
public class PrescriptionMedecinAPI extends HttpServlet {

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

            try (Connection con = getConnection()) {
                String sql = "SELECT * FROM prescription_rendezvous"; // <-- Tous les enregistrements
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                StringBuilder json = new StringBuilder();
                json.append("[");
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    json.append("{")
                        .append("\"NoPres\":").append(rs.getInt("NoPres")).append(",")
                        .append("\"noconsultation\":").append(rs.getInt("noconsultation")).append(",")
                        .append("\"idPat1\":").append(rs.getInt("idPat1")).append(",")
                        .append("\"idMed1\":").append(rs.getInt("idMed1")).append(",")
                        .append("\"dateActuelle\":\"").append(rs.getString("dateActuelle")).append("\",")
                        .append("\"dateRendezVous\":\"").append(rs.getString("dateRendezVous")).append("\"")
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
