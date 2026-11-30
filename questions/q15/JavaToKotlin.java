import java.util.List;
record Employee(String name, boolean active) {}
public class JavaToKotlin {
    public static void main(String[] args) {
        var names = List.of(new Employee("Sam", true), new Employee("Jo", false))
                .stream().filter(Employee::active).map(Employee::name).toList();
        System.out.println(names);
        // Translate to Kotlin. Discuss val/var, nullability, data classes,
        // collection mutability and extension functions.
    }
}