import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class CsvUtil {
    private CsvUtil(){}

    public static synchronized void appendLine(Path path, String line) throws IOException {
        boolean needsNewline = false;

        if (Files.exists(path) && Files.size(path) > 0) {
            byte[] bytes = Files.readAllBytes(path);
            needsNewline = bytes[bytes.length - 1] != '\n';
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardOpenOption.CREATE, StandardOpenOption.APPEND
        )) {
           if (needsNewline) {
               writer.newLine();
           }
           writer.write(line);
           writer.newLine();
        }
    }
}
