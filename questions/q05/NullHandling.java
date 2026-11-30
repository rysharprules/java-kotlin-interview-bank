public class NullHandling {
    record Department(String name) {}
    record Employee(Department department) {}

    static String departmentName(Employee employee) {
        // TODO: safely return the department name, or "Unknown" if absent.
        return null;
    }

    public static void main(String[] args) {
        System.out.println(departmentName(new Employee(null)));
        System.out.println(departmentName(new Employee(new Department("Finance"))));
    }
}
