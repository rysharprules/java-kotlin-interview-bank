import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class WordFrequency {
    static Map<String, Integer> countWords(String text) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (text == null || text.isBlank()) return counts;

        for (String word : text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (!word.isBlank()) {
                counts.merge(word, 1, Integer::sum);
            }
        }
        return counts;
    }

    public static void main(String[] args) {
        System.out.println(countWords("Java, Kotlin! java is fun."));
        // {java=2, kotlin=1, is=1, fun=1}
    }
}
