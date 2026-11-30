public class Polymorphism {
    static class Animal { void speak() { System.out.println("Animal"); } }
    static class Dog extends Animal {
        @Override void speak() { System.out.println("Dog"); }
        void fetch() { System.out.println("Fetching"); }
    }
    public static void main(String[] args) {
        Animal animal = new Dog();
        animal.speak();
        // animal.fetch(); // Why doesn't this compile?
    }
}