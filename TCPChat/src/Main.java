import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        Client c = new Client();
        try {
            c.connect("127.0.0.1", 8080);
            c.init();
        } catch (IOException e) {
            System.out.println("Could not connect: " + e.getMessage());
        }
    }
}