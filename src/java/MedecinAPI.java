import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/MedecinAPI")
public class MedecinAPI extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter();
             Connection con = LoginServlet.getConnection()) {

            // Sélection des colonnes à exposer (sans PASSWORD)
            String sql = "SELECT idMed, NomComplet, Specialite, Adresse, Statut, tel FROM medecin";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                json.append("{")
                    .append("\"idMed\":\"").append(rs.getInt("idMed")).append("\",")
                    .append("\"NomComplet\":\"").append(rs.getString("NomComplet")).append("\",")
                    .append("\"Specialite\":\"").append(rs.getString("Specialite")).append("\",")
                    .append("\"Adresse\":\"").append(rs.getString("Adresse")).append("\",")
                    .append("\"Statut\":\"").append(rs.getString("Statut")).append("\",")
                    .append("\"tel\":\"").append(rs.getString("tel")).append("\"")
                    .append("}");
                first = false;
            }
            json.append("]");

            out.print(json.toString());

        } catch (Exception e) {
            e.printStackTrace(); // Affiche l'erreur côté serveur
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try (PrintWriter out = response.getWriter()) {
                out.print("{\"error\":\"Erreur : " + e.getMessage() + "\"}");
            }
        }
    }
}
