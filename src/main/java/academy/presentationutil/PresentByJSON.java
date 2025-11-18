package academy.presentationutil;

import academy.statisticutil.Statistic;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.StringWriter;

public class PresentByJSON implements OutPut{
    @Override
    public void present(Statistic statistic) {
        StringWriter writer = new StringWriter();
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(writer, statistic);
            System.out.println(writer.toString());
        } catch (Exception e) {
            System.out.println("problems to convert to json");
        }

    }
}
