package com.p2p;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class FileStorageManager {

    private final File downloadDir;

    public FileStorageManager() {
        this("downloads");
    }

    public FileStorageManager(String downloadDirPath) {
        this.downloadDir = new File(downloadDirPath);
    }

    public FileStorageManager(File downloadDir) {
        this.downloadDir = downloadDir;
    }

    public byte[] readFileBytes(String path) throws P2PException, IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new P2PException("File path cannot be null or empty.");
        }
        File file = new File(path);
        if (!file.exists() || !file.isFile()) {
            throw new P2PException("Source file does not exist: " + path);
        }

        long length = file.length();
        if (length > Integer.MAX_VALUE) {
            throw new P2PException("File is too large to read into byte array: " + path);
        }

        byte[] data = new byte[(int) length];
        try (FileInputStream in = new FileInputStream(file)) {
            int offset = 0;
            int bytesRead;
            while (offset < data.length && (bytesRead = in.read(data, offset, data.length - offset)) != -1) {
                offset += bytesRead;
            }
            if (offset < data.length) {
                throw new IOException("Could not completely read file: " + path);
            }
        } catch (IOException e) {
            throw new P2PException("Error reading file stream: " + e.getMessage(), e);
        }
        return data;
    }

    public void writeFileBytes(String destinationPath, byte[] data) throws P2PException, IOException {
        if (destinationPath == null || destinationPath.trim().isEmpty()) {
            throw new P2PException("Destination path cannot be empty.");
        }
        if (data == null) {
            throw new P2PException("File data cannot be null.");
        }

        File target = new File(destinationPath);
        File parentDir = target.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(data);
            out.flush();
        } catch (IOException e) {
            throw new P2PException("Error writing file stream: " + e.getMessage(), e);
        }
    }

    public File saveFile(String fileName, byte[] data) throws P2PException, IOException {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new P2PException("File name cannot be empty.");
        }
        if (data == null) {
            throw new P2PException("File data cannot be null.");
        }

        if (!downloadDir.exists()) {
            downloadDir.mkdirs();
        }

        String simpleName = new File(fileName).getName();
        File target = getUniqueFile(simpleName);
        writeFileBytes(target.getPath(), data);
        return target;
    }

    private File getUniqueFile(String fileName) {
        File target = new File(downloadDir, fileName);
        if (!target.exists()) {
            return target;
        }

        String base = fileName;
        String ext = "";
        int dot = fileName.lastIndexOf('.');
        if (dot > 0) {
            base = fileName.substring(0, dot);
            ext = fileName.substring(dot);
        }

        int count = 1;
        while (target.exists()) {
            target = new File(downloadDir, base + " (" + count + ")" + ext);
            count++;
        }
        return target;
    }

    public File getDownloadDir() {
        return downloadDir;
    }
}