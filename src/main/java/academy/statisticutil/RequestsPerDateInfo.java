package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"date", "weekday", "totalRequestsCount",
"totalRequestsPercentage"})
public class RequestsPerDateInfo {
    private String date;
    private String weekday;
    private int totalRequestsCount = 0;
    private double totalRequestsPercentage;

    public RequestsPerDateInfo(String date, String weekday, int totalRequestsCount, double totalRequestsPercentage) {
        this.date = date;
        this.weekday = weekday;
        this.totalRequestsCount = totalRequestsCount;
        this.totalRequestsPercentage = totalRequestsPercentage;
    }

    public RequestsPerDateInfo() {}

    public void increaseTotalRequestsCount() {
        totalRequestsCount++;
    }

    public void setTotalRequestsPercentage(double totalRequestsPercentage) {
        this.totalRequestsPercentage = totalRequestsPercentage;
    }

    public String getWeekday() {
        return weekday;
    }

    public int getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public String getTotalRequestsPercentage() {
        return String.format("%.2f", totalRequestsPercentage);
    }

    public String getDate() {
        return date;
    }
}
