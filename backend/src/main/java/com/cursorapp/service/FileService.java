package com.cursorapp.service;

import com.cursorapp.model.FileMetadata;
import com.cursorapp.repository.FileMetadataRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FileService {

    private final FileMetadataRepository repository;
    private final FileAnalysisService analysisService;
    private final String uploadDir;

    public FileService(FileMetadataRepository repository, 
                      FileAnalysisService analysisService,
                      @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.repository = repository;
        this.analysisService = analysisService;
        this.uploadDir = uploadDir;
        createUploadDirectory();
    }

    @PostConstruct
    public void cleanupOnStartup() {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (Files.exists(uploadPath)) {
                Files.walk(uploadPath)
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            // Log warning but continue with other files
                            System.err.println("Warning: Failed to delete file: " + path + " - " + e.getMessage());
                        }
                    });
            }
        } catch (IOException e) {
            // Log error but don't fail startup
            System.err.println("Warning: Failed to cleanup uploads directory on startup: " + e.getMessage());
        }
    }

    private void createUploadDirectory() {
        try {
            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create upload directory", e);
        }
    }

    public FileMetadata uploadFile(MultipartFile file) throws IOException {
        // Generate unique file name
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName != null && originalFileName.contains(".") 
            ? originalFileName.substring(originalFileName.lastIndexOf(".")) 
            : "";
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
        String storagePath = uploadDir + "/" + uniqueFileName;

        // Save file to filesystem
        Path filePath = Paths.get(storagePath);
        Files.copy(file.getInputStream(), filePath);

        // Create and save metadata
        FileMetadata metadata = new FileMetadata();
        metadata.setFileName(uniqueFileName);
        metadata.setOriginalFileName(originalFileName);
        metadata.setFileType(fileExtension.isEmpty() ? "unknown" : fileExtension.substring(1));
        metadata.setFileSize(file.getSize());
        metadata.setUploadDate(LocalDateTime.now());
        metadata.setStoragePath(storagePath);
        metadata.setMimeType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");

        return repository.save(metadata);
    }

    public List<FileMetadata> getAllFiles() {
        return repository.findAll();
    }

    public FileMetadata getFileById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + id));
    }

    public java.nio.file.Path getFilePath(Long id) {
        FileMetadata metadata = getFileById(id);
        return Paths.get(metadata.getStoragePath());
    }

    public void deleteFile(Long id) throws IOException {
        FileMetadata metadata = getFileById(id);
        Path filePath = Paths.get(metadata.getStoragePath());
        Files.deleteIfExists(filePath);
        repository.delete(metadata);
    }

    public Map<String, Object> analyzeFile(Long id) throws IOException {
        FileMetadata metadata = getFileById(id);
        Path filePath = Paths.get(metadata.getStoragePath());
        
        // Use the Path-based analysis method
        return analysisService.analyzeFile(
            filePath,
            metadata.getOriginalFileName(),
            metadata.getMimeType(),
            metadata.getFileSize()
        );
    }
}

