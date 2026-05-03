package spring.ai.example.spring_ai_demo.tools.stock.api;

import java.util.List;

public class StockData {

    private List<DailyStockData> values;

    public List<DailyStockData> getValues() {
        return values;
    }

    public void setValues(List<DailyStockData> values) {
        this.values = values;
    }
}
