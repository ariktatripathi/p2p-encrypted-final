package com.p2p;

public class Message {
    private final MessageType type;
    private final String senderId;
    private final byte[] payload;

    public Message(MessageType type, String senderId, byte[] payload) {
        this.type = type;
        this.senderId = senderId;
        this.payload = payload;
    }

    public MessageType getType() { 
        return type; 
    }

    public String getSenderId() { 
        return senderId; 
    }

    public byte[] getPayload() { 
        return payload; 
    }
}