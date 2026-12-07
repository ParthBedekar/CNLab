import model.Message;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private ServerSocket serverSocket;
    private Map<UUID,ClientHandler> handlerMap;
    private  UUID sid;

    public Server(UUID id) {
        sid = id;
    }
    public ClientHandler getRecipient(UUID key){
        return handlerMap.get(key);
    }

    private void start(int port,String ip) throws IOException {
        serverSocket=new ServerSocket(port,3, InetAddress.getByName(ip));
        handlerMap=new ConcurrentHashMap<>();
    }
    public boolean sendTo(UUID targetId, Message message) {
        ClientHandler target = handlerMap.get(targetId);
        if (target == null) {
            return false;
        }
        target.send(message);
        return true;
    }
    public void broadcast(Message m) {
        for (ClientHandler ch : handlerMap.values()) {
            if (!ch.getId().equals(m.getSenderId())) {
                ch.send(m);
            }
        }
    }
    public static void main(String[] args){
        Server server=new Server(UUID.randomUUID());
        try(ExecutorService pool= Executors.newFixedThreadPool(10)){
            server.start(8080,"127.0.0.1");
            while (true){
                Socket socket=server.serverSocket.accept();
                UUID id=UUID.randomUUID();
                ClientHandler ch=new ClientHandler(id,server,socket);
                server.handlerMap.putIfAbsent(id,ch);
                Message m=new Message(server.sid,id , "", true);
                server.sendTo(id,m);
                pool.execute(ch);
            }
        }catch (IOException e){

        }
    }

    public void remove(UUID id) {
        this.handlerMap.remove(id);
    }

    public UUID getID() {
        return sid;
    }
}
