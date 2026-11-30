import java.util.Map;

public class WordFrequency {

    /**
     * Count words case-insensitively.
     * Treat punctuation as a separator and ignore blank tokens.
     *
     * Example: "Java, Kotlin! java is fun."
     * -> java=2, kotlin=1, is=1, fun=1
     *
     * Decide and document how null or blank input is handled.
     */
    static Map<String, Integer> countWords(String text) {
        // TODO: implement
        return Map.of();
    }

    public static void main(String[] args) {
        System.out.println(countWords("Java, Kotlin! java is fun."));
    }
}
