package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import academy.Controller;
import academy.ControllerImpl;
import academy.statisticutil.RequestsPerDateInfo;
import academy.statisticutil.Statistic;
import academy.tools.AppConfig;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LogFileParsingTest {

    private static final Logger logger = LogManager.getLogger(LogFileParsingTest.class);
    private final String resultFile = "filesToWorkWithTest/LogFileParsingTest/result.json";

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() {
        Controller controller = new ControllerImpl(
                new AppConfig("filesToWorkWithTest/LogFileParsingTest/test1.txt", "json", resultFile, null, null));

        int state = controller.execute();
        assertEquals(0, state);

        deleteFile();
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() {
        Controller controller = new ControllerImpl(new AppConfig(
                "https://raw.githubusercontent.com/elastic/examples"
                        + "/master/Common%20Data%20Formats/nginx_logs/nginx_logs",
                "json", resultFile, null, null));

        int state = controller.execute();

        assertEquals(0, state);
        deleteFile();
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/LogFileParsingTest/localFileProcessingAndFilteringTest.txt",
                "json",
                resultFile,
                "2015-05-21",
                "2015-05-25"));

        int state = controller.execute();
        try {
            Field field = ControllerImpl.class.getDeclaredField("statistic");
            field.setAccessible(true);
            Statistic statistic = (Statistic) field.get(controller);

            assertEquals(0, state);
            assertEquals(3, statistic.getRequestsPerDate().size());
            List<RequestsPerDateInfo> dateInfos = statistic.getRequestsPerDate();
            for (var date : dateInfos) {
                assertTrue(List.of("2015-05-21", "2015-05-23", "2015-05-25").contains(date.getDate()));
            }

            deleteFile();
        } catch (Exception e) {
            logger.error("fail try to get statistic");
            fail();
        }
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/LogFileParsingTest/localFileProcessingAndFilteringTest.txt",
                "json",
                resultFile,
                null,
                null));

        int state = controller.execute();
        try {
            Field field = ControllerImpl.class.getDeclaredField("statistic");
            field.setAccessible(true);
            Statistic statistic = (Statistic) field.get(controller);
            deleteFile();

            assertEquals(0, state);
            assertEquals(7, statistic.getRequestsPerDate().size());

        } catch (Exception e) {
            logger.error("fail try to get statistic");
            fail();
        }
    }

    private void deleteFile() {
        try {
            Files.delete(Path.of("filesToWorkWithTest/LogFileParsingTest/result.json"));
        } catch (Exception e) {
            logger.error("file is not exist");
            fail();
        }
    }
}
