package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"average", "max", "p95"})
public class ResponseSizeInBytes {
    private double average = 0;
    private int max = 0;
    private double p95 = 0;

    public ResponseSizeInBytes() {}

    public double getAverage() {
        return Math.round(average * 100.0) / 100.0;
    }

    public void setAverage(double average) {
        this.average = average;
    }
    @JsonIgnore
    public int getIntMax() {
        return max;
    }

    public double getMax() {
        return Math.round(max * 100.0) / 100.0;
    }

    public void setMax(int max) {
        this.max = max;
    }

    public double getP95() {
        return Math.round(p95 * 100.0) / 100.0;
    }

    public void setP95(double p95) {
        this.p95 = p95;
    }
}
