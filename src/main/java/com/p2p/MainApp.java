package com.p2p;

public class MainApp {
    public static void main(String[] args) {
        System.out.println("[SYSTEM STARTUP] Initializing P2P Messaging Core...");

       
        MessageBuffer sharedBuffer = new MessageBuffer(10);

        
        ApplicationCLI cliInstance = new ApplicationCLI(sharedBuffer);
        Thread cliThread = new Thread(cliInstance, "CLI-Producer-Thread");

        
        Thread consumerThread = new Thread(() -> {
            SecurityEngine security = new SecurityEngine();
            FileStorageManager storage = new FileStorageManager();

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Message msg = sharedBuffer.consume();
                    byte[] decryptedPayload = security.processData(msg.getPayload(), false);

                    if (msg.getType() == MessageType.TEXT) {
                        System.out.println("\n[RECEIVER DISPLAY] Decrypted Message: " + new String(decryptedPayload));
                    } else if (msg.getType() == MessageType.FILE_CHUNK) {
                        storage.saveFile("received_transfer.dat", decryptedPayload);
                        System.out.println("\n[RECEIVER DISPLAY] Decrypted file written to downloads folder.");
                    }
                } catch (InterruptedException e) {
                    System.out.println("[SYSTEM] Consumer thread stopping...");
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("[RECEIVER ERROR]: " + e.getMessage());
                }
            }
        }, "Consumer-Worker-Thread");

        
        consumerThread.setDaemon(true); 
        consumerThread.start();
        cliThread.start();

        try {
            cliThread.join();
            System.out.println("[SYSTEM SHUTDOWN] P2P System closed successfully.");
        } catch (InterruptedException e) {
            System.err.println("[SYSTEM ERROR] Main thread interrupted: " + e.getMessage());
        }
    }
}