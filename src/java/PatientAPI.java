import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/PatientAPI")
public class PatientAPI extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection con = LoginServlet.getConnection()) {
            String sql = "SELECT idPat, NomComplet, Adresse, Sexe, Tel FROM patient";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder();
            json.append("[");
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                json.append("{")
                    .append("\"idPat\":\"").append(rs.getString("idPat")).append("\",")
                    .append("\"NomComplet\":\"").append(rs.getString("NomComplet")).append("\",")
                    .append("\"Adresse\":\"").append(rs.getString("Adresse")).append("\",")
                    .append("\"Sexe\":\"").append(rs.getString("Sexe")).append("\",")
                    .append("\"Tel\":\"").append(rs.getString("Tel")).append("\"")
                    .append("}");
                first = false;
            }
            json.append("]");

            out.print(json.toString());
        } catch (Exception e) {
            out.print("{\"error\":\"Erreur : " + e.getMessage() + "\"}");
        }
    }
}
