public class Counter {
    static class UnsafeCounter {
        private int count;
        void increment() { count++; }
        int value() { return count; }
    }
    public static void main(String[] args) {
        // Call increment concurrently from multiple threads.
        // Why might the final value be lower than expected? How would you fix it?
    }
}