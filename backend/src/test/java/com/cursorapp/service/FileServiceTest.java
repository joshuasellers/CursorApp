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

    private FileService fileService;

    private MultipartFile testFile;

    @BeforeEach
    void setUp() {
        // Manually construct FileService with test upload directory
        fileService = new FileService(repository, analysisService, "test-uploads");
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

        when(repository.save(any(FileMetadata.class))).thenReturn(savedMetadata);

        // When
        FileMetadata result = fileService.uploadFile(testFile);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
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
        assertThrows(RuntimeException.class, () -> fileService.getFileById(1L));
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void testDeleteFile() throws IOException {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setStoragePath("test-uploads/test.txt");

        when(repository.findById(1L)).thenReturn(Optional.of(metadata));
        doNothing().when(repository).delete(metadata);

        // Create test directory and file
        Path testDir = Path.of("test-uploads");
        Files.createDirectories(testDir);
        Path testFile = testDir.resolve("test.txt");
        Files.createFile(testFile);

        // When
        fileService.deleteFile(1L);

        // Then
        verify(repository, times(1)).delete(metadata);
        
        // Cleanup - delete file first, then directory
        try {
            Files.deleteIfExists(testFile);
            // Only delete directory if it's empty
            if (Files.exists(testDir)) {
                try {
                    Files.delete(testDir);
                } catch (java.nio.file.DirectoryNotEmptyException e) {
                    // Directory not empty, that's okay - FileService might have created files
                    // Just delete any remaining files
                    Files.walk(testDir)
                        .sorted(java.util.Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException ignored) {
                            }
                        });
                }
            }
        } catch (IOException e) {
            // Ignore cleanup errors
        }
    }

    @Test
    void testGetFilePath() {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setStoragePath("test-uploads/file.txt");

        when(repository.findById(1L)).thenReturn(Optional.of(metadata));

        // When
        java.nio.file.Path result = fileService.getFilePath(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.toString().contains("file.txt"));
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void testAnalyzeFile() throws IOException {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        metadata.setStoragePath("test-uploads/analyze-test.txt");
        metadata.setOriginalFileName("analyze-test.txt");
        metadata.setMimeType("text/plain");
        metadata.setFileSize(11L);

        when(repository.findById(1L)).thenReturn(Optional.of(metadata));

        // Create test file
        Path testDir = Path.of("test-uploads");
        Files.createDirectories(testDir);
        Path testFile = testDir.resolve("analyze-test.txt");
        Files.write(testFile, "Hello World".getBytes());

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

        // Cleanup
        try {
            Files.deleteIfExists(testFile);
            Files.deleteIfExists(testDir);
        } catch (IOException e) {
            // Ignore cleanup errors
        }
    }

    @Test
    void testAnalyzeFile_FileNotFound() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> fileService.analyzeFile(1L));
    }
}

