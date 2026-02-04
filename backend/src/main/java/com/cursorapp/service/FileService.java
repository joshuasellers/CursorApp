package com.cursorapp.service;

import com.cursorapp.exception.ResourceNotFoundException;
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
import java.util.Optional;

@Service
public class FileService implements BaseService<FileMetadata> {

    private final FileMetadataRepository repository;
    private final FileAnalysisService analysisService;
    private final StorageService storageService;
    private final String uploadDir;

    public FileService(FileMetadataRepository repository, 
                      FileAnalysisService analysisService,
                      StorageService storageService,
                      @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.repository = repository;
        this.analysisService = analysisService;
        this.storageService = storageService;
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
        // Directory creation is now handled by StorageService
        // This method kept for backward compatibility
    }

    // BaseService implementation
    @Override
    public FileMetadata create(FileMetadata entity) {
        return repository.save(entity);
    }

    @Override
    public List<FileMetadata> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<FileMetadata> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public FileMetadata getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File", id));
    }

    @Override
    public FileMetadata update(Long id, FileMetadata entity) {
        FileMetadata existing = getById(id);
        // Update fields (preserve file-specific fields)
        existing.setOriginalFileName(entity.getOriginalFileName());
        existing.setFileType(entity.getFileType());
        existing.setFileSize(entity.getFileSize());
        existing.setMimeType(entity.getMimeType());
        return repository.save(existing);
    }

    @Override
    public void delete(Long id) {
        FileMetadata metadata = getById(id);
        try {
            storageService.delete(metadata.getFileName());
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file from storage", e);
        }
        repository.delete(metadata);
    }

    @Override
    public boolean exists(Long id) {
        return repository.existsById(id);
    }

    // File-specific methods
    public FileMetadata uploadFile(MultipartFile file) throws IOException {
        // Store file using StorageService
        String storagePath = storageService.store(file);
        String fileName = Path.of(storagePath).getFileName().toString();

        // Create and save metadata
        FileMetadata metadata = new FileMetadata();
        metadata.setFileName(fileName);
        metadata.setOriginalFileName(file.getOriginalFilename());
        String fileExtension = extractFileExtension(file.getOriginalFilename());
        metadata.setFileType(fileExtension.isEmpty() ? "unknown" : fileExtension);
        metadata.setFileSize(file.getSize());
        metadata.setUploadDate(LocalDateTime.now());
        metadata.setStoragePath(storagePath);
        metadata.setMimeType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        
        // Ensure timestamps are set (JPA auditing should handle this, but set as fallback)
        LocalDateTime now = LocalDateTime.now();
        metadata.setCreatedAt(now);
        metadata.setUpdatedAt(now);

        return repository.save(metadata);
    }

    public List<FileMetadata> getAllFiles() {
        return repository.findAll();
    }

    public FileMetadata getFileById(Long id) {
        return getById(id);
    }

    public java.nio.file.Path getFilePath(Long id) {
        FileMetadata metadata = getFileById(id);
        return storageService.getPath(metadata.getFileName());
    }

    public void deleteFile(Long id) throws IOException {
        delete(id);
    }

    private String extractFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    public Map<String, Object> analyzeFile(Long id) throws IOException {
        FileMetadata metadata = getFileById(id);
        Path filePath = storageService.load(metadata.getFileName());
        
        // Use the Path-based analysis method
        return analysisService.analyzeFile(
            filePath,
            metadata.getOriginalFileName(),
            metadata.getMimeType(),
            metadata.getFileSize()
        );
    }
}

