import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class WordFrequency {

    // Straightforward enhanced-for loop solution.
    static Map<String, Integer> countWords(String text) {
        Map<String, Integer> counts = new HashMap<>();
        if (text == null || text.isBlank()) return counts;

        String[] words = text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+");
        for (String word : words) {
            if (!word.isBlank()) {
                counts.merge(word, 1, Integer::sum);
            }
        }
        return counts;
    }

    // Optional Stream alternative. Not expected knowledge for every candidate.
    static Map<String, Long> countWordsWithStreams(String text) {
        if (text == null || text.isBlank()) return Map.of();

        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
            .filter(word -> !word.isBlank())
            .collect(Collectors.groupingBy(
                word -> word,
                Collectors.counting()
            ));
    }

    public static void main(String[] args) {
        String sentence = "Java, Kotlin! java is fun.";
        System.out.println(countWords(sentence));
        System.out.println(countWordsWithStreams(sentence));
    }
}
