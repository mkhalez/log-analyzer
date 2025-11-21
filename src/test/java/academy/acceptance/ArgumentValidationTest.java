package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.Application;
import academy.Controller;
import academy.ControllerImpl;
import academy.tools.AppConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;
import picocli.CommandLine.MissingParameterException;

public class ArgumentValidationTest {

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/ArgumentValidationTest/djfwfhh.txt",
                "json",
                "filesToWorkWithTest/ArgumentValidationTest/result1.json",
                null,
                null));

        int state = controller.execute();

        assertEquals(2, state);
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {
        Controller controller = new ControllerImpl(new AppConfig(
                "https://raw.githubusercontent.com/mkhalez/for-hw-3-files/master/tesdfdsft.txt",
                "json",
                "filesToWorkWithTest/ArgumentValidationTest/result2.json",
                null,
                null));

        int state = controller.execute();

        assertEquals(2, state);
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/ArgumentValidationTest/test2.txt",
                extension,
                "filesToWorkWithTest/ArgumentValidationTest/result3." + extension,
                null,
                null));

        int state = controller.execute();

        assertEquals(2, state);
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String from) {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/ArgumentValidationTest/test2.txt",
                "json",
                "filesToWorkWithTest/ArgumentValidationTest/result4.json",
                from,
                null));

        int state = controller.execute();

        assertEquals(2, state);
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/ArgumentValidationTest/test2.txt",
                format,
                "filesToWorkWithTest/ArgumentValidationTest/result5.json",
                null,
                null));

        int state = controller.execute();

        assertEquals(2, state);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некорректным расширением")
    void test6(String format, String output) {
        Controller controller = new ControllerImpl(
                new AppConfig("filesToWorkWithTest/ArgumentValidationTest/test2.txt", format, output, null, null));

        int state = controller.execute();

        assertEquals(2, state);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/ArgumentValidationTest/test2.txt",
                "markdown",
                "filesToWorkWithTest/ArgumentValidationTest/result7.md",
                null,
                null));

        int state = controller.execute();

        assertEquals(2, state);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String missingArgument) {
        List<String> args = new ArrayList<>();

        if (!missingArgument.equals("--path") && !missingArgument.equals("-p")) {
            args.add("--path");
            args.add("access.log");
        }

        if (!missingArgument.equals("--format") && !missingArgument.equals("-f")) {
            args.add("--format");
            args.add("markdown");
        }

        if (!missingArgument.equals("--output") && !missingArgument.equals("-o")) {
            args.add("--output");
            args.add("result.md");
        }

        CommandLine cmd = new CommandLine(new Application());

        String[] result = args.toArray(new String[0]);

        assertThrows(MissingParameterException.class, () -> {
            cmd.parseArgs(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) {
        CommandLine cmd = new CommandLine(new Application());

        String[] args = {"--path", "log.txt", "--format", "json", "--output", "out.json", argument};

        assertThrows(CommandLine.UnmatchedArgumentException.class, () -> {
            cmd.parseArgs(args);
        });
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() {
        Controller controller = new ControllerImpl(new AppConfig(
                "filesToWorkWithTest/ArgumentValidationTest/test2.txt",
                "json",
                "/home/mkh-alez/Music/result.json",
                "1991-05-18",
                "1990-05-18)"));

        assertEquals(2, controller.execute());
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"));
    }
}
