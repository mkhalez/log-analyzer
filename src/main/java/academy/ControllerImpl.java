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
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ControllerImpl implements Controller {
    private final AppConfig config;
    private final Statistic statistic = new Statistic();
    private static final Logger logger = LogManager.getLogger(ControllerImpl.class);
    OutPut outPut;

    public ControllerImpl(AppConfig config) {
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
                logger.error("not correct format");
                return false;
        }

        Path outputPath = Path.of(config.output());
        Path outputDir = outputPath.getParent();
        String stringOutputPath = config.output();
        if (outputDir == null) {
            outputDir = Path.of(".");
        }

        if (!config.output().startsWith("./") && !config.output().startsWith("/")) {
            stringOutputPath = "./" + stringOutputPath;
            outputPath = Path.of(stringOutputPath);
        }

        if (Files.exists(outputPath)
                || !Files.isWritable(outputDir)
                || (config.format().equals("json") && !config.output().endsWith(".json"))
                || (config.format().equals("markdown") && !config.output().endsWith(".md"))
                || (config.format().equals("adoc") && !config.output().endsWith(".adoc"))) {
            logger.error("file exist or directory is not writable");
            return false;
        }

        try {
            LocalDate from = null, to = null;
            if (config.from() != null) {
                from = LocalDate.parse(config.from());
            }

            if (config.to() != null) {
                to = LocalDate.parse(config.to());
            }

            if (from != null && to != null && to.isBefore(from)) {
                logger.error("from is after to");
                return false;
            }

            statistic.setFrom(from);
            statistic.setTo(to);
        } catch (Exception e) {
            logger.error("not correct format of date");
            return false;
        }

        Path path = Path.of(config.path());
        String stringPath = config.path();

        if (stringPath.contains("*")
                || stringPath.contains("?")
                || (stringPath.contains("[") && stringPath.contains("]"))) {

            int indexOfSlash = stringPath.lastIndexOf('/');
            String pattern;
            String pathOfDirectory;
            if (indexOfSlash < 0) {
                pattern = stringPath;
                pathOfDirectory = ".";
            } else {
                pattern = stringPath.substring(indexOfSlash + 1);
                pathOfDirectory = stringPath.substring(0, indexOfSlash);
                if (!Files.exists(Path.of(pathOfDirectory))) {
                    logger.error("the transferred directory from the template does not exist");
                    return false;
                }
            }

            PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);
            Path root = Path.of(pathOfDirectory);
            try (Stream<Path> stream = Files.walk(root)) {
                processResources(stream, matcher);
                logger.info("correct work with patter");
                return true;
            } catch (IOException e) {
                logger.error("error in working with  with patter");
                return false;
            }
        }

        if (stringPath.startsWith("https://")) {
            URL url;
            try {
                url = new URL(stringPath);
            } catch (MalformedURLException e) {
                logger.error("error in working with remote resource");
                return false;
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()))) {
                processResources(reader.lines(), url.toString());
                logger.info("correct work with remote resource");
                return true;
            } catch (Exception e) {
                logger.error("error in reading remote resource");
                return false;
            }
        }

        if (Files.isDirectory((path))) {
            try (Stream<Path> stream = Files.walk(path)) {
                PathMatcher matcher = FileSystems.getDefault().getPathMatcher("regex:.*\\.(log|txt)");
                processResources(stream, matcher);
                logger.info("correct work with directory");
                return true;
            } catch (IOException e) {
                logger.error("error in working with directory");
                return false;
            }
        }

        if (!path.isAbsolute() || !path.toString().startsWith("./")) {
            path = Path.of("./" + path.toString());
        }
        if (Files.isRegularFile(path)) {
            if (!path.toString().endsWith(".log") && !path.toString().endsWith(".txt")) {
                return false;
            } else {
                try {
                    processResources(Stream.of(path), null);
                    logger.info("correct work with file");
                    return true;
                } catch (Exception e) {
                    logger.error("error in working with file");
                    return false;
                }
            }
        } else {
            logger.info("file is not exist");
        }

        return false;
    }

    private void processResources(Stream<Path> stream, PathMatcher matcher) throws RuntimeException {
        stream.filter(Files::isRegularFile)
                .filter(p -> matcher == null || matcher.matches(p.getFileName()))
                .forEach(p -> {
                    try (Stream<String> innerStream = Files.lines(p)) {
                        processStream(innerStream, p.toString());
                    } catch (IOException e) {
                        throw new RuntimeException("fail to read files");
                    }
                });
    }

    private void processResources(Stream<String> stream, String path) throws Exception {
        try {
            processStream(stream, path);
        } catch (Exception e) {
            throw new Exception("fail to read files");
        }
    }

    private void processStream(Stream<String> stream, String path) {
        stream.forEach(line -> {
            if (ToolsToWorkWithLinesInFile.checkFormat(line)) {
                InformationFromString informationFromString =
                        ToolsToWorkWithLinesInFile.getInformationFromString(line, path);
                statistic.analyzeLine(informationFromString);
            } else {
                logger.warn("Line does not match format: {}", line);
            }
        });
    }

    @Override
    public void outputInformation() {
        Printer.print(outPut.present(statistic), Path.of(config.output()));
    }
}
