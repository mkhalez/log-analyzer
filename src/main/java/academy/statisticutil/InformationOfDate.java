package academy.statisticutil;

public class InformationOfDate {
    private String weekday;
    private int totalRequestsCount = 0;
    private double totalRequestsPercentage;

    public InformationOfDate(String weekday, int totalRequestsCount, double totalRequestsPercentage) {
        this.weekday = weekday;
        this.totalRequestsCount = totalRequestsCount;
        this.totalRequestsPercentage = totalRequestsPercentage;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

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
        return totalRequestsPercentage;
    }
}
