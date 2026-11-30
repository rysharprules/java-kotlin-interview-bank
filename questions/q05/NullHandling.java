public class NullHandling {
    record Department(String name) {}
    record Employee(Department department) {}
    public static void main(String[] args) {
        Employee employee = new Employee(null);
        // Safely obtain the department name. What should the API return if absent?
        // Discuss null, Optional, defaults, validation and Kotlin null safety.
    }
}