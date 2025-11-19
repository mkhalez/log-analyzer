package academy;

import academy.presentationutil.OutPut;
import academy.presentationutil.PresentByAdoc;
import academy.presentationutil.PresentByJSON;
import academy.presentationutil.PresentByMarkDown;
import academy.statisticutil.InformationFromString;
import academy.statisticutil.Statistic;
import academy.tools.AppConfig;
import academy.tools.Printer;
import academy.tools.ToolsToWorkWithLinesInFile;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.stream.Stream;

public class ControllerImpl implements Controller {
    private final AppConfig config;
    private final Statistic statistic = new Statistic();
    private static final Logger logger = LogManager.getLogger(ControllerImpl.class);
    OutPut outPut;

    ControllerImpl(AppConfig config) {
        this.config = config;
    }

    @Override
    public boolean validate() {

        switch (config.format()) {
            case "json":
                outPut = new PresentByJSON();
                break;
            case "markdown":
                outPut = new PresentByMarkDown();
                break;
            case "adoc":
                outPut = new PresentByAdoc();
                break;
            default:
                return false;
        }

        Path outputPath = Path.of(config.output());
        Path outputDir = outputPath.getParent();
        if(outputDir == null) {
            outputDir = Path.of(".");
        }
        if(Files.exists(outputPath) || !Files.isWritable(outputDir) ||
            (config.format().equals("json") && !config.output().endsWith(".json")) ||
            (config.format().equals("markdown") && !config.output().endsWith(".md")) ||
            (config.format().equals("adoc") && !config.output().endsWith(".adoc"))) {
            return false;
        }

        try {
            LocalDate from = null, to = null;
            if(config.from() != null) {
                from = LocalDate.parse(config.from());
            }

            if(config.to() != null) {
                to = LocalDate.parse(config.to());
            }

            if(from != null && to != null && to.isBefore(from)) {
                return false;
            }

            statistic.setFrom(from);
            statistic.setTo(to);
        } catch (Exception e) {
            return false;
        }

        Path path = Path.of(config.path());
        String stringPath = config.path();

        if(stringPath.contains("*") || stringPath.contains("?") ||
            (stringPath.contains("[") && stringPath.contains("]"))) {

            int indexOfSlash = stringPath.lastIndexOf('/');
            String patter;
            String pathOfDirectory;
            if(indexOfSlash < 0) {
                patter = stringPath;
                pathOfDirectory = ".";
            } else {
                patter = stringPath.substring(
                    indexOfSlash + 1);
                pathOfDirectory = stringPath.substring(0, indexOfSlash);
                if(!Files.exists(Path.of(pathOfDirectory))) return false;
            }

            try (DirectoryStream<Path> filesInDirectory =
                     Files.newDirectoryStream(Path.of(pathOfDirectory), patter)) {
                processFile(filesInDirectory);
                return true;
            } catch (Exception e) {
                return false;
            }
        }


        if(Files.isRegularFile(path)) {
            if(!path.toString().endsWith(".log") && !path.toString().endsWith(".txt")) {
                return false;
            } else {
                try {
                    processFile(List.of(path));
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
        }

        if(Files.isDirectory((path))) {
            try (DirectoryStream<Path> filesInDirectory1 = Files.newDirectoryStream(path, "*.log");
                 DirectoryStream<Path> filesInDirectory2= Files.newDirectoryStream(path, "*.txt")) {
                processFile(filesInDirectory1);
                processFile(filesInDirectory2);
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        return false;
    }

    public void processFile(Iterable<Path> pathsOfFiles) throws Exception {
        for (Path path : pathsOfFiles) {
            try(Stream<String> stream = Files.lines(path)) {
                stream.forEach(line -> {
                    if(ToolsToWorkWithLinesInFile.checkFormat(line)) {
                        InformationFromString informationFromString = ToolsToWorkWithLinesInFile
                            .getInformationFromString(line, path.toString());

                        statistic.analyzeLine(informationFromString);
                    } else {
                        logger.warn("Line does not match format: {}", line);
                    }
                });
            } catch (Exception e) {
                throw new Exception("fail to read files");
            }
        }
    }

    @Override
    public void outputInformation() {
         Printer.print(outPut.present(statistic), Path.of(config.output()));
    }
}
