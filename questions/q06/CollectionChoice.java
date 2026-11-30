import java.util.*;
public class CollectionChoice {
    public static void main(String[] args) {
        List<String> blocked = List.of("A12", "B34", "C56");
        String candidate = "B34";
        // This lookup happens thousands of times. Would you change the collection?
        System.out.println(blocked.contains(candidate));
        // Discuss complexity, duplicates, ordering and conversion cost.
    }
}