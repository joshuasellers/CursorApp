package com.cursorapp.api.rest;

import com.cursorapp.dto.response.ApiResponse;
import com.cursorapp.dto.response.FileAnalysisResponse;
import com.cursorapp.dto.response.FileMetadataResponse;
import com.cursorapp.dto.response.FileUploadResponse;
import com.cursorapp.mapper.FileMapper;
import com.cursorapp.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class FileController {

    private final FileService fileService;
    private final FileMapper fileMapper;

    public FileController(FileService fileService, FileMapper fileMapper) {
        this.fileService = fileService;
        this.fileMapper = fileMapper;
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("File is empty or not provided", "FILE_EMPTY"));
            }
        
        try {
            var metadata = fileService.uploadFile(file);
            FileUploadResponse response = fileMapper.toUploadResponse(metadata);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "File uploaded successfully"));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to upload file: " + e.getMessage(), "UPLOAD_FAILED"));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FileMetadataResponse>>> getAllFiles() {
        List<FileMetadataResponse> files = fileService.getAllFiles().stream()
                .map(fileMapper::toMetadataResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(files, "Files retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FileAnalysisResponse>> getFileById(@PathVariable Long id) {
        try {
            var metadata = fileService.getFileById(id);
            Map<String, Object> analysis = fileService.analyzeFile(id);
            FileMetadataResponse metadataResponse = fileMapper.toMetadataResponse(metadata);
            FileAnalysisResponse response = new FileAnalysisResponse(metadataResponse, analysis);
            return ResponseEntity.ok(ApiResponse.success(response, "File retrieved successfully"));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to analyze file: " + e.getMessage(), "ANALYSIS_FAILED"));
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        try {
            Path filePath = fileService.getFilePath(id);
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                var metadata = fileService.getFileById(id);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(metadata.getMimeType()))
                        .header(HttpHeaders.CONTENT_DISPOSITION, 
                                "attachment; filename=\"" + metadata.getOriginalFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@PathVariable Long id) {
        try {
            fileService.deleteFile(id);
            return ResponseEntity.ok(ApiResponse.success(null, "File deleted successfully"));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to delete file: " + e.getMessage(), "DELETE_FAILED"));
        }
    }
}

