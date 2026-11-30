import java.util.HashSet;
import java.util.Set;

public class EqualityCollections {
    record Employee(int id, String name) {}

    public static void main(String[] args) {
        Set<Employee> employees = new HashSet<>();
        employees.add(new Employee(1, "Alex"));
        employees.add(new Employee(1, "Alex"));
        System.out.println(employees.size());

        // Follow-up: what changes if this is a TreeSet?
        // Follow-up: what changes if Employee is a normal class rather than a record?
    }
}
