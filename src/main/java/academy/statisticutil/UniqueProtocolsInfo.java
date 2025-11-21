package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UniqueProtocolsInfo)) return false;
        UniqueProtocolsInfo that = (UniqueProtocolsInfo) o;
        return totalUsageCount == that.totalUsageCount &&
            Objects.equals(protocol, that.protocol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(protocol, totalUsageCount);
    }
}
