package model;

import java.util.UUID;

public class Message {
    private static final String DELIMITER = "|";

    private final UUID senderId;
    private final UUID recipentId;
    private final String data;
    private final boolean system;

    public Message(UUID senderId, UUID recipentId, String data, boolean flag) {
        this.senderId = senderId;
        this.recipentId = recipentId;
        this.data = data;
        this.system = flag;
    }
    public UUID getRecipentId(){
        return recipentId;
    }
    public UUID getSenderId() {
        return senderId;
    }

    public String getData() {
        return data;
    }
    public boolean getFlag(){return system;}
    public String encode() {
        return senderId + DELIMITER + recipentId+ DELIMITER + (system ? "1" : "0") + DELIMITER + data;
    }

    public static Message decode(String line) {
        String[] parts = line.split("\\|", 4);
        if (parts.length < 4) {
            throw new IllegalArgumentException("Malformed message: " + line);
        }
        return new Message(UUID.fromString(parts[0]), UUID.fromString(parts[1]), parts[3], parts[2].equals("1"));
    }
}