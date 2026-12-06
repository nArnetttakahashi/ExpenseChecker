package ExpenseChecker;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ExpenseChecker.GasClient.CategoryMaster;

@WebServlet("/main")
public class MainServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            res.sendRedirect("login");
            return;
        }

        String username = (String) session.getAttribute("username");
        String month = LocalDate.now().toString().substring(0, 7); // "2026-12"

        List<Expense> history;
        try {
            history = new GasClient().listExpenses(month);
        } catch (InterruptedException e) {
            throw new ServletException(e);
        }
        Collections.reverse(history); // 新しい順に

        res.setContentType("text/html; charset=UTF-8");
        PrintWriter out = res.getWriter();

        out.println("<html><body>");
        out.println("<h1>ようこそ " + username + " さん</h1>");
        out.println("<p>" + LocalDate.now() + "</p>");

        out.println("<form method='post' action='add'>");
        out.println("値段: <input type='number' name='amount' step='1'><br>");
        out.println("カテゴリー: <select name='categoryId'>");
        out.println("<option value='1'>スーパー</option>");
        out.println("<option value='2'>外食</option>");
        out.println("<option value='3'>その他</option>");
        out.println("</select><br>");
        out.println("<button type='submit'>登録</button>");
        out.println("</form>");

        out.println("<form method='post' action='close'>");
        out.println("<button type='submit'>今月の集計を締める</button>");
        out.println("</form>");

//        out.println("<p><a href='summary'>月別の集計を見る</a></p>");

        out.println("<form method='post' action='logout'>");
        out.println("<button type='submit'>ログアウト</button>");
        out.println("</form>");

        out.println("<h2>入力履歴(" + month + ")</h2>");
        out.println("<table border='1'>");
        out.println("<tr><th>日付</th><th>値段</th><th>カテゴリ</th><th>ユーザ</th></tr>");
        for (Expense e : history) {
            out.println("<tr>");
            out.println("<td>" + e.date + "</td>");
            out.println("<td>" + e.amount + "円</td>");
            out.println("<td>" + CategoryMaster.nameOf(e.categoryId) + "</td>");
            out.println("<td>" + e.payer + "</td>");
            out.println("</tr>");
        }
        out.println("</table>");

        out.println("</body></html>");
    }

}