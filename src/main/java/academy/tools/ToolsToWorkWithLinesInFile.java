package academy.tools;

import academy.statisticutil.InformationFromString;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ToolsToWorkWithLinesInFile {
    private static final Pattern pattern = Pattern.compile(
            "^[\\d.]+ - [^ ]+ \\[(\\d{2}" + "/[A-Za-z]{3}/\\d{4}:\\d{2}:\\d{2}:\\d{2} \\+\\d{4})\\] \"[A-Z]+ ([^\" ]+) "
                    + "([^\" ]+)\" (\\d{3}) (\\d+) \"[^\" ]+\" \"[^\"]+\"$");
    private static Matcher matcher;

    public static boolean checkFormat(String line) {
        matcher = pattern.matcher(line);
        return matcher.matches();
    }

    public static InformationFromString getInformationFromString(String line, String path) {
        return new InformationFromString(
                getIsoDate(matcher.group(1)),
                getWeekDay(matcher.group(1)),
                matcher.group(2),
                matcher.group(3),
                matcher.group(4),
                matcher.group(5),
                path);
    }

    private static String getIsoDate(String dateInLine) {
        DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
        LocalDate date = LocalDate.parse(dateInLine, dft);
        DateTimeFormatter dfs2 = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH);
        return dfs2.format(date);
    }

    private static String getWeekDay(String dateInLine) {
        DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
        LocalDate date = LocalDate.parse(dateInLine, dft);
        String weekDay = date.getDayOfWeek().toString();
        return weekDay.charAt(0) + weekDay.substring(1).toLowerCase();
    }
}
