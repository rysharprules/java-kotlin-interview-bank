public class Counter {
    static class UnsafeCounter {
        private int count;
        void increment() { count++; }
        int value() { return count; }
    }

    public static void main(String[] args) {
        UnsafeCounter counter = new UnsafeCounter();
        // Imagine multiple threads calling increment() concurrently.
        System.out.println(counter.value());
    }
}
