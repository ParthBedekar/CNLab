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

            int ack = 0;
            List<Frame> frames = new ArrayList<>();

            String swnd = receiver.receive();

            if (swnd == null) {
                throw new IOException("Sender disconnected");
            }

            int M = Integer.parseInt(swnd) + 1;

            String line;

            while ((line = receiver.receive()) != null && !line.equals("/end")) {
                Frame f = Frame.toFrame(line);

                if (f.sequenceNumber == ack) {
                    System.out.println("Received Frame: " + f);
                    frames.add(f);
                    ack = (ack + 1) % M;
                } else {
                    System.out.println("Out of order frame. Discarding: " + f);
                }

                receiver.sendAck(ack);
            }

            System.out.println("Received data: " + frames);

            receiver.senderSocket.close();
            receiver.socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}