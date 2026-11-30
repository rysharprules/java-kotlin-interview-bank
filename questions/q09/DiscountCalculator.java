import java.math.BigDecimal;
public class DiscountCalculator {
    static double total(double price, int quantity) {
        // TODO: Apply a 10% discount when quantity is 10 or more.
        return price * quantity;
    }
    public static void main(String[] args) {
        System.out.println(total(12.50, 9));
        System.out.println(total(12.50, 10));
        // What tests and edge cases would you add? Consider money representation.
    }
}