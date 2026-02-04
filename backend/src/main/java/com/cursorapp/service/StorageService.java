package com.cursorapp.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Interface for file storage operations.
 * Allows swapping storage implementations (filesystem, S3, etc.) without changing business logic.
 */
public interface StorageService {
    
    /**
     * Store a file and return the storage path.
     * @param file The file to store
     * @param fileName The desired file name (can include directory structure)
     * @return The path where the file was stored
     * @throws IOException if storage fails
     */
    String store(MultipartFile file, String fileName) throws IOException;
    
    /**
     * Store a file with auto-generated unique name.
     * @param file The file to store
     * @return The path where the file was stored
     * @throws IOException if storage fails
     */
    String store(MultipartFile file) throws IOException;
    
    /**
     * Get the path to a stored file.
     * @param fileName The file name or identifier
     * @return The Path to the file
     */
    Path getPath(String fileName);
    
    /**
     * Load a file as a resource.
     * @param fileName The file name or identifier
     * @return The Path to the file
     * @throws IOException if file not found or cannot be read
     */
    Path load(String fileName) throws IOException;
    
    /**
     * Delete a file.
     * @param fileName The file name or identifier
     * @throws IOException if deletion fails
     */
    void delete(String fileName) throws IOException;
    
    /**
     * Check if a file exists.
     * @param fileName The file name or identifier
     * @return true if file exists, false otherwise
     */
    boolean exists(String fileName);
    
    /**
     * Get the base storage directory/path.
     * @return The base storage path
     */
    String getStorageBasePath();
}

