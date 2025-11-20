package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"protocol", "totalUsageCount"})
public class UniqueProtocolsInfo {
    private String protocol;
    private int totalUsageCount;

    public UniqueProtocolsInfo() {}

    public UniqueProtocolsInfo(String protocol, int totalUsageCount) {
        this.protocol = protocol;
        this.totalUsageCount = totalUsageCount;
    }

    public String getProtocol() {
        return protocol;
    }

    public int getTotalUsageCount() {
        return totalUsageCount;
    }

    public void increaseTotalUsageCount() {
        totalUsageCount++;
    }
}
