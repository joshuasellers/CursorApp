package com.cursorapp.api.rest;

import com.cursorapp.dto.response.FileMetadataResponse;
import com.cursorapp.dto.response.FileUploadResponse;
import com.cursorapp.mapper.FileMapper;
import com.cursorapp.model.FileMetadata;
import com.cursorapp.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FileController.class)
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileService fileService;

    @MockBean
    private FileMapper fileMapper;

    @Test
    void testUploadFile() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello World".getBytes()
        );

        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setFileName("test.txt");
        metadata.setOriginalFileName("test.txt");

        FileUploadResponse response = new FileUploadResponse();
        response.setId(1L);
        response.setFileName("test.txt");

        when(fileService.uploadFile(any())).thenReturn(metadata);
        when(fileMapper.toUploadResponse(metadata)).thenReturn(response);

        // When & Then
        mockMvc.perform(multipart("/api/files/upload")
                        .file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.fileName").value("test.txt"));
    }

    @Test
    void testGetAllFiles() throws Exception {
        // Given
        FileMetadata file1 = new FileMetadata();
        file1.setId(1L);
        file1.setFileName("file1.txt");

        FileMetadata file2 = new FileMetadata();
        file2.setId(2L);
        file2.setFileName("file2.txt");

        List<FileMetadata> files = Arrays.asList(file1, file2);

        FileMetadataResponse response1 = new FileMetadataResponse();
        response1.setId(1L);
        response1.setFileName("file1.txt");

        FileMetadataResponse response2 = new FileMetadataResponse();
        response2.setId(2L);
        response2.setFileName("file2.txt");

        when(fileService.getAllFiles()).thenReturn(files);
        when(fileMapper.toMetadataResponse(file1)).thenReturn(response1);
        when(fileMapper.toMetadataResponse(file2)).thenReturn(response2);

        // When & Then
        mockMvc.perform(get("/api/files"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));
    }

    @Test
    void testGetFileById() throws Exception {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setFileName("test.txt");

        FileMetadataResponse metadataResponse = new FileMetadataResponse();
        metadataResponse.setId(1L);
        metadataResponse.setFileName("test.txt");

        when(fileService.getFileById(1L)).thenReturn(metadata);
        when(fileService.analyzeFile(1L)).thenReturn(java.util.Map.of("wordCount", 10));
        when(fileMapper.toMetadataResponse(metadata)).thenReturn(metadataResponse);

        // When & Then
        mockMvc.perform(get("/api/files/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metadata.id").value(1L))
                .andExpect(jsonPath("$.analysis.wordCount").value(10));
    }

    @Test
    void testDeleteFile() throws Exception {
        // Given
        when(fileService.getFileById(1L)).thenReturn(new FileMetadata());

        // When & Then
        mockMvc.perform(delete("/api/files/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testUploadFile_EmptyFile() throws Exception {
        // Given
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.txt",
                "text/plain",
                new byte[0]
        );

        // When & Then
        mockMvc.perform(multipart("/api/files/upload")
                        .file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("File is empty or not provided"));
    }

    @Test
    void testUploadFile_IOException() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello World".getBytes()
        );

        when(fileService.uploadFile(any())).thenThrow(new IOException("File system error"));

        // When & Then
        mockMvc.perform(multipart("/api/files/upload")
                        .file(file))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testGetFileById_NotFound() throws Exception {
        // Given
        when(fileService.getFileById(1L)).thenThrow(new RuntimeException("File not found"));

        // When & Then
        mockMvc.perform(get("/api/files/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetFileById_IOException() throws Exception {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setFileName("test.txt");

        FileMetadataResponse metadataResponse = new FileMetadataResponse();
        metadataResponse.setId(1L);

        when(fileService.getFileById(1L)).thenReturn(metadata);
        when(fileService.analyzeFile(1L)).thenThrow(new IOException("Analysis error"));
        when(fileMapper.toMetadataResponse(metadata)).thenReturn(metadataResponse);

        // When & Then
        mockMvc.perform(get("/api/files/1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testDownloadFile_NotFound() throws Exception {
        // Given
        when(fileService.getFilePath(1L)).thenThrow(new RuntimeException("File not found"));

        // When & Then
        mockMvc.perform(get("/api/files/1/download"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteFile_NotFound() throws Exception {
        // Given - deleteFile calls getFileById internally, which throws RuntimeException
        doThrow(new RuntimeException("File not found")).when(fileService).deleteFile(1L);

        // When & Then - The controller catches RuntimeException and returns 404
        mockMvc.perform(delete("/api/files/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteFile_IOException() throws Exception {
        // Given
        FileMetadata metadata = new FileMetadata();
        when(fileService.getFileById(1L)).thenReturn(metadata);
        doThrow(new IOException("Delete failed")).when(fileService).deleteFile(1L);

        // When & Then
        mockMvc.perform(delete("/api/files/1"))
                .andExpect(status().isInternalServerError());
    }
}

