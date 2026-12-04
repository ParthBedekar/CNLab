
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Sender {
    private Socket socket;
    private BufferedReader in;
    private static OutputStream out;

    private void connect(InetAddress ip, int port) throws IOException {
        socket = new Socket(ip, port);

        in = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        out = socket.getOutputStream();
    }

    private static boolean verify(String v) {
        if (v == null || v.isEmpty()) {
            return false;
        }

        for (char c : v.toCharArray()) {
            if (c != '0' && c != '1') {
                return false;
            }
        }

        return true;
    }

    private static boolean verifyPolynomial(String poly) {
        return verify(poly)
                && poly.length() >= 2
                && poly.charAt(0) == '1'
                && poly.charAt(poly.length() - 1) == '1';
    }

    private static String XOR(String a, String b) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < a.length(); i++) {
            if (a.charAt(i) == b.charAt(i)) {
                sb.append('0');
            } else {
                sb.append('1');
            }
        }

        return sb.toString();
    }

    private static String longDiv(String dataword, String poly) {
        StringBuilder sb = new StringBuilder(dataword);

        int pad = poly.length() - 1;

        for (int i = 0; i < pad; i++) {
            sb.append('0');
        }

        while (true) {
            int start = sb.indexOf("1");
            int end = start + poly.length();

            if (start == -1 || end > sb.length()) {
                break;
            }

            String dividend = sb.substring(start, end);
            String rem = XOR(dividend, poly);

            sb.replace(start, start + poly.length(), rem);
        }

        return sb.substring(sb.length() - pad);
    }

    private String receive() throws IOException {
        return in.readLine();
    }

    public static void main(String[] args) {
        Sender sender = new Sender();
        Scanner scanner = new Scanner(System.in);

        try {
            String poly;
            String data;

            sender.connect(
                    InetAddress.getByName("127.0.0.1"),
                    8080
            );

            System.out.println("Connection Established!!");

            System.out.println("Enter Data Word: ");
            data = scanner.nextLine();

            if (!verify(data)) {
                System.out.println("Data Word Should be a Binary String");
                return;
            }

            System.out.println("Enter Polynomial: ");
            poly = scanner.nextLine();

            if (!verifyPolynomial(poly)) {
                System.out.println("Invalid Generator Polynomial");
                return;
            }

            out.write((poly + "\n").getBytes(StandardCharsets.UTF_8));
            out.flush();

            String rem = longDiv(data, poly);
            String codeword = data + rem;

            // Introduce a single-bit error for testing
            StringBuilder e = new StringBuilder(codeword);
            e.setCharAt(1, e.charAt(1) == '0' ? '1' : '0');

            String error = e.toString();

            out.write((error + "\n").getBytes(StandardCharsets.UTF_8));
            out.flush();

            String rec = sender.receive();

            if (rec != null) {
                rec = rec.trim();

                if (rec.equals("ACK")) {
                    System.out.println("Bytes Received, No Errors");
                } else if (rec.equals("NACK")) {
                    System.out.println("Error Detected, Kindly Retransmit");
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
