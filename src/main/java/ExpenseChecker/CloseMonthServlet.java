package ExpenseChecker;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/close")
public class CloseMonthServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            res.sendRedirect("login");
            return;
        }

        String month = LocalDate.now().toString().substring(0, 7); // "2026-12"
        List<Expense> list;
        try {
            list = new GasClient().listExpenses(month);
        } catch (InterruptedException e) {
            throw new ServletException(e);
        }

        Settlement.Result r = Settlement.calculate(list);

        res.setContentType("text/html; charset=UTF-8");
        PrintWriter out = res.getWriter();
        out.println("<html><body>");
        out.println("<h1>" + month + " の集計</h1>");
        out.println("<p>なつみ合計: " + r.natTotal + "円</p>");
        out.println("<p>さとし合計: " + r.satTotal + "円</p>");
        out.println("<p>" + r.payer + " が " + r.amount + " 円支払ってください</p>");
        out.println("<a href='main'>戻る</a>");
        out.println("</body></html>");
    }
}