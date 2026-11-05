package com.p2p;

import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class SecurityEngine implements Encryptor {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private static final byte[] SHARED_KEY_BYTES = new byte[] {
        0x2b, 0x7e, 0x15, 0x16, 0x28, (byte) 0xae, (byte) 0xd2, (byte) 0xa6,
        (byte) 0xab, (byte) 0xf7, 0x15, (byte) 0x88, 0x09, (byte) 0xcf, 0x4f, 0x3c
    };

    private final SecretKey secretKey;
    private final SecureRandom secureRandom;

    public SecurityEngine() {
        this.secretKey = new SecretKeySpec(SHARED_KEY_BYTES, "AES");
        this.secureRandom = new SecureRandom();
    }

    @Override
    public byte[] processData(byte[] data, boolean encrypt) throws P2PException {
        if (data == null || data.length == 0) {
            throw new P2PException("Input data cannot be null or empty.");
        }

        if (encrypt) {
            return encrypt(data);
        } else {
            return decrypt(data);
        }
    }

    private byte[] encrypt(byte[] plainText) throws P2PException {
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

            byte[] cipherTextWithTag = cipher.doFinal(plainText);

            byte[] compoundPayload = new byte[iv.length + cipherTextWithTag.length];
            System.arraycopy(iv, 0, compoundPayload, 0, iv.length);
            System.arraycopy(cipherTextWithTag, 0, compoundPayload, iv.length, cipherTextWithTag.length);

            return compoundPayload;
        } catch (Exception e) {
            throw new P2PException("Encryption failure: " + e.getMessage(), e);
        }
    }

    private byte[] decrypt(byte[] compoundPayload) throws P2PException {
        if (compoundPayload.length < IV_LENGTH_BYTES + (TAG_LENGTH_BITS / 8)) {
            throw new P2PException("Payload too short to be a valid encrypted message.");
        }

        try {
            byte[] iv = Arrays.copyOfRange(compoundPayload, 0, IV_LENGTH_BYTES);

            int cipherTextLength = compoundPayload.length - IV_LENGTH_BYTES;
            byte[] cipherTextWithTag = new byte[cipherTextLength];
            System.arraycopy(compoundPayload, IV_LENGTH_BYTES, cipherTextWithTag, 0, cipherTextLength);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

            return cipher.doFinal(cipherTextWithTag);
        } catch (AEADBadTagException e) {
            throw new P2PException("Message integrity check failed - data was tampered with!", e);
        } catch (Exception e) {
            throw new P2PException("Decryption failure: " + e.getMessage(), e);
        }
    }
}