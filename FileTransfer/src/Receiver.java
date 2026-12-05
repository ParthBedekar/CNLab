import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

public class Receiver {
    private static ServerSocket socket;
    private static Socket senderSocket;
    private static InputStream in;
    private static OutputStream out;

    private void start(String ip, int port) throws IOException {
        socket=new ServerSocket(port,5,InetAddress.getByName(ip));
        senderSocket=socket.accept();
        in=senderSocket.getInputStream();
        out=senderSocket.getOutputStream();
    }

    public static void main(String[] args) {
        Receiver receiver=new Receiver();
        try {
            receiver.start("127.0.0.1",8080);
            byte[] buffer = new byte[4096];
            int bytesRead;
            try (FileOutputStream fout = new FileOutputStream("output.txt")) {
                while ((bytesRead=in.read(buffer))!=-1){
                    fout.write(buffer,0,bytesRead);
                }

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
