package academy.presentationutil;

import academy.statisticutil.RequestsPerDateInfo;
import academy.statisticutil.ResourcesInfo;
import academy.statisticutil.ResponseCodesInfo;
import academy.statisticutil.Statistic;
import academy.statisticutil.UniqueProtocolsInfo;
import java.util.ArrayList;
import java.util.List;

public class PresentByMarkDown implements OutPut {
    @Override
    public String present(Statistic statistic) {
        StringBuilder result = new StringBuilder();

        String fileString = String.join(", ", statistic.getFiles());

        result.append("#### General information\n\n");
        result.append("| Metric | Value |\n");
        result.append("|:---|:---|\n");
        result.append("| files | ").append(fileString).append(" |\n");
        result.append("| totalRequestsCount | ")
                .append(statistic.getTotalRequestsCount())
                .append(" |\n");
        result.append("| average responseSizeInBytes | ")
                .append(statistic.getResponseSizeInBytes().getAverage())
                .append(" |\n");
        result.append("| max responseSizeInBytes | ")
                .append(statistic.getResponseSizeInBytes().getMax())
                .append(" |\n");
        result.append("| p95 responseSizeInBytes | ")
                .append(statistic.getResponseSizeInBytes().getP95())
                .append(" |\n");

        result.append("\n#### resources\n\n");
        result.append("| Resource | Quantity |\n");
        result.append("|:---|:---|\n");
        List<ResourcesInfo> resourcesInfos = statistic.getResources();
        for (ResourcesInfo resourcesInfo : resourcesInfos) {
            result.append("| ")
                    .append(resourcesInfo.getResource())
                    .append(" | ")
                    .append(resourcesInfo.getTotalRequestsCount())
                    .append(" |\n");
        }

        result.append("\n#### responseCodes\n\n");
        result.append("| Code | Quantity |\n");
        result.append("|:---|:---|\n");
        List<ResponseCodesInfo> responseCodesInfos = statistic.getResponseCodes();
        for (ResponseCodesInfo responseCodesInfo : responseCodesInfos) {
            result.append("| ")
                    .append(responseCodesInfo.getCode())
                    .append(" | ")
                    .append(responseCodesInfo.getTotalResponsesCount())
                    .append(" |\n");
        }

        result.append("\n#### requestsPerDate\n\n");
        result.append("| date | weekday | totalRequestsCount | totalRequestsPercentage |\n");
        result.append("|:---|:---|:---|:---|\n");
        List<RequestsPerDateInfo> requestsPerDateInfos = statistic.getRequestsPerDate();
        for (RequestsPerDateInfo requestsPerDateInfo : requestsPerDateInfos) {
            result.append("| ")
                    .append(requestsPerDateInfo.getDate())
                    .append(" | ")
                    .append(requestsPerDateInfo.getWeekday())
                    .append(" | ")
                    .append(requestsPerDateInfo.getTotalRequestsCount())
                    .append(" | ")
                    .append(requestsPerDateInfo.getTotalRequestsPercentage())
                    .append(" |\n");
        }

        result.append("\n#### uniqueProtocols\n\n");
        List<String> uniqueProtocols = new ArrayList<>(statistic.getUniqueProtocols());
        for (String uniqueProtocol : uniqueProtocols) {
            result.append("* ").append(uniqueProtocol).append("\n");
        }

        result.append("\n#### responseCodes\n\n");
        result.append("| Code | Quantity |\n");
        result.append("|:---|:---|\n");
        List<UniqueProtocolsInfo> uniqueProtocolsInfos = statistic.getUniqueProtocolsAndQuantityOfIt();
        for (UniqueProtocolsInfo uniqueProtocolsInfo : uniqueProtocolsInfos) {
            result.append("| ")
                    .append(uniqueProtocolsInfo.getProtocol())
                    .append(" | ")
                    .append(uniqueProtocolsInfo.getTotalUsageCount())
                    .append(" |\n");
        }

        return result.toString();
    }
}
