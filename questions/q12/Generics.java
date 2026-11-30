import java.util.List;
public class Generics {
    static <T> T first(List<T> values) {
        return values.isEmpty() ? null : values.get(0);
    }
    public static void main(String[] args) {
        List<String> words = List.of("one", "two");
        System.out.println(first(words));
        // Compare List<?> with List<Object> and List<String>.
        // When might bounded type parameters or PECS help?
    }
}