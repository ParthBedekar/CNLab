
import model.Frame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Sender {
    private Socket socket;
    private BufferedReader in;
    private OutputStream out;

    private void connect(InetAddress ip, int port) throws IOException {
        socket = new Socket(ip, port);
        socket.setSoTimeout(2000);

        in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );
        out = socket.getOutputStream();
    }

    private String receive() throws IOException {
        return in.readLine();
    }

    private void sendFrame(String data, int idx, int M) throws IOException {
        Frame f = new Frame(idx % M, data.charAt(idx));
        out.write((f.toString() + "\n").getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    public static void main(String[] args) {
        Sender sender = new Sender();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter Window Size:");
        int swnd = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Enter Data:");
        String data = scanner.nextLine();

        int base = 0;
        int nextSeqNum = 0;
        int M = 2 * swnd;

        boolean[] acked = new boolean[data.length()];

        try {
            sender.connect(InetAddress.getByName("127.0.0.1"), 8080);

            sender.out.write((swnd + "\n").getBytes(StandardCharsets.UTF_8));
            sender.out.flush();

            while (base < data.length()) {

                while (nextSeqNum < base + swnd && nextSeqNum < data.length()) {
                    sender.sendFrame(data, nextSeqNum, M);
                    nextSeqNum++;
                }

                try {
                    String ack = sender.receive();

                    if (ack == null) {
                        throw new IOException("Receiver disconnected");
                    }

                    int ackNo = Integer.parseInt(ack);
                    int idx = base;

                    while (idx < nextSeqNum) {
                        if (idx % M == ackNo) {
                            acked[idx] = true;
                            break;
                        }
                        idx++;
                    }

                    while (base < data.length() && acked[base]) {
                        base++;
                    }

                } catch (SocketTimeoutException e) {
                    for (int i = base; i < nextSeqNum; i++) {
                        if (!acked[i]) {
                            sender.sendFrame(data, i, M);
                        }
                    }
                }
            }

            sender.out.write("/end\n".getBytes(StandardCharsets.UTF_8));
            sender.out.flush();
            sender.socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
