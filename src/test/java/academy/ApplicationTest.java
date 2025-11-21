package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import academy.acceptance.StatsReportTest;
import academy.statisticutil.RequestsPerDateInfo;
import academy.statisticutil.ResourcesInfo;
import academy.statisticutil.Statistic;
import academy.statisticutil.UniqueProtocolsInfo;
import academy.tools.AppConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ApplicationTest {
    private static final Logger logger = LogManager.getLogger(ApplicationTest.class);
    @Test
    @DisplayName("Базовая проверка работоспособности программы")
    void happyPathTest() {
        String logFile = "filesToWorkWithTest/ApplicationTest/test1.txt";
        String resultFile = "filesToWorkWithTest/ApplicationTest/result1.json";
        Controller controller = new ControllerImpl(new AppConfig(logFile,
            "json",resultFile, null, null));

        int state = controller.execute();
        try {
            Field field = ControllerImpl.class.getDeclaredField("statistic");
            field.setAccessible(true);
            Statistic statistic = (Statistic) field.get(controller);

            assertEquals(0, state);
            assertEquals(new HashSet<>(List.of("test1.txt")), statistic.getFiles());
            assertEquals(380.0, statistic.getResponseSizeInBytes().getAverage());
            assertEquals(500.0, statistic.getResponseSizeInBytes().getMax());
            assertEquals(476.15, statistic.getResponseSizeInBytes().getP95());
            assertEquals(List.of(new ResourcesInfo("/downloads/product_1", 3),
                new ResourcesInfo("/downloads/product_2", 1)), statistic.getResources());
            assertEquals(List.of(new RequestsPerDateInfo("2014-02-17", "Monday", 4, 100.0)), statistic.getRequestsPerDate());
            assertEquals(List.of("HTTP/1.1", "HTTP/2.1", "HTTP/1.3"), statistic.getUniqueProtocols());
            assertEquals(List.of(
                new UniqueProtocolsInfo("HTTP/1.1", 2),
                new UniqueProtocolsInfo("HTTP/2.1", 1),
                new UniqueProtocolsInfo("HTTP/1.3", 1)),
                statistic.getUniqueProtocolsAndQuantityOfIt());
            deleteFile(resultFile);
        } catch (Exception e) {
            logger.error("fail try to get statistic");
            fail();
        }
    }

    private void deleteFile(String file) {
        try{
            Files.delete(Path.of(file));
        } catch (Exception e) {
            logger.error("file is not exist");
            fail();
        }
    }
}
