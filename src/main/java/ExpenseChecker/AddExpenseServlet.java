package ExpenseChecker;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add")
public class AddExpenseServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            res.sendRedirect("login");
            return;
        }
        String payer = (String) session.getAttribute("username");

        BigDecimal amount = new BigDecimal(req.getParameter("amount"));
        int categoryId = Integer.parseInt(req.getParameter("categoryId"));
        String date = LocalDate.now().toString(); // yyyy-MM-dd

        try {
            new GasClient().addExpense(date, amount, payer, categoryId);
        } catch (InterruptedException e) {
            throw new ServletException(e);
        }

        res.sendRedirect("main");
    }
}