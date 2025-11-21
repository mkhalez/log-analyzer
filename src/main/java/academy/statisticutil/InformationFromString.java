package academy.statisticutil;

public record InformationFromString(
        String date,
        String weekday,
        String resource,
        String protocol,
        String code,
        String responseSizeInBytes,
        String path) {}
