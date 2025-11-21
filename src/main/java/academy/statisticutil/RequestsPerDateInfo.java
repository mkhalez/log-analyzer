package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.Objects;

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

    public double getTotalRequestsPercentage() {
        return Math.round(totalRequestsPercentage * 100.0) / 100.0;
    }

    public String getDate() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RequestsPerDateInfo that)) return false;
        return totalRequestsCount == that.totalRequestsCount &&
            Double.compare(that.getTotalRequestsPercentage(), getTotalRequestsPercentage()) == 0 &&
            Objects.equals(date, that.date) &&
            Objects.equals(weekday, that.weekday);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, weekday, totalRequestsCount, getTotalRequestsPercentage());
    }
}
