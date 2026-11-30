public class Exceptions {
    static int parseAge(String input) {
        try { return Integer.parseInt(input); }
        catch (NumberFormatException e) { return 0; }
    }
    public static void main(String[] args) {
        System.out.println(parseAge("0"));
        System.out.println(parseAge("unknown"));
        // Is returning 0 a good error strategy? Why or why not?
    }
}