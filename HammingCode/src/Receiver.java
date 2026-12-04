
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

    private String receive() throws IOException {
        return in.readLine();
    }

    private static int parityCheck(char[] arr, int p) {
        int xor = 0;

        for (int i = 1; i <= arr.length; i++) {
            if ((i & p) != 0) {
                xor ^= arr[i - 1] - '0';
            }
        }

        return xor;
    }

    private static String getSyndrome(char[] arr) {
        StringBuilder syndrome = new StringBuilder();
        int p = 1;

        while (p <= arr.length) {
            syndrome.append(parityCheck(arr, p));
            p <<= 1;
        }

        return syndrome.reverse().toString();
    }

    public static void main(String[] args) {
        Receiver receiver = new Receiver();

        try {
            receiver.start(
                    8080,
                    InetAddress.getByName("127.0.0.1")
            );

            String codeword = receiver.receive();
            StringBuilder sb=new StringBuilder(codeword);
            sb.setCharAt(2,'0');
            codeword=sb.toString();
            if (codeword == null) {
                return;
            }

            System.out.println("Received: " + codeword);

            String syndrome = getSyndrome(codeword.toCharArray());
            int error = Integer.parseInt(syndrome, 2);

            StringBuilder corrected = new StringBuilder(codeword);

            if (error == 0) {
                System.out.println("No Error Detected");
            } else if (error <= codeword.length()) {
                System.out.println("Error at position: " + error);

                int index = error - 1;

                corrected.setCharAt(
                        index,
                        corrected.charAt(index) == '0' ? '1' : '0'
                );
            } else {
                System.out.println("Invalid syndrome");
                return;
            }

            System.out.println("Corrected: " + corrected);

            out.write(
                    (corrected + "\n").getBytes(StandardCharsets.UTF_8)
            );
            out.flush();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
