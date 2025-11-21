package academy.tools;

import java.nio.file.Files;
import java.nio.file.Path;

public class Printer {
    public static int print(String result, Path path) {
        try {
            Files.write(path, result.getBytes());
            return 0;
        } catch (Exception e) {
            return 1;
        }
    }
}
