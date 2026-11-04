package com.p2p;

// Custom user-defined exception class extending Exception (CSC2104.4)
public class P2PException extends Exception {
    public P2PException(String message) {
        super(message);
    }

    public P2PException(String message, Throwable cause) {
        super(message, cause);
    }
}