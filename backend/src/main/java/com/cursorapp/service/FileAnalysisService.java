package com.cursorapp.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Service
public class FileAnalysisService {

    public Map<String, Object> analyzeFile(MultipartFile file) throws IOException {
        Map<String, Object> analysis = new HashMap<>();
        
        // Basic metadata
        analysis.put("fileName", file.getOriginalFilename());
        analysis.put("fileSize", file.getSize());
        analysis.put("mimeType", file.getContentType());
        analysis.put("fileExtension", getFileExtension(file.getOriginalFilename()));
        
        // Content analysis based on file type
        String contentType = file.getContentType();
        if (contentType != null) {
            if (contentType.startsWith("text/")) {
                analyzeTextFile(file, analysis);
            } else if (contentType.startsWith("image/")) {
                analyzeImageFile(file, analysis);
            }
        }
        
        return analysis;
    }

    public Map<String, Object> analyzeFile(Path filePath, String originalFileName, String mimeType, long fileSize) throws IOException {
        Map<String, Object> analysis = new HashMap<>();
        
        // Basic metadata
        analysis.put("fileName", originalFileName);
        analysis.put("fileSize", fileSize);
        analysis.put("mimeType", mimeType);
        analysis.put("fileExtension", getFileExtension(originalFileName));
        
        // Content analysis based on file type
        if (mimeType != null) {
            if (mimeType.startsWith("text/")) {
                analyzeTextFile(filePath, analysis);
            } else if (mimeType.startsWith("image/")) {
                analyzeImageFile(originalFileName, analysis);
            }
        }
        
        return analysis;
    }

    private void analyzeTextFile(MultipartFile file, Map<String, Object> analysis) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            
            int lineCount = 0;
            int wordCount = 0;
            int charCount = 0;
            String line;
            
            while ((line = reader.readLine()) != null) {
                lineCount++;
                charCount += line.length();
                String[] words = line.trim().split("\\s+");
                if (!line.trim().isEmpty()) {
                    wordCount += words.length;
                }
            }
            
            analysis.put("lineCount", lineCount);
            analysis.put("wordCount", wordCount);
            analysis.put("characterCount", charCount);
            analysis.put("contentType", "text");
        }
    }

    private void analyzeTextFile(Path filePath, Map<String, Object> analysis) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            
            int lineCount = 0;
            int wordCount = 0;
            int charCount = 0;
            String line;
            
            while ((line = reader.readLine()) != null) {
                lineCount++;
                charCount += line.length();
                String[] words = line.trim().split("\\s+");
                if (!line.trim().isEmpty()) {
                    wordCount += words.length;
                }
            }
            
            analysis.put("lineCount", lineCount);
            analysis.put("wordCount", wordCount);
            analysis.put("characterCount", charCount);
            analysis.put("contentType", "text");
        }
    }

    private void analyzeImageFile(MultipartFile file, Map<String, Object> analysis) {
        analysis.put("contentType", "image");
        analysis.put("imageFormat", getFileExtension(file.getOriginalFilename()));
        // Note: For actual image dimensions, you would need a library like ImageIO
        // For now, we'll just identify it as an image
    }

    private void analyzeImageFile(String originalFileName, Map<String, Object> analysis) {
        analysis.put("contentType", "image");
        analysis.put("imageFormat", getFileExtension(originalFileName));
        // Note: For actual image dimensions, you would need a library like ImageIO
        // For now, we'll just identify it as an image
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}

