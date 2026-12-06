package ExpenseChecker;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GasClient {

    // デプロイしたウェブアプリのURLに置き換える
    private static final String GAS_URL = "https://script.google.com/macros/s/AKfycbwrAAaKIzChf-8OHF-W_wF_k_Yhn0UODI9qGbU2WY3_EBbJxJqxcAjFdUxlPMmRn8R3/exec";

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL) // GASの302対策
            .build();

    // 支出を1件追加する
    public boolean addExpense(String date, BigDecimal amount, String payer, int categoryId) throws IOException, InterruptedException {
        String json = String.format(
            "{\"action\":\"add\",\"date\":\"%s\",\"amount\":%s,\"payer\":\"%s\",\"categoryId\":%d}",
            date, amount.toPlainString(), payer, categoryId
        );
        String res = post(json);
        return res.contains("\"ok\":true");
    }

    // 指定した月(例: "2026-12")の支出一覧を取得する
    public List<Expense> listExpenses(String month) throws IOException, InterruptedException {
        String json = String.format("{\"action\":\"list\",\"month\":\"%s\"}", month);
        String res = post(json);
        System.out.println("GASからの生データ: " + res); // 追加
        return parseExpenses(res);
    }

    private String post(String json) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GAS_URL))
                .header("Content-Type", "text/plain")
                .POST(BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
        return response.body();
    }

    // 簡易JSONパース(正規表現)。本番ではGsonの利用を推奨
    private List<Expense> parseExpenses(String json) {
        List<Expense> list = new ArrayList<>();
        Pattern p = Pattern.compile(
            "\\{\"id\":(\\d+),\"date\":\"([^\"]+)\",\"amount\":([\\d.]+),\"payer\":\"([^\"]+)\",\"categoryId\":(\\d+)\\}"
        );
        Matcher m = p.matcher(json);
        while (m.find()) {
            list.add(new Expense(
                Integer.parseInt(m.group(1)),
                m.group(2),
                new BigDecimal(m.group(3)),
                m.group(4),
                Integer.parseInt(m.group(5))
            ));
        }
        return list;
    }
    
    public class CategoryMaster {
        private static final Map<Integer, String> NAMES = Map.of(
            1, "スーパー",
            2, "外食",
            3, "その他"
        );

        public static String nameOf(int categoryId) {
            return NAMES.getOrDefault(categoryId, "不明");
        }
    }
    
 /// 記録が存在する月の一覧を取得する
    public List<String> listMonths() throws IOException, InterruptedException {
        String json = "{\"action\":\"months\"}";
        String res = post(json);
        List<String> months = new ArrayList<>();
        Pattern p = Pattern.compile("\"(\\d{4}-\\d{2})\"");
        Matcher m = p.matcher(res);
        while (m.find()) {
            months.add(m.group(1));
        }
        return months;
    }
}