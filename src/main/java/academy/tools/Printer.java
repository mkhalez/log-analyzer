package academy.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Printer {
    public static int print(String result, Path path) {
        try{
            Files.write(path, result.getBytes());
            return 0;
        } catch (Exception e) {
            return 1;
        }

    }
}
