import java.util.List;

record Employee(String name, boolean active) {}

public class Streams {
    public static void main(String[] args) {
        var employees = List.of(
            new Employee("Sam", true),
            new Employee("Jo", false),
            new Employee("Sam", true),
            new Employee("Alex", true)
        );

        var names = employees.stream()
            .filter(Employee::active)
            .map(Employee::name)
            .distinct()
            .sorted()
            .toList();

        System.out.println(names);
    }
}
