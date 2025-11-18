package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.util.Objects;

@JsonPropertyOrder({"resource", "totalRequestsCount"})
public class ResourcesInfo {
    private String resource;
    private int totalRequestsCount = 0;

    public ResourcesInfo() {}

    public ResourcesInfo(String resource, int totalRequestsCount) {
        this.resource = resource;
        this.totalRequestsCount = totalRequestsCount;
    }

    public String getResource() {
        return resource;
    }


    public int getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public void increaseTotalRequestsCount() {
        totalRequestsCount++;
    }
}
