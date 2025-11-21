package academy.statisticutil;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@JsonPropertyOrder({
    "files",
    "totalRequestsCount",
    "responseSizeInBytes",
    "resources",
    "responseCodes",
    "requestsPerDate",
    "uniqueProtocols",
    "uniqueProtocolsAndQuantityOfIt"
})
public class Statistic {
    private final Set<String> files = new HashSet<>();
    private int totalRequestsCount = 0;
    private ResponseSizeInBytes responseSizeInBytes = new ResponseSizeInBytes();

    private List<ResourcesInfo> resources;
    private final Map<String, ResourcesInfo> mapResources = new HashMap<>();

    public List<ResourcesInfo> getResources() {
        resources = new ArrayList<>(mapResources.values());
        resources.sort(Collections.reverseOrder());

        return resources.subList(0, Math.min(resources.size(), 10));
    }

    private List<ResponseCodesInfo> responseCodes;
    private final Map<Integer, ResponseCodesInfo> mapResponseCodes = new HashMap<>();

    public List<ResponseCodesInfo> getResponseCodes() {
        responseCodes = new ArrayList<>(mapResponseCodes.values());
        return responseCodes;
    }

    private final Map<String, RequestsPerDateInfo> mapRequestsPerDate = new HashMap<>();
    private List<RequestsPerDateInfo> requestsPerDate;

    public List<RequestsPerDateInfo> getRequestsPerDate() {
        requestsPerDate = new ArrayList<>(mapRequestsPerDate.values());
        recalculationRequestsPerDate(requestsPerDate);
        return requestsPerDate;
    }

    private final Deque<Integer> hundredElement = new ArrayDeque<>();

    private final Map<String, UniqueProtocolsInfo> mapUniqueProtocols = new HashMap<>();
    private List<String> uniqueProtocols;
    private List<UniqueProtocolsInfo> uniqueProtocolsAndQuantityOfIt;

    public List<String> getUniqueProtocols() {
        uniqueProtocols = new ArrayList<>(mapUniqueProtocols.keySet());
        return uniqueProtocols;
    }

    public List<UniqueProtocolsInfo> getUniqueProtocolsAndQuantityOfIt() {
        uniqueProtocolsAndQuantityOfIt = new ArrayList<>(mapUniqueProtocols.values());
        return uniqueProtocolsAndQuantityOfIt;
    }

    private LocalDate from = null;
    private LocalDate to = null;

    public Statistic() {}

    public void analyzeLine(InformationFromString informationFromString) {
        String codeOfDate = informationFromString.date();
        LocalDate dateOfLog = LocalDate.parse(codeOfDate);

        if (from != null && dateOfLog.isBefore(from) || to != null && dateOfLog.isAfter(to)) {
            return;
        }

        totalRequestsCount++;

        int responseSizeInByte = Integer.parseInt(informationFromString.responseSizeInBytes());

        double currentAverage = responseSizeInBytes.getAverage();
        currentAverage = (double) (currentAverage + (responseSizeInByte - currentAverage) / totalRequestsCount);
        responseSizeInBytes.setAverage(currentAverage);

        int currentMax = responseSizeInBytes.getIntMax();
        if (currentMax < responseSizeInByte) {
            responseSizeInBytes.setMax(responseSizeInByte);
        }

        int MAX_SIZE_OF_WINDOW = 300;

        if (hundredElement.size() == MAX_SIZE_OF_WINDOW) {
            hundredElement.removeFirst();
            hundredElement.addLast(responseSizeInByte);
        } else {
            hundredElement.addLast(responseSizeInByte);
        }

        String currentNameOfResource = informationFromString.resource();
        ResourcesInfo currentResource = mapResources.get(currentNameOfResource);
        if (currentResource == null) {
            mapResources.put(currentNameOfResource, new ResourcesInfo(currentNameOfResource, 1));
        } else {
            currentResource.increaseTotalRequestsCount();
        }

        int currentResponseCode = Integer.parseInt(informationFromString.code());
        ResponseCodesInfo currentCode = mapResponseCodes.get(currentResponseCode);
        if (currentCode == null) {
            mapResponseCodes.put(currentResponseCode, new ResponseCodesInfo(currentResponseCode, 1));
        } else {
            currentCode.increaseTotalResponsesCount();
        }

        String currentDate = informationFromString.date();
        RequestsPerDateInfo currentRequestsPerDate = mapRequestsPerDate.get(currentDate);
        if (currentRequestsPerDate == null) {
            mapRequestsPerDate.put(
                    currentDate, new RequestsPerDateInfo(currentDate, informationFromString.weekday(), 1, 0));
        } else {
            currentRequestsPerDate.increaseTotalRequestsCount();
        }

        String currentNameOfProtocol = informationFromString.protocol();
        ;
        UniqueProtocolsInfo currentProtocol = mapUniqueProtocols.get(currentNameOfProtocol);
        if (currentProtocol == null) {
            mapUniqueProtocols.put(currentNameOfProtocol, new UniqueProtocolsInfo(currentNameOfProtocol, 1));
        } else {
            currentProtocol.increaseTotalUsageCount();
        }

        files.add(informationFromString.path());
    }

    private double calculateP95() {
        if (hundredElement.isEmpty()) return 0;
        ArrayList<Integer> listOfMaxHundredSize = new ArrayList<>(hundredElement);
        listOfMaxHundredSize.sort(Comparator.naturalOrder());
        double result;

        double eps = 1e-9;
        double value = (95.0 / 100 * (listOfMaxHundredSize.size() - 1));
        if (Math.abs(value - Math.floor(value)) < eps) {
            result = listOfMaxHundredSize.get((int) value);
        } else {
            int index = (int) value;
            int nexIndex = index + 1;
            double f = value - index;
            result = listOfMaxHundredSize.get(index)
                    + f * (listOfMaxHundredSize.get(nexIndex) - listOfMaxHundredSize.get(index));
        }
        return result;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public Set<String> getFiles() {
        List<String> filesToReturn = new ArrayList<>(files);
        return filesToReturn.stream().map(Statistic::getFileName).collect(Collectors.toSet());
    }

    public int getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public ResponseSizeInBytes getResponseSizeInBytes() {
        // p95
        responseSizeInBytes.setP95(calculateP95());
        return responseSizeInBytes;
    }

    private void recalculationRequestsPerDate(List<RequestsPerDateInfo> getRequestsPerDate) {
        for (var date : getRequestsPerDate) {
            date.setTotalRequestsPercentage(100 * (double) date.getTotalRequestsCount() / totalRequestsCount);
        }
    }

    private static String getFileName(String fullFileName) {
        int lastSeparatorIndex = fullFileName.lastIndexOf("/");
        if (lastSeparatorIndex == -1) {
            return fullFileName;
        }

        return fullFileName.substring(lastSeparatorIndex + 1);
    }
}
