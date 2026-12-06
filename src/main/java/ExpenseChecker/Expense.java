package ExpenseChecker;

import java.math.BigDecimal;

public class Expense {
    public int id;
    public String date;
    public BigDecimal amount;
    public String payer;
    public int categoryId;

    public Expense(int id, String date, BigDecimal amount, String payer, int categoryId) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.payer = payer;
        this.categoryId = categoryId;
    }
}