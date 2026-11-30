import java.util.Collection;
import java.util.List;

public class Overloading {
    static void process(Collection<String> values) {
        System.out.println("Collection");
    }

    static void process(List<String> values) {
        System.out.println("List");
    }

    public static void main(String[] args) {
        Collection<String> values = List.of("one", "two");
        process(values);
    }
}
