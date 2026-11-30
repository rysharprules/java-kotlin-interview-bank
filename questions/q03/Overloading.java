public class Overloading {
    static void process(Object value) { System.out.println("Object"); }
    static void process(String value) { System.out.println("String"); }
    static void process(Integer value) { System.out.println("Integer"); }
    public static void main(String[] args) {
        process("hello");
        process(42);
        // process(null); // What happens if uncommented?
    }
}