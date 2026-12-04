
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Sender {
    private Socket socket;
    private static BufferedReader in;
    private static OutputStream out;

    private void connect(InetAddress ip, int port) throws IOException {
        socket = new Socket(ip, port);

        in = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        out = socket.getOutputStream();
    }
    private static boolean verify(String v) {
        if (v == null || v.isEmpty()) {
            return false;
        }

        for (char c : v.toCharArray()) {
            if (c != '0' && c != '1') {
                return false;
            }
        }

        return true;
    }
    private static int getTotalLength(String data){
        int l=data.length();
        int r=1;
        while ((1<<r)<l+r+1){
            r++;
        }
        return l+r;
    }
    private static void initFill(char[] arr, String s) {
        int i = 1;
        int j = 0;

        while (i <= arr.length) {
            if ((i & (i - 1)) == 0) {
                arr[i - 1] = 'p';
            } else {
                arr[i - 1] = s.charAt(j);
                j++;
            }
            i++;
        }
    }
    private static void fillParity(char[] arr) {
        int p = 1;

        while (p <= arr.length) {
            int xor = 0;

            for (int i = 1; i <= arr.length; i++) {
                if ((i & p) != 0 && i != p) {
                    xor ^= arr[i - 1] - '0';
                }
            }

            arr[p - 1] = (char) (xor + '0');

            p <<= 1;
        }
    }
    public static void main(String[] args) {
        Sender sender = new Sender();
        Scanner scanner = new Scanner(System.in);

        try {
            String data;

            sender.connect(
                    InetAddress.getByName("127.0.0.1"),
                    8080
            );

            System.out.println("Connection Established!!");
            System.out.println("Enter Data Word:");
            data=scanner.nextLine();

            if(!verify(data)){
                System.out.println("Incorrect Dataword");
                return;
            }
            int totalLength=getTotalLength(data);
            char[] codeArr=new char[totalLength];

            initFill(codeArr,data);
            fillParity(codeArr);
            String s=new String(codeArr);
            out.write((s + "\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
            String corrected = in.readLine();

            System.out.println("Received from receiver: " + corrected);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
