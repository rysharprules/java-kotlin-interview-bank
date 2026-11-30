import java.io.*;
public class ResourceManagement {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader("hello"));
        System.out.println(reader.readLine());
        // What is missing? How would try-with-resources help?
    }
}