import java.io.FileOutputStream;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Receiver {
    private static DatagramSocket socket;

    private void init(int port) throws SocketException {
        socket = new DatagramSocket(port);
    }

    public static void main(String[] args) {
        try {
            Receiver receiver = new Receiver();
            receiver.init(8080);

            try (FileOutputStream fout = new FileOutputStream("output.txt")) {

                byte[] buffer = new byte[1024];

                while (true) {
                    DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);
                    if(packet.getData()[0] == 0x00) {
                        break;
                    }
                    String message = new String(
                            packet.getData(),
                            0,
                            packet.getLength(),
                            StandardCharsets.UTF_8
                    );



                    fout.write(packet.getData(), 1, packet.getLength()-1);
                }
            }

            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}