import java.io.FileInputStream;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Sender {
    private static DatagramSocket socket;
    private void init() throws SocketException {
        socket=new DatagramSocket();
    }

    public static void main(String[] args) {
        byte[] buffer=new byte[1024];
        Sender sender=new Sender();

        int bytesRead;
        byte DATA=0x01;
        byte EOF=0x00;
        try (FileInputStream fis = new FileInputStream("/home/parthvinaybedekar/Data/TY/Computer Networks/Labs/FileTransferUDP/src/input.txt")) {
            InetAddress ip =InetAddress.getByName("127.0.0.1");
            sender.init();
            buffer[0] = DATA;
            while ((bytesRead=fis.read(buffer,1,buffer.length-1))!=-1){
                DatagramPacket packet=new DatagramPacket(buffer,bytesRead+1,ip,8080);
                socket.send(packet);
            }
            byte[] eof = {EOF};

            DatagramPacket endPacket =
                    new DatagramPacket(eof, eof.length, ip, 8080);

            socket.send(endPacket);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
