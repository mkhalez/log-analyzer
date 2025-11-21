package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

public class StatsCalculationTest {
    private static final Logger logger = LogManager.getLogger(StatsCalculationTest.class);
    @Test
    @DisplayName("Расчет статистики на основании локального log-файла в json")
    void happyPathTest1() {
        String logFile = "filesToWorkWithTest/StatsCalculationTest/test1.log";
        String resultFile = "filesToWorkWithTest/StatsCalculationTest/result1.json";
        Controller controller = new ControllerImpl(new AppConfig(logFile,
            "json", resultFile, null, null));
        ObjectMapper mapper = new ObjectMapper();

        int state = controller.execute();

        assertEquals(0, state);
        try {
            JsonNode j1 = mapper.readTree(new File(resultFile));
            JsonNode j2 = mapper.readTree(new File("filesToWorkWithTest/StatsCalculationTest/answer1.json"));
            assertEquals(j1, j2);
            deleteFile(resultFile);
        } catch (Exception e) {
           logger.error("fail to compare json");
        }
    }

    @Test
    @DisplayName("Расчет статистики на основании локального txt-файла в markdown")
    void happyPathTest2() {
        String logFile = "filesToWorkWithTest/StatsCalculationTest/test2.txt";
        String resultFile = "filesToWorkWithTest/StatsCalculationTest/result2.md";
        Controller controller = new ControllerImpl(new AppConfig(logFile,
            "markdown", resultFile, null, null));

        int state = controller.execute();

        assertEquals(0, state);
        try {
            String m1 = Files.readString(Path.of(resultFile));
            String m2 = Files.readString(Path.of("filesToWorkWithTest/StatsCalculationTest/answer2.md"));

            assertEquals(m1, m2);

            deleteFile(resultFile);
        } catch (Exception e) {
            logger.error("fail to compare markdown");
        }
    }

    @Test
    @DisplayName("Расчет статистики на основании локального txt-файла с некорректными строками в adoc")
    void happyPathTest3() {
        String logFile = "filesToWorkWithTest/StatsCalculationTest/test3.txt";
        String resultFile = "filesToWorkWithTest/StatsCalculationTest/result3.adoc";
        Controller controller = new ControllerImpl(new AppConfig(logFile,
            "adoc", resultFile, null, null));

        int state = controller.execute();

        assertEquals(0, state);
        try {
            String a1 = Files.readString(Path.of(resultFile));
            String a2 = Files.readString(Path.of("filesToWorkWithTest/StatsCalculationTest/answer3.adoc"));

            assertEquals(a1, a2);

            deleteFile(resultFile);
        } catch (Exception e) {
            logger.error("fail to compare asciidoc");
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
