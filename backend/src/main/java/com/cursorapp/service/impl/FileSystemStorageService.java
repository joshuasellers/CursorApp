package com.cursorapp.service.impl;

import com.cursorapp.service.StorageService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * File system implementation of StorageService.
 * Stores files on the local filesystem.
 */
@Service
public class FileSystemStorageService implements StorageService {
    
    private final String uploadDir;
    
    public FileSystemStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadDir = uploadDir;
    }
    
    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create upload directory: " + uploadDir, e);
        }
    }
    
    @Override
    public String store(MultipartFile file, String fileName) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store empty file");
        }
        
        Path destinationPath = Paths.get(uploadDir).resolve(fileName).normalize();
        
        // Security check: ensure the destination is within the upload directory
        Path uploadPath = Paths.get(uploadDir).normalize();
        if (!destinationPath.startsWith(uploadPath)) {
            throw new IOException("Cannot store file outside upload directory");
        }
        
        Files.copy(file.getInputStream(), destinationPath, StandardCopyOption.REPLACE_EXISTING);
        return destinationPath.toString();
    }
    
    @Override
    public String store(MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        String uniqueFileName = UUID.randomUUID().toString() + extension;
        return store(file, uniqueFileName);
    }
    
    @Override
    public Path getPath(String fileName) {
        return Paths.get(uploadDir).resolve(fileName).normalize();
    }
    
    @Override
    public Path load(String fileName) throws IOException {
        Path path = getPath(fileName);
        if (!Files.exists(path) || !Files.isReadable(path)) {
            throw new IOException("File not found or not readable: " + fileName);
        }
        return path;
    }
    
    @Override
    public void delete(String fileName) throws IOException {
        Path path = getPath(fileName);
        if (Files.exists(path)) {
            Files.delete(path);
        }
    }
    
    @Override
    public boolean exists(String fileName) {
        return Files.exists(getPath(fileName));
    }
    
    @Override
    public String getStorageBasePath() {
        return uploadDir;
    }
}

