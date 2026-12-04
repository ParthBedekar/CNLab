
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Receiver {
    private ServerSocket socket;
    private Socket senderSocket;
    private static OutputStream out;
    private BufferedReader in;

    private void start(int port, InetAddress ip) throws IOException {
        socket = new ServerSocket(port, 5, ip);
        senderSocket = socket.accept();

        in = new BufferedReader(
                new InputStreamReader(
                        senderSocket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        out = senderSocket.getOutputStream();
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

    private static String longDiv(String code, String poly) {
        StringBuilder sb = new StringBuilder(code);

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

        return sb.substring(sb.length() - (poly.length() - 1));
    }

    private String receive() throws IOException {
        return in.readLine();
    }

    private static boolean checkError(String s) {
        for (char c : s.toCharArray()) {
            if (c != '0') {
                return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {
        Receiver receiver = new Receiver();

        try {
            receiver.start(
                    8080,
                    InetAddress.getByName("127.0.0.1")
            );

            String poly = receiver.receive();
            String codeword = receiver.receive();

            String rem = longDiv(codeword, poly);

            if (!checkError(rem)) {
                out.write("NACK\n".getBytes(StandardCharsets.UTF_8));
            } else {
                out.write("ACK\n".getBytes(StandardCharsets.UTF_8));
            }

            out.flush();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
