import java.io.IOException;
import java.io.PrintWriter;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final String URL = "jdbc:mysql://localhost:3306/hopital_la_paix";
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {

            // Ranmase done yo
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String role = request.getParameter("role");

            // ⚡ Nouvo paramèt pou API: si "api"=true → repons an JSON
            boolean isApi = "true".equals(request.getParameter("api"));

            switch (role) {
                case "Médecin": {
                    try (Connection con = getConnection()) {
                        String sql = "SELECT * FROM medecin WHERE UseName=? AND PASSWORD=?";
                        PreparedStatement ps = con.prepareStatement(sql);
                        ps.setString(1, username);
                        ps.setString(2, password);
                        ResultSet rs = ps.executeQuery();

                        if (rs.next()) {
                            HttpSession session = request.getSession();
                            session.setAttribute("username", username);
                              session.setAttribute("nomComplet", rs.getString("NomComplet"));       // colonne "Nom"
                                    

                            if (isApi) {
                                // 👉 Mode API
                                response.setContentType("application/json");
                                out.print("{\"status\":\"success\",\"role\":\"medecin\"}");
                            } else {
                                // 👉 Mode Interface (JSP)
                                response.sendRedirect("pageMedecin.jsp");
                            }
                        } else {
                            if (isApi) {
                                response.setContentType("application/json");
                                out.print("{\"status\":\"error\",\"message\":\"Login échoué\"}");
                            } else {
                                out.println("<h3 style='color:red;'>Login échoué! Vérifiez vos identifiants.</h3>");
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        out.println("<h3 style='color:red;'>Erreur connexion BDD!</h3>");
                    }
                }
                break;

                case "Patient": {
                    try (Connection con = getConnection()) {
                        // ✅ Correction: on vérifie Username + Password + Role
                        String sql = "SELECT * FROM patient WHERE Username=? AND Password=? AND Role=?";
                        PreparedStatement ps = con.prepareStatement(sql);
                        ps.setString(1, username);
                        ps.setString(2, password);
                        ps.setString(3, "patient");

                        ResultSet rs = ps.executeQuery();

                        if (rs.next()) {
                            HttpSession session = request.getSession();
                            session.setAttribute("username", username);
                               session.setAttribute("nomComplet", rs.getString("NomComplet"));       // colonne "Nom
                                session.setAttribute("adresse", rs.getString("Adresse"));
                                   session.setAttribute("tel", rs.getString("Tel"));
                            if (isApi) {
                                response.setContentType("application/json");
                                out.print("{\"status\":\"success\",\"role\":\"patient\"}");
                            } else {
                                response.sendRedirect("PagePatient.jsp");
                            }
                        } else {
                            if (isApi) {
                                response.setContentType("application/json");
                                out.print("{\"status\":\"error\",\"message\":\"Login échoué\"}");
                            } else {
                                out.println("<h3 style='color:red;'>Login échoué! Vérifiez vos identifiants.</h3>");
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        out.println("<h3 style='color:red;'>Erreur connexion BDD!</h3>");
                    }
                }
                break;

                default:
                    if (isApi) {
                        response.setContentType("application/json");
                        out.print("{\"status\":\"error\",\"message\":\"Role inconnu\"}");
                    } else {
                        response.sendRedirect("erreur.jsp");
                    }
            }
        }
    }
}
