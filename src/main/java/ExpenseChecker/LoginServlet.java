package ExpenseChecker;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (("なつみ".equals(username) || "さとし".equals(username)) && "password".equals(password)) {
            HttpSession session = req.getSession(true);
            session.setAttribute("username", username);
            res.sendRedirect("main");
        } else {
            req.setAttribute("error", "名前またはパスワードが違います");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
        }
    }
}