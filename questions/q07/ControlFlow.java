public class ControlFlow {
    public static void main(String[] args) {
        int total = 0;
        for (int i = 1; i <= 5; i++) {
            if (i == 3) continue;
            total += i;
        }
        System.out.println(total);
        // Trace the code; then explain a labelled break in nested loops.
    }
}