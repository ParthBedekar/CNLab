
import model.Frame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Receiver {
    private ServerSocket socket;
    private Socket senderSocket;
    private BufferedReader in;
    private OutputStream out;

    private void start(int port, InetAddress ip) throws IOException {
        socket = new ServerSocket(port, 5, ip);
        senderSocket = socket.accept();

        in = new BufferedReader(
                new InputStreamReader(senderSocket.getInputStream(), StandardCharsets.UTF_8)
        );
        out = senderSocket.getOutputStream();
    }

    private String receive() throws IOException {
        return in.readLine();
    }

    private void sendAck(int ack) throws IOException {
        out.write((ack + "\n").getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    public static void main(String[] args) {
        Receiver receiver = new Receiver();

        try {
            receiver.start(8080, InetAddress.getByName("127.0.0.1"));

            String swnd = receiver.receive();
            int W = Integer.parseInt(swnd);
            int M = 2 * W;

            boolean[] received = new boolean[M];
            Frame[] buffer = new Frame[M];

            int expected = 0;
            String line;

            while ((line = receiver.receive()) != null && !line.equals("/end")) {
                Frame f = Frame.toFrame(line);
                int seq = f.sequenceNumber;

                int distance = (seq - expected + M) % M;

                if (distance < W && !received[seq]) {
                    received[seq] = true;
                    buffer[seq] = f;
                    System.out.println("Received Frame: " + f);
                }

                receiver.sendAck(seq);

                while (received[expected]) {
                    System.out.println("Delivered: " + buffer[expected]);
                    received[expected] = false;
                    buffer[expected] = null;
                    expected = (expected + 1) % M;
                }
            }

            receiver.senderSocket.close();
            receiver.socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
