import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

public class FileAnalyzer implements Callable<AnalysisResult> {

    private final Path filePath;

    public FileAnalyzer(Path filePath) {
        this.filePath = filePath;
    }

    public AnalysisResult analyze() throws IOException {
        AnalysisResult result = new AnalysisResult();

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] words = line.trim().split("\\s+");

                for (String word : words) {
                    if (!word.isEmpty()) {
                        result.addWord(word);
                    }
                }
            }
        }

        return result;
    }

    @Override
    public AnalysisResult call() throws IOException {
        return analyze();
    }
}