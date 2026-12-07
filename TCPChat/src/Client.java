import model.Message;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.util.UUID;

public class Client {

    static class Reader implements Runnable{
        private final BufferedReader reader;

        Reader(BufferedReader reader) {
            this.reader = reader;
        }

        private String read() throws IOException {
            return reader.readLine();
        }
        private void print(Message m){
            String id=m.getSenderId().toString();
            System.out.println("Message From: "+id+" Data: "+ m.getData());
        }
        @Override
        public void run() {
            String line;
            while (true) {
                try {
                    line = read();
                    if (line == null) {
                        break;
                    }
                    Message m = Message.decode(line);
                    if (!m.getFlag()) {
                        print(m);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected");
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println("(bad message) skipped");
                }
            }
        }
    }
    static class Writer implements Runnable{
        private final BufferedReader keyboard;
        private final PrintWriter writer;
        private final Client client;

        Writer(BufferedReader reader, PrintWriter writer, Client client) {
            this.keyboard = reader;
            this.writer = writer;
            this.client = client;
        }
        private String readKey() throws IOException {
            return keyboard.readLine();
        }
        private void sendMessage(Message m){

            writer.println(m.encode());
        }
        @Override
        public void run() {
            String line;
            while (true) {
                try {
                    if ((line = readKey()) == null) break;

                    UUID target = client.getServerId();
                    String text = line;

                    if (line.startsWith("/msg ")) {
                        String[] p = line.split(" ", 3);
                        if (p.length < 3) {
                            System.out.println("Usage: /msg <uuid> <text>");
                            continue;
                        }
                        try {
                            target = UUID.fromString(p[1]);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Invalid UUID");
                            continue;
                        }
                        text = p[2];
                    }

                    sendMessage(new Message(client.getId(), target, text, false));
                } catch (IOException e) {
                    System.out.println("Keyboard Error");
                    break;
                }
            }
        }
    }

    private UUID getServerId() {
        return serverId;
    }


    private Socket clientSocket;
    private BufferedReader keyboardReader;
    private BufferedReader in;
    private PrintWriter out;
    private UUID id;
    private UUID serverId;
    private boolean idack=false;
    private UUID getId() {
        return id;
    }
    public void connect(String ip,int port) throws IOException {
        clientSocket=new Socket(InetAddress.getByName(ip),port);
        in=new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        out=new PrintWriter(clientSocket.getOutputStream(),true);
        keyboardReader=new BufferedReader(new InputStreamReader(System.in));
        Reader reader=new Reader(in);
        if(!idack){
            String s=reader.read();
            if(s==null){
                throw new IOException("Server Unresponsive");
            }
            if(Message.decode(s).getFlag()){
                id=Message.decode(s).getRecipentId();
                serverId=Message.decode(s).getSenderId();
            }

            idack=true;
        }


    }
    public void init() {
        Thread reader = new Thread(new Reader(in));
        Thread writer = new Thread(new Writer(keyboardReader, out, this));
        reader.start();
        writer.start();
        try {
            reader.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}