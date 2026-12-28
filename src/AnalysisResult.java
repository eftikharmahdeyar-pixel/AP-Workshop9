import java.util.HashSet;
import java.util.Set;

public class AnalysisResult {

    private Set<String> uniqueWords = new HashSet<>();
    private String longestWord = "";
    private String shortestWord = "";
    private int totalWordLength = 0;
    private int totalWords = 0;

    public void addWord(String word) {
        if (word == null || word.isEmpty()) {
            return;
        }

        uniqueWords.add(word);
        totalWords++;
        totalWordLength += word.length();

        if (longestWord.isEmpty() || word.length() > longestWord.length()) {
            longestWord = word;
        }

        if (shortestWord.isEmpty() || word.length() < shortestWord.length()) {
            shortestWord = word;
        }
    }

    public Set<String> getUniqueWords() {
        return uniqueWords;
    }

    public String getLongestWord() {
        return longestWord;
    }

    public String getShortestWord() {
        return shortestWord;
    }

    public int getTotalWordLength() {
        return totalWordLength;
    }

    public int getTotalWords() {
        return totalWords;
    }

    public double getAverageLength() {
        if (totalWords == 0) {
            return 0;
        }
        return (double) totalWordLength / totalWords;
    }

    public void merge(AnalysisResult other) {

        uniqueWords.addAll(other.uniqueWords);

        totalWords += other.totalWords;
        totalWordLength += other.totalWordLength;

        if (!other.longestWord.isEmpty()) {
            if (longestWord.isEmpty()
                    || other.longestWord.length() > longestWord.length()) {
                longestWord = other.longestWord;
            }
        }

        if (!other.shortestWord.isEmpty()) {
            if (shortestWord.isEmpty()
                    || other.shortestWord.length() < shortestWord.length()) {
                shortestWord = other.shortestWord;
            }
        }
    }
}