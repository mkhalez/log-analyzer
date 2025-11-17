package academy.statisticutil;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Statistic {
    private static int MAX_SIZE_OF_WINDOW = 100;
    private int totalRequestsCount = 0;
    private double responseSizeInBytesAverage = 0;
    private int responseSizeInBytesMax = 0;
    private final Deque<Integer> hundredElement = new ArrayDeque<>();
    private double responseSizeInBytesP95 = 0;
    private Map<Integer, Integer> responseCodes = new HashMap<>();
    private Map<String, Integer> resources = new HashMap<>();
    private Map<String, InformationOfDate> requestsPerDate = new HashMap<>();
    private Set<String> uniqueProtocols = new HashSet<>();
    private Set<String> files = new HashSet<>();

    public void analyzeLine(InformationFromString informationFromString) {
        totalRequestsCount++;

        int responseSizeInByte = Integer.parseInt(informationFromString.responseSizeInBytes());

        // average
        responseSizeInBytesAverage = (double)(responseSizeInBytesAverage +
            (responseSizeInByte - responseSizeInBytesAverage) / totalRequestsCount);

        // max
        if(responseSizeInBytesMax < responseSizeInByte) {
            responseSizeInBytesMax = responseSizeInByte;
        }

        if(hundredElement.size() == MAX_SIZE_OF_WINDOW) {
            hundredElement.removeFirst();
            hundredElement.addLast(responseSizeInByte);
        } else {
            hundredElement.addLast(responseSizeInByte);
        }
        // p95
        responseSizeInBytesP95 = calculateP95();

        responseCodes.merge(Integer.parseInt(informationFromString.code()), 1, Integer::sum);

        resources.merge(informationFromString.resource(), 1, Integer::sum);

        String codeOfDate = informationFromString.date();
        if(requestsPerDate.containsKey(codeOfDate)) {
            requestsPerDate.get(codeOfDate).increaseTotalRequestsCount();
        }
        else {
            requestsPerDate.put(codeOfDate, new InformationOfDate(
                informationFromString.weekday(),
                1,
                0));
        }
        recalculationRequestsPerDate();

        uniqueProtocols.add(informationFromString.protocol());

        files.add(informationFromString.path());
    }

    private double calculateP95() {
        ArrayList<Integer> listOfMaxHundredSize = new ArrayList<>(hundredElement);
        listOfMaxHundredSize.sort(Comparator.naturalOrder());
        double result;

        double value = (95.0/100 * (listOfMaxHundredSize.size() - 1));
        if (value == Math.floor(value)) {
            result = listOfMaxHundredSize.get((int)value);
        } else {
            int index = (int)value;
            int nexIndex = index + 1;
            double f = value - index;
            result = listOfMaxHundredSize.get(index) + f *
                (listOfMaxHundredSize.get(nexIndex) - listOfMaxHundredSize.get(index));
        }
        return result;
    }

    private void recalculationRequestsPerDate() {
        for(InformationOfDate information : requestsPerDate.values()) {
            information.setTotalRequestsPercentage(100 * (double)information.getTotalRequestsCount() / totalRequestsCount);
        }

    }
}
