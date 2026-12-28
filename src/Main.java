import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Main {

    public static void main(String[] args) throws Exception {

        Path assetsFolder = Path.of("assets");

        List<Path> files = new ArrayList<>();

        try (var stream = Files.list(assetsFolder)) {
            stream.filter(path -> path.toString().endsWith(".txt"))
                    .sorted()
                    .forEach(files::add);
        }

        if (files.isEmpty()) {
            System.out.println("No text files found!");
            return;
        }

        System.out.println("Total files: " + files.size());

        System.out.println("\n===== THREAD VERSION =====");
        AnalysisResult threadResult = analyzeWithThreads(files);
        printResult(threadResult);

        System.out.println("\n===== EXECUTOR SERVICE VERSION =====");
        AnalysisResult executorResult = analyzeWithExecutor(files);
        printResult(executorResult);
    }

    // Version 1: Using Thread
    public static AnalysisResult analyzeWithThreads(List<Path> files)
            throws InterruptedException {

        Thread[] threads = new Thread[files.size()];
        AnalysisResult[] results = new AnalysisResult[files.size()];
        Exception[] errors = new Exception[files.size()];

        for (int i = 0; i < files.size(); i++) {

            final int index = i;
            FileAnalyzer analyzer = new FileAnalyzer(files.get(i));

            threads[i] = new Thread(() -> {
                try {
                    results[index] = analyzer.analyze();
                } catch (Exception e) {
                    errors[index] = e;
                }
            });

            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        AnalysisResult total = new AnalysisResult();

        for (int i = 0; i < results.length; i++) {
            if (errors[i] != null) {
                throw new RuntimeException(errors[i]);
            }

            total.merge(results[i]);
        }

        return total;
    }

    // Version 2: Using ExecutorService
    public static AnalysisResult analyzeWithExecutor(List<Path> files)
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        try {
            List<Future<AnalysisResult>> futures = new ArrayList<>();

            for (Path file : files) {
                FileAnalyzer analyzer = new FileAnalyzer(file);
                futures.add(executor.submit(analyzer));
            }

            AnalysisResult total = new AnalysisResult();

            for (Future<AnalysisResult> future : futures) {
                total.merge(future.get());
            }

            return total;

        } finally {
            executor.shutdown();

            if (!executor.awaitTermination(1, java.util.concurrent.TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        }
    }

    // Display final results
    public static void printResult(AnalysisResult result) {

        System.out.println("Unique words: "
                + result.getUniqueWords().size());

        System.out.println("Longest word: "
                + result.getLongestWord());

        System.out.println("Longest word length: "
                + result.getLongestWord().length());

        System.out.println("Shortest word: "
                + result.getShortestWord());

        System.out.println("Shortest word length: "
                + result.getShortestWord().length());

        System.out.println("Average word length: "
                + result.getAverageLength());
    }
}