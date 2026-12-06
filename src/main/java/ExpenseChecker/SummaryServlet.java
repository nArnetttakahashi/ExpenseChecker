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

@WebServlet("/summary")
public class SummaryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            res.sendRedirect("login");
            return;
        }

        GasClient client = new GasClient();
        List<String> months;
        try {
            months = client.listMonths();
        } catch (InterruptedException e) {
            throw new ServletException(e);
        }

        // パラメータで月の指定がなければ今月を使う
        String month = req.getParameter("month");
        if (month == null || month.isEmpty()) {
            month = LocalDate.now().toString().substring(0, 7);
        }

        List<Expense> list;
        try {
            list = client.listExpenses(month);
        } catch (InterruptedException e) {
            throw new ServletException(e);
        }
        Settlement.Result r = Settlement.calculate(list);

        res.setContentType("text/html; charset=UTF-8");
        PrintWriter out = res.getWriter();
        out.println("<html><body>");
        out.println("<h1>月別の集計</h1>");

        out.println("<form method='get' action='summary'>");
        out.println("<select name='month' onchange='this.form.submit()'>");
        for (String m : months) {
            String selected = m.equals(month) ? " selected" : "";
            out.println("<option value='" + m + "'" + selected + ">" + m + "</option>");
        }
        out.println("</select>");
        out.println("</form>");

        out.println("<h2>" + month + "</h2>");
        out.println("<p>なつみ合計: " + r.natTotal + "円</p>");
        out.println("<p>さとし合計: " + r.satTotal + "円</p>");
        out.println("<p>" + r.payer + " が " + r.amount + " 円支払ってください</p>");

        out.println("<a href='main'>メインページに戻る</a>");
        out.println("</body></html>");
    }
}