package academy.presentationutil;

import academy.statisticutil.RequestsPerDateInfo;
import academy.statisticutil.ResourcesInfo;
import academy.statisticutil.ResponseCodesInfo;
import academy.statisticutil.Statistic;
import academy.statisticutil.UniqueProtocolsInfo;
import java.util.ArrayList;
import java.util.List;

public class PresentByAdoc implements OutPut {
    @Override
    public String present(Statistic statistic) {
        StringBuilder result = new StringBuilder();

        String fileString = String.join(", ", statistic.getFiles());

        result.append("== General information\n");
        result.append("[options=\"header\", cols = \"l, r\"]\n");
        result.append("|===\n");
        result.append("|Metric |Value\n");
        result.append("\n");
        result.append("|files |").append(fileString).append("\n");
        result.append("|totalRequestsCount |")
                .append((statistic.getTotalRequestsCount()))
                .append("\n");
        result.append("|average responseSizeInBytes |")
                .append(statistic.getResponseSizeInBytes().getAverage())
                .append("\n");
        result.append("|max responseSizeInBytes |")
                .append(statistic.getResponseSizeInBytes().getMax())
                .append("\n");
        result.append("|p95 responseSizeInBytes |")
                .append(statistic.getResponseSizeInBytes().getP95())
                .append("\n");
        result.append("|===\n");

        result.append("\n== resources\n\n");
        result.append("[options=\"header\", cols = \"l, r\"]\n");
        result.append("|===\n");
        result.append("|Resource |Quantity\n");
        result.append("\n");
        List<ResourcesInfo> resourcesInfos = statistic.getResources();
        for (ResourcesInfo resourcesInfo : resourcesInfos) {
            result.append("|")
                    .append(resourcesInfo.getResource())
                    .append(" |")
                    .append(resourcesInfo.getTotalRequestsCount())
                    .append("\n");
        }
        result.append("|===\n");

        result.append("\n== responseCodes\n\n");
        result.append("[options=\"header\", cols = \"l, r\"]\n");
        result.append("|===\n");
        result.append("|Code |Quantity\n");
        result.append("\n");
        List<ResponseCodesInfo> responseCodesInfos = statistic.getResponseCodes();
        for (int i = 0; i < responseCodesInfos.size(); i++) {
            result.append("|")
                    .append(responseCodesInfos.get(i).getCode())
                    .append(" |")
                    .append(responseCodesInfos.get(i).getTotalResponsesCount())
                    .append("\n");
        }
        result.append("|===\n");

        result.append("\n== requestsPerDate\n\n");
        result.append("[options=\"header\", cols = \"l, a, a, r\"]\n");
        result.append("|===\n");
        result.append("|date |weekday |totalRequestsCount |totalRequestsPercentage\n");
        result.append("\n");
        List<RequestsPerDateInfo> requestsPerDateInfos = statistic.getRequestsPerDate();
        for (int i = 0; i < requestsPerDateInfos.size(); i++) {
            result.append("|")
                    .append(requestsPerDateInfos.get(i).getDate())
                    .append(" |")
                    .append(requestsPerDateInfos.get(i).getWeekday())
                    .append(" |")
                    .append(requestsPerDateInfos.get(i).getTotalRequestsCount())
                    .append(" |")
                    .append(requestsPerDateInfos.get(i).getTotalRequestsPercentage())
                    .append("\n");
        }
        result.append("|===\n");

        result.append("\n== uniqueProtocols\n\n");
        List<String> uniqueProtocols = new ArrayList<>(statistic.getUniqueProtocols());
        for (String uniqueProtocol : uniqueProtocols) {
            result.append("* ").append(uniqueProtocol).append("\n");
        }

        result.append("\n== uniqueProtocolsAndQuantityOfIt\n\n");
        result.append("[options=\"header\", cols = \"l, r\"]\n");
        result.append("|===\n");
        result.append("|Protocol |Quantity\n");
        result.append("\n");
        List<UniqueProtocolsInfo> uniqueProtocolsInfos = statistic.getUniqueProtocolsAndQuantityOfIt();
        for (int i = 0; i < uniqueProtocolsInfos.size(); i++) {
            result.append("|")
                    .append(uniqueProtocolsInfos.get(i).getProtocol())
                    .append(" |")
                    .append(uniqueProtocolsInfos.get(i).getTotalUsageCount())
                    .append("\n");
        }
        result.append("|===\n");

        return result.toString();
    }
}
