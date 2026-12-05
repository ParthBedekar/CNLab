import model.Frame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

public class Sender {
    private Socket socket;
    private static BufferedReader in;
    private static OutputStream out;

    private void connect(InetAddress ip, int port) throws IOException {
        socket = new Socket(ip, port);
        socket.setSoTimeout(2000);
        in = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        out = socket.getOutputStream();
    }
    private String receive() throws IOException {
        return in.readLine();
    }
    public static void main(String[] args) {
        Sender sender=new Sender();
        String data="PARTHBEDEKAR";
        int sn=0;
        try {
            sender.connect(InetAddress.getByName("127.0.0.1"),8080);
            for (char c : data.toCharArray()) {
                Frame f = new Frame(sn, c);
                String sf = f.toString();

                boolean acknowledged = false;

                while (!acknowledged) {
                    try {
                        out.write(sf.getBytes(StandardCharsets.UTF_8));
                        out.flush();

                        String ack = sender.receive();

                        if (ack == null) {
                            throw new IOException("Receiver disconnected");
                        }

                        int ackn = ack.charAt(0) - '0';

                        if (ackn == 1 - sn) {
                            System.out.println("ACK received: " + ackn);
                            acknowledged = true;
                        } else {
                            System.out.println("Incorrect ACK. Retransmitting...");
                        }

                    } catch (SocketTimeoutException e) {
                        System.out.println("ACK timeout! Retransmitting frame: " + sn);
                    }
                }

                // Move to the next sequence number only after successful ACK
                sn = 1 - sn;
            }
            out.write("/end\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
