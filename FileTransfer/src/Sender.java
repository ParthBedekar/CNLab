import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class Sender {
    private static Socket socket;
    private static InputStream in;
    private static OutputStream out;
    private  void connect(String ip,int port) throws IOException {
        socket=new Socket(InetAddress.getByName(ip),port);
        socket.setSoTimeout(2000);
        in=socket.getInputStream();
        out=socket.getOutputStream();
    }

    public static void main(String[] args) {
        Sender sender=new Sender();
        try {
            sender.connect("127.0.0.1",8080);
            try (FileInputStream fis = new FileInputStream("/home/parthvinaybedekar/Data/TY/Computer Networks/Labs/FileTransfer/src/input.txt")) {
                  byte[] buffer=new byte[4096];
                  int bytesRead;
                  while ((bytesRead=fis.read(buffer))!=-1){
                      out.write(buffer,0,bytesRead);
                  }
                  
                  socket.shutdownOutput();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
