package com.p2p;

public class P2PException extends Exception {
    public P2PException(String message) {
        super(message);
    }

    public P2PException(String message, Throwable cause) {
        super(message, cause);
    }
}