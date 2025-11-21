package academy.presentationutil;

import academy.statisticutil.Statistic;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.StringWriter;

public class PresentByJSON implements OutPut {
    @Override
    public String present(Statistic statistic) {
        StringWriter writer = new StringWriter();
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(writer, statistic);
            return writer.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
