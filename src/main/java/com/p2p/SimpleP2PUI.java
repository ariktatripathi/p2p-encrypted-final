package com.p2p;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class SimpleP2PUI extends JFrame {
    private final MessageBuffer buffer = new MessageBuffer(10);
    private final SecurityEngine security = new SecurityEngine();
    private final FileStorageManager storage = new FileStorageManager();
    
    // Separate text areas for Sender and Receiver
    private final JTextArea sentArea = new JTextArea();
    private final JTextArea receivedArea = new JTextArea();

    public SimpleP2PUI() {
        setTitle("P2P Encrypted Messenger & File Transfer");
        setSize(700, 450); // Widened slightly to accommodate the split screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Setup Sender Area (Left)
        sentArea.setEditable(false);
        JScrollPane sentScroll = new JScrollPane(sentArea);
        sentScroll.setBorder(BorderFactory.createTitledBorder("Sender Activity (Left)"));

        // Setup Receiver Area (Right)
        receivedArea.setEditable(false);
        JScrollPane receivedScroll = new JScrollPane(receivedArea);
        receivedScroll.setBorder(BorderFactory.createTitledBorder("Receiver Activity (Right)"));

        // Split the screen 50/50
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sentScroll, receivedScroll);
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);

        // Input Panel (Text + Buttons)
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JTextField msgField = new JTextField();
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JButton sendBtn = new JButton("Send Text");
        JButton fileBtn = new JButton("Send File");
        
        buttonPanel.add(sendBtn);
        buttonPanel.add(fileBtn);

        inputPanel.add(msgField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Add some padding around the input area
        inputPanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 5, 5));
        add(inputPanel, BorderLayout.SOUTH);

        // Send Text Action
        sendBtn.addActionListener(e -> {
            String text = msgField.getText().trim();
            if (!text.isEmpty()) {
                try {
                    byte[] encrypted = security.processData(text.getBytes(), true);
                    buffer.produce(new Message(MessageType.TEXT, "User-CLI", encrypted));
                    
                    // Append ONLY to the Sender area
                    sentArea.append("[Sent Message]: " + text + "\n");
                    msgField.setText("");
                } catch (Exception ex) {
                    sentArea.append("[Error]: " + ex.getMessage() + "\n");
                }
            }
        });

        // Send File Action
        fileBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                try {
                    byte[] rawBytes = storage.readFileBytes(selectedFile.getAbsolutePath());
                    byte[] encryptedPayload = security.processData(rawBytes, true);
                    
                    buffer.produce(new Message(MessageType.FILE_CHUNK, "User-CLI", encryptedPayload));
                    
                    // Append ONLY to the Sender area
                    sentArea.append("[Sent File]: " + selectedFile.getName() + "\n");
                } catch (Exception ex) {
                    sentArea.append("[File Error]: " + ex.getMessage() + "\n");
                }
            }
        });

        // Receiver Thread
        new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Message msg = buffer.consume();
                    byte[] decrypted = security.processData(msg.getPayload(), false);
                    
                    if (msg.getType() == MessageType.TEXT) {
                        SwingUtilities.invokeLater(() -> 
                            // Append ONLY to the Receiver area
                            receivedArea.append("[Received Message]: " + new String(decrypted) + "\n")
                        );
                    } else if (msg.getType() == MessageType.FILE_CHUNK) {
                        storage.saveFile("received_file.jpg", decrypted);
                        SwingUtilities.invokeLater(() -> 
                            // Append ONLY to the Receiver area
                            receivedArea.append("[Received File]: Saved to downloads/received_file.jpg\n")
                        );
                    }
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> 
                        receivedArea.append("[Decryption/Storage Error]: " + ex.getMessage() + "\n")
                    );
                }
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimpleP2PUI().setVisible(true));
    }
}