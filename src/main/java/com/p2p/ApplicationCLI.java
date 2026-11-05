package com.p2p;

import java.io.IOException;
import java.util.Scanner;

public class ApplicationCLI implements Runnable {
    private final MessageBuffer buffer;
    private final SecurityEngine securityEngine;
    private final FileStorageManager storageManager;
    private boolean running;

    public ApplicationCLI(MessageBuffer buffer) {
        this.buffer = buffer;
        this.securityEngine = new SecurityEngine();
        this.storageManager = new FileStorageManager();
        this.running = true;
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=============================================");
        System.out.println("  CSC2104 P2P Encrypted Messaging & File CLI  ");
        System.out.println("=============================================");

        while (running && !Thread.currentThread().isInterrupted()) {
            printMenu();
            System.out.print("Select an option (1-3): ");

            if (!scanner.hasNextInt()) {
                System.out.println("\n[CLI WARNING] Invalid input. Please enter a number (1-3).");
                scanner.nextLine();
                continue;
            }

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    handleTextMessage(scanner);
                    break;
                case 2:
                    handleFileTransfer(scanner);
                    break;
                case 3:
                    System.out.println("\n[CLI] Exiting Application CLI thread...");
                    running = false;
                    break;
                default:
                    System.out.println("\n[CLI WARNING] Option out of range. Choose 1, 2, or 3.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. Send Encrypted Text Message");
        System.out.println("2. Read, Encrypt & Queue Local File");
        System.out.println("3. Exit Terminal CLI");
    }

    private void handleTextMessage(Scanner scanner) {
        try {
            System.out.print("\nEnter your text message: ");
            String textInput = scanner.nextLine();

            if (textInput.trim().isEmpty()) {
                System.out.println("[CLI WARNING] Message cannot be empty.");
                return;
            }

            byte[] plainBytes = textInput.getBytes();
            byte[] encryptedPayload = securityEngine.processData(plainBytes, true);

            Message msg = new Message(MessageType.TEXT, "User-CLI", encryptedPayload);
            buffer.produce(msg);
            System.out.println("[CLI SUCCESS] Text message queued into buffer.");

        } catch (P2PException e) {
            System.err.println("[CLI ERROR - P2P Engine]: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("[CLI ERROR] Produce interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    private void handleFileTransfer(Scanner scanner) {
        try {
            System.out.print("\nEnter path of file to process: ");
            String filePath = scanner.nextLine().trim();

            byte[] rawFileBytes = storageManager.readFileBytes(filePath);
            byte[] encryptedFilePayload = securityEngine.processData(rawFileBytes, true);

            Message msg = new Message(MessageType.FILE_CHUNK, "User-CLI", encryptedFilePayload);
            buffer.produce(msg);
            System.out.println("[CLI SUCCESS] File bytes read, encrypted, and queued into buffer.");

        } catch (IOException e) {
            System.err.println("[CLI ERROR - File I/O]: Could not read file - " + e.getMessage());
        } catch (P2PException e) {
            System.err.println("[CLI ERROR - P2P Engine]: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("[CLI ERROR] Produce interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}