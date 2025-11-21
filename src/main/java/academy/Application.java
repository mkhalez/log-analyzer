package academy;

import academy.tools.AppConfig;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import java.util.concurrent.Callable;

@Command(
    name = "Log Analyzer",
    mixinStandardHelpOptions = true
)
public class Application implements Callable<Integer> {

    public Application() {}

    @Option(
        names = { "-p", "--path"},
        description = "the path to one or more NGINX log files",
        required = true
    )
    String path;

    @Option(
        names = {"-f", "--format"},
        description = "the output format of the results",
        required = true
    )
    String format;

    @Option(
        names = {"-o", "--output"},
        description = "the path to the " +
            "file where the result of the program should be saved",
        required = true
    )
    String output;

    @Option(
        names = {"--from"},
        description = "date in ISO8601 format"
    )
    String from;

    @Option(
        names = {"--to"},
        description = "date in ISO8601 format"
    )
    String to;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() {
        Controller controller = new ControllerImpl(new AppConfig(path, format,
            output, from, to));


        return controller.execute();

    }
}
