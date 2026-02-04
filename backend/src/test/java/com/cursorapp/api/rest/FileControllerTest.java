package com.cursorapp.api.rest;

import com.cursorapp.dto.response.FileMetadataResponse;
import com.cursorapp.dto.response.FileUploadResponse;
import com.cursorapp.mapper.FileMapper;
import com.cursorapp.model.FileMetadata;
import com.cursorapp.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = {FileController.class},
    includeFilters = {
        @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE,
            classes = {com.cursorapp.exception.GlobalExceptionHandler.class}
        ),
        @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE,
            classes = {com.cursorapp.config.WebConfig.class}
        )
    },
    excludeAutoConfiguration = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class
    },
    excludeFilters = {
        @ComponentScan.Filter(
            type = FilterType.REGEX,
            pattern = "com\\.cursorapp\\.service\\.impl\\..*"
        ),
        @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE,
            classes = {
                com.cursorapp.service.FileService.class,
                com.cursorapp.config.JpaAuditingConfig.class
            }
        ),
        @ComponentScan.Filter(
            type = FilterType.REGEX,
            pattern = "com\\.cursorapp\\.config\\.JpaAuditingConfig"
        )
    }
)
@Import(FileControllerTestConfig.class)
@TestPropertySource(properties = {
    "app.upload.dir=test-uploads"
})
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
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.fileName").value("test.txt"));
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
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value(1L))
                .andExpect(jsonPath("$.data[1].id").value(2L));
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
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.metadata.id").value(1L))
                .andExpect(jsonPath("$.data.analysis.wordCount").value(10));
    }

    @Test
    void testDeleteFile() throws Exception {
        // Given - deleteFile throws IOException, but controller catches it
        doNothing().when(fileService).deleteFile(anyLong());

        // When & Then
        mockMvc.perform(delete("/api/files/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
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

        // When & Then - Controller returns ApiResponse with error
        mockMvc.perform(multipart("/api/files/upload")
                        .file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").exists());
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
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testGetFileById_NotFound() throws Exception {
        // Given
        when(fileService.getFileById(1L)).thenThrow(new com.cursorapp.exception.ResourceNotFoundException("File", 1L));

        // When & Then
        mockMvc.perform(get("/api/files/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Resource Not Found"));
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
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testDownloadFile_NotFound() throws Exception {
        // Given
        when(fileService.getFilePath(1L)).thenThrow(new com.cursorapp.exception.ResourceNotFoundException("File", 1L));

        // When & Then
        mockMvc.perform(get("/api/files/1/download"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Resource Not Found"));
    }

    @Test
    void testDeleteFile_NotFound() throws Exception {
        // Given - deleteFile calls getFileById internally, which throws ResourceNotFoundException
        doThrow(new com.cursorapp.exception.ResourceNotFoundException("File", 1L)).when(fileService).deleteFile(anyLong());

        // When & Then - The global exception handler catches ResourceNotFoundException and returns 404
        mockMvc.perform(delete("/api/files/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Resource Not Found"));
    }

    @Test
    void testDeleteFile_IOException() throws Exception {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setId(1L);
        when(fileService.getFileById(1L)).thenReturn(metadata);
        doThrow(new IOException("Delete failed")).when(fileService).deleteFile(anyLong());

        // When & Then
        mockMvc.perform(delete("/api/files/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false));
    }
}

