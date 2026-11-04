package com.p2p;

import java.util.LinkedList;
import java.util.Queue;

public class MessageBuffer {
    private final Queue<Message> buffer;
    private final int capacity;

    public MessageBuffer() {
        this(10);
    }

    public MessageBuffer(int capacity) {
        this.buffer = new LinkedList<>();
        this.capacity = capacity;
    }

    public synchronized void produce(Message msg) throws InterruptedException, P2PException {
        if (msg == null) {
            throw new P2PException("Cannot produce a null message to the buffer.");
        }
        while (buffer.size() == capacity) {
            System.out.println("[Thread " + Thread.currentThread().getName() + "] Buffer FULL. Waiting...");
            wait();
        }
        buffer.add(msg);
        System.out.println("[Thread " + Thread.currentThread().getName() + "] PRODUCED: " 
                + msg.getType() + " (Buffer Size: " + buffer.size() + ")");
        notifyAll();
    }

    public synchronized Message consume() throws InterruptedException {
        while (buffer.isEmpty()) {
            System.out.println("[Thread " + Thread.currentThread().getName() + "] Buffer EMPTY. Waiting...");
            wait();
        }
        Message msg = buffer.poll();
        System.out.println("[Thread " + Thread.currentThread().getName() + "] CONSUMED: " 
                + msg.getType() + " (Buffer Size: " + buffer.size() + ")");
        notifyAll();
        return msg;
    }

    public synchronized boolean isEmpty() {
        return buffer.isEmpty();
    }

    public synchronized int size() {
        return buffer.size();
    }
}