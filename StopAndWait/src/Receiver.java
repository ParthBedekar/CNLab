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
    private static ServerSocket socket;
    private static Socket senderSocket;
    private static BufferedReader in;
    private static OutputStream out;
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

    static void main(String[] args) {
        Receiver receiver=new Receiver();
        try {
            receiver.start(8080,InetAddress.getByName("127.0.0.1"));
            String line;
            int ack=0;
            List<Frame> frames=new ArrayList<>();
            boolean ackLost=true;
            while ((line = receiver.receive()) != null && !line.equals("/end")) {
                Frame f=Frame.toFrame(line);
                if(f.sequenceNumber==ack){
                    ack=1-ack;
                    System.out.println("Received Frame: "+f.toString());
                    frames.add(f);
                }else{
                    System.out.println("Error Resending ACK");
                }
                if(ackLost){
                    ackLost=false;
                    System.out.println("ACK LOSS");
                }else{
                    String send = ack + "\n";
                    out.write(send.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                }

            }
            System.out.println(frames);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
