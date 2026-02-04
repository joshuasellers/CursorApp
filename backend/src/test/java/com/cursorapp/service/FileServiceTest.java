package com.cursorapp.service;

import com.cursorapp.model.FileMetadata;
import com.cursorapp.repository.FileMetadataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private FileMetadataRepository repository;

    @Mock
    private FileAnalysisService analysisService;

    @Mock
    private com.cursorapp.service.StorageService storageService;

    private FileService fileService;

    private MultipartFile testFile;

    @BeforeEach
    void setUp() {
        // Manually construct FileService with test upload directory
        fileService = new FileService(repository, analysisService, storageService, "test-uploads");
        testFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello World".getBytes()
        );
    }

    @Test
    void testUploadFile() throws IOException {
        // Given
        FileMetadata savedMetadata = new FileMetadata();
        savedMetadata.setId(1L);
        savedMetadata.setFileName("test-file.txt");
        savedMetadata.setOriginalFileName("test.txt");
        savedMetadata.setFileSize(11L);
        savedMetadata.setUploadDate(LocalDateTime.now());

        when(storageService.store(any())).thenReturn("test-uploads/test-file.txt");
        when(repository.save(any(FileMetadata.class))).thenReturn(savedMetadata);

        // When
        FileMetadata result = fileService.uploadFile(testFile);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(storageService, times(1)).store(any());
        verify(repository, times(1)).save(any(FileMetadata.class));
    }

    @Test
    void testGetAllFiles() {
        // Given
        FileMetadata file1 = new FileMetadata();
        file1.setId(1L);
        FileMetadata file2 = new FileMetadata();
        file2.setId(2L);
        List<FileMetadata> files = Arrays.asList(file1, file2);

        when(repository.findAll()).thenReturn(files);

        // When
        List<FileMetadata> result = fileService.getAllFiles();

        // Then
        assertEquals(2, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void testGetFileById_Success() {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setFileName("test.txt");

        when(repository.findById(1L)).thenReturn(Optional.of(metadata));

        // When
        FileMetadata result = fileService.getFileById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void testGetFileById_NotFound() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(com.cursorapp.exception.ResourceNotFoundException.class, () -> fileService.getFileById(1L));
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void testDeleteFile() throws IOException {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setFileName("test.txt");
        metadata.setStoragePath("test-uploads/test.txt");

        when(repository.findById(1L)).thenReturn(Optional.of(metadata));
        doNothing().when(storageService).delete(anyString());
        doNothing().when(repository).delete(metadata);

        // When
        fileService.deleteFile(1L);

        // Then
        verify(storageService, times(1)).delete("test.txt");
        verify(repository, times(1)).delete(metadata);
    }

    @Test
    void testGetFilePath() {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setFileName("file.txt");
        metadata.setStoragePath("test-uploads/file.txt");

        java.nio.file.Path expectedPath = java.nio.file.Paths.get("test-uploads/file.txt");
        when(repository.findById(1L)).thenReturn(Optional.of(metadata));
        when(storageService.getPath("file.txt")).thenReturn(expectedPath);

        // When
        java.nio.file.Path result = fileService.getFilePath(1L);

        // Then
        assertNotNull(result);
        assertEquals(expectedPath, result);
        verify(repository, times(1)).findById(1L);
        verify(storageService, times(1)).getPath("file.txt");
    }

    @Test
    void testAnalyzeFile() throws IOException {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setFileName("analyze-test.txt");
        metadata.setStoragePath("test-uploads/analyze-test.txt");
        metadata.setOriginalFileName("analyze-test.txt");
        metadata.setMimeType("text/plain");
        metadata.setFileSize(11L);

        Path testFilePath = Path.of("test-uploads/analyze-test.txt");
        when(repository.findById(1L)).thenReturn(Optional.of(metadata));
        when(storageService.load("analyze-test.txt")).thenReturn(testFilePath);

        java.util.Map<String, Object> expectedAnalysis = new java.util.HashMap<>();
        expectedAnalysis.put("fileName", "analyze-test.txt");
        expectedAnalysis.put("fileSize", 11L);
        expectedAnalysis.put("mimeType", "text/plain");

        when(analysisService.analyzeFile(any(Path.class), eq("analyze-test.txt"), eq("text/plain"), eq(11L)))
            .thenReturn(expectedAnalysis);

        // When
        java.util.Map<String, Object> result = fileService.analyzeFile(1L);

        // Then
        assertNotNull(result);
        assertEquals("analyze-test.txt", result.get("fileName"));
        verify(storageService, times(1)).load("analyze-test.txt");
    }

    @Test
    void testAnalyzeFile_FileNotFound() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(com.cursorapp.exception.ResourceNotFoundException.class, () -> fileService.analyzeFile(1L));
    }
}

