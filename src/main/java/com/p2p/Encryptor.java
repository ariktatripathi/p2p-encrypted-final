package com.p2p;
public interface Encryptor {
    byte[] processData(byte[] data, boolean encrypt) throws P2PException;
}