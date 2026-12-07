import model.Message;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.UUID;

public class ClientHandler implements Runnable {

    private final UUID id;
    private final Server server;
    private final Socket clientSocket;
    private final BufferedReader in;
    private final PrintWriter out;

    public ClientHandler(UUID id, Server server, Socket clientSocket) throws IOException {
        this.id = id;
        this.server = server;
        this.clientSocket = clientSocket;
        this.in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        this.out = new PrintWriter(clientSocket.getOutputStream(), true);

    }
    public synchronized void send(Message message) {
        out.println(message.encode());
    }
    public  String receive() throws IOException {
        return in.readLine();
    }
    @Override
    public void run() {
        try {
            String line;
            while ((line = receive()) != null) {
                Message m = Message.decode(line);
                Message safe = new Message(id, m.getRecipentId(), m.getData(), false);
                UUID target = safe.getRecipentId();
                if (target.equals(server.getID())) {
                    server.broadcast(safe);
                } else if (!server.sendTo(target, safe)) {
                    send(new Message(server.getID(), id, "Recipient not found", true));
                }

            }
        } catch (IOException e) {
            // client dropped the connection
        } finally {
            server.remove(id);
            try {
                clientSocket.close();
            } catch (IOException e) {
                // already closing, nothing more to do
            }
        }
    }

    public UUID getId() {
        return id;
    }
}