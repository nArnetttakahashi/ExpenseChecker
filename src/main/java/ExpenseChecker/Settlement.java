package ExpenseChecker;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class Settlement {

    public static class Result {
        public BigDecimal natTotal;
        public BigDecimal satTotal;
        public String payer;      // 不足分を払う人
        public BigDecimal amount; // 不足分の金額

        public Result(BigDecimal natTotal, BigDecimal satTotal, String payer, BigDecimal amount) {
            this.natTotal = natTotal;
            this.satTotal = satTotal;
            this.payer = payer;
            this.amount = amount;
        }
    }

    public static Result calculate(List<Expense> expenses) {
        BigDecimal natTotal = BigDecimal.ZERO;
        BigDecimal satTotal = BigDecimal.ZERO;

        for (Expense e : expenses) {
            if ("なつみ".equals(e.payer)) {
                natTotal = natTotal.add(e.amount);
            } else if ("さとし".equals(e.payer)) {
                satTotal = satTotal.add(e.amount);
            }
        }

        BigDecimal diff = natTotal.subtract(satTotal).abs();
        BigDecimal shortage = diff.divide(BigDecimal.valueOf(2), 0, RoundingMode.HALF_UP);
        String payer = natTotal.compareTo(satTotal) < 0 ? "なつみ" : "さとし";

        return new Result(natTotal, satTotal, payer, shortage);
    }
}