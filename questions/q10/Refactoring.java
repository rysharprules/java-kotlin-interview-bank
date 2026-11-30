import java.util.*;
public class Refactoring {
    static List<String> names(List<String> input) {
        List<String> result = new ArrayList<>();
        if (input != null) {
            for (String value : input) {
                if (value != null && !value.isEmpty()) result.add(value.toUpperCase());
            }
        }
        return result;
    }
    public static void main(String[] args) {
        System.out.println(names(Arrays.asList("alex", null, "", "sam")));
        // Refactor thoughtfully. What behavior should whitespace and locale have?
    }
}