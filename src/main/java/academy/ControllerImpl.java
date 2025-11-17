package academy;

import academy.statisticutil.InformationFromString;
import academy.statisticutil.Statistic;
import academy.tools.AppConfig;
import academy.tools.ToolsToWorkWithLinesInFile;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class ControllerImpl implements Controller {
    private AppConfig config;
    private Statistic statistic = new Statistic();

    ControllerImpl(AppConfig config) {
        this.config = config;
    }

    @Override
    public boolean validate(AppConfig config) {
        Path path = Path.of(config.path());
        if(Files.exists(path)) {
            if(Files.isDirectory(path)) {
                try (DirectoryStream<Path> filesInDirectory1 = Files.newDirectoryStream(path, "*.log");
                     DirectoryStream<Path> filesInDirectory2= Files.newDirectoryStream(path, "*.txt")) {
                    processFile(filesInDirectory1);
                    processFile(filesInDirectory2);
                    return true;
                } catch (Exception e) {
                    return false;
                }
            } else {
                if(!path.endsWith(".log") && !path.endsWith(".txt")) return false;
                try {
                    processFile(List.of(path));
                } catch (Exception e) {
                    return false;
                }

                return true;
            }

        } else {
            String stringPath = config.path();

            int indexOfSlash = stringPath.lastIndexOf('/');
            String patter = stringPath.substring(
                indexOfSlash + 1);
            String pathOfDirectory = stringPath.substring(0, indexOfSlash);

            try (DirectoryStream<Path> filesInDirectory =
                     Files.newDirectoryStream(Path.of(pathOfDirectory), patter)) {
                processFile(filesInDirectory);
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }

    @Override
    public boolean execute() {
        return validate(config);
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
                        System.out.println("логирвоание в будущем");
                    }
                });
            } catch (Exception e) {
                throw new Exception("fail to read files");
            }
        }
    }
}
