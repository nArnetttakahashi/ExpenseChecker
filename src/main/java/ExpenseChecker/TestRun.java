package ExpenseChecker;

import java.math.BigDecimal;
import java.util.List;

public class TestRun {
    public static void main(String[] args) throws Exception {
        GasClient client = new GasClient();
        client.addExpense("2026-12-06", new BigDecimal("1280"), "Nat", 1);

        List<Expense> list = client.listExpenses("2026-12");
        for (Expense e : list) {
            System.out.println(e.date + " " + e.amount + " " + e.payer + " cat" + e.categoryId);
        }

        Settlement.Result r = Settlement.calculate(list);
        System.out.println("Nat合計: " + r.natTotal + " / Dave合計: " + r.satTotal);
        System.out.println(r.payer + "が" + r.amount + "円支払う");
    }
}