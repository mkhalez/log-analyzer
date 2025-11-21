package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.jetbrains.annotations.NotNull;
import java.util.Objects;

@JsonPropertyOrder({"resource", "totalRequestsCount"})
public class ResourcesInfo implements Comparable<ResourcesInfo> {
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

    @Override
    public int compareTo(@NotNull ResourcesInfo other) {
        return Integer.compare(this.totalRequestsCount, other.getTotalRequestsCount());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ResourcesInfo that = (ResourcesInfo) o;
        return totalRequestsCount == that.totalRequestsCount &&
            Objects.equals(resource, that.resource);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resource, totalRequestsCount);
    }

}
