package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"code", "totalResponsesCount"})
public class ResponseCodesInfo {
    private int code;
    private int totalResponsesCount;

    public ResponseCodesInfo() {
    }

    public ResponseCodesInfo(int code, int totalResponsesCount) {
        this.code = code;
        this.totalResponsesCount = totalResponsesCount;
    }

    public int getCode() {
        return code;
    }

    public int getTotalResponsesCount() {
        return totalResponsesCount;
    }

    public void increaseTotalResponsesCount() {
        totalResponsesCount++;
    }
}
