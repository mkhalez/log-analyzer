package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import academy.Controller;
import academy.ControllerImpl;
import academy.tools.AppConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class StatsReportTest {
    private static final Logger logger = LogManager.getLogger(StatsReportTest.class);
    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() {
        String logFile = "filesToWorkWithTest/StatsReportTest/test1.log";
        String resultFile = "filesToWorkWithTest/StatsReportTest/result1.json";
        Controller controller = new ControllerImpl(new AppConfig(logFile,
            "json", resultFile, null, null));
        ObjectMapper mapper = new ObjectMapper();

        int state = controller.execute();

        assertEquals(0, state);
        try {
            assertTrue(Files.exists(Path.of(resultFile)));
            deleteFile(resultFile);
        } catch (Exception e) {
            logger.error("fail to delete json");
        }
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() {
        String logFile = "filesToWorkWithTest/StatsReportTest/test2.txt";
        String resultFile = "filesToWorkWithTest/StatsReportTest/result2.md";
        Controller controller = new ControllerImpl(new AppConfig(logFile,
            "markdown", resultFile, null, null));

        int state = controller.execute();

        assertEquals(0, state);
        try {
            assertTrue(Files.exists(Path.of(resultFile)));
            deleteFile(resultFile);
        } catch (Exception e) {
            logger.error("fail to delete markdown");
        }
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() {
        String logFile = "filesToWorkWithTest/StatsReportTest/test3.txt";
        String resultFile = "filesToWorkWithTest/StatsReportTest/result3.adoc";
        Controller controller = new ControllerImpl(new AppConfig(logFile,
            "adoc", resultFile, null, null));

        int state = controller.execute();

        assertEquals(0, state);
        try {
            assertTrue(Files.exists(Path.of(resultFile)));
            deleteFile(resultFile);
        } catch (Exception e) {
            logger.error("fail to delete asciidoc");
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
