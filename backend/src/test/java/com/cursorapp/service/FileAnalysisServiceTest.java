package com.cursorapp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FileAnalysisServiceTest {

    private FileAnalysisService analysisService;

    @BeforeEach
    void setUp() {
        analysisService = new FileAnalysisService();
    }

    @Test
    void testAnalyzeTextFile() throws IOException {
        // Given
        MultipartFile textFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello World\nThis is a test\nWith three lines".getBytes()
        );

        // When
        Map<String, Object> analysis = analysisService.analyzeFile(textFile);

        // Then
        assertNotNull(analysis);
        assertEquals("test.txt", analysis.get("fileName"));
        assertNotNull(analysis.get("fileSize"));
        assertEquals("text/plain", analysis.get("mimeType"));
        assertEquals(3, analysis.get("lineCount"));
        assertTrue((Integer) analysis.get("wordCount") > 0);
        assertTrue((Integer) analysis.get("characterCount") > 0);
        assertEquals("text", analysis.get("contentType"));
    }

    @Test
    void testAnalyzeImageFile() throws IOException {
        // Given
        byte[] imageBytes = new byte[]{1, 2, 3, 4, 5};
        MultipartFile imageFile = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                imageBytes
        );

        // When
        Map<String, Object> analysis = analysisService.analyzeFile(imageFile);

        // Then
        assertNotNull(analysis);
        assertEquals("test.jpg", analysis.get("fileName"));
        assertEquals("image/jpeg", analysis.get("mimeType"));
        assertEquals("image", analysis.get("contentType"));
        assertEquals("jpg", analysis.get("imageFormat"));
    }

    @Test
    void testAnalyzeFile_FileExtension() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "PDF content".getBytes()
        );

        // When
        Map<String, Object> analysis = analysisService.analyzeFile(file);

        // Then
        assertNotNull(analysis);
        assertEquals("pdf", analysis.get("fileExtension"));
    }
}

