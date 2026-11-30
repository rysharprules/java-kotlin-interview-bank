import java.util.*;

public class CollectionChoice {
    public static void main(String[] args) {
        List<String> blocked = List.of("A12", "B34", "C56");
        String candidate = "B34";

        // We check whether an ID is blocked thousands of times.
        // Which collection would you choose, and why?
        System.out.println(blocked.contains(candidate));

        // What if insertion order mattered? What if duplicates were allowed?
    }
}
