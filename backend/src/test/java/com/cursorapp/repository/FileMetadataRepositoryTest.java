package com.cursorapp.repository;

import com.cursorapp.model.FileMetadata;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@EnableJpaAuditing
class FileMetadataRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FileMetadataRepository repository;

    @Test
    void testSaveAndFindById() {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setFileName("test.txt");
        metadata.setOriginalFileName("test.txt");
        metadata.setFileType("txt");
        metadata.setFileSize(100L);
        metadata.setUploadDate(LocalDateTime.now());
        metadata.setStoragePath("uploads/test.txt");
        metadata.setMimeType("text/plain");

        // When
        FileMetadata saved = repository.save(metadata);
        Optional<FileMetadata> found = repository.findById(saved.getId());

        // Then
        assertTrue(found.isPresent());
        assertEquals("test.txt", found.get().getFileName());
    }

    @Test
    void testFindByFileName() {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setFileName("unique.txt");
        metadata.setOriginalFileName("original.txt");
        metadata.setFileType("txt");
        metadata.setFileSize(100L);
        metadata.setUploadDate(LocalDateTime.now());
        metadata.setStoragePath("uploads/unique.txt");
        metadata.setMimeType("text/plain");

        entityManager.persistAndFlush(metadata);

        // When
        Optional<FileMetadata> found = repository.findByFileName("unique.txt");

        // Then
        assertTrue(found.isPresent());
        assertEquals("unique.txt", found.get().getFileName());
    }

    @Test
    void testDelete() {
        // Given
        FileMetadata metadata = new FileMetadata();
        metadata.setFileName("delete.txt");
        metadata.setOriginalFileName("delete.txt");
        metadata.setFileType("txt");
        metadata.setFileSize(100L);
        metadata.setUploadDate(LocalDateTime.now());
        metadata.setStoragePath("uploads/delete.txt");
        metadata.setMimeType("text/plain");

        FileMetadata saved = repository.save(metadata);
        Long id = saved.getId();

        // When
        repository.delete(saved);
        Optional<FileMetadata> found = repository.findById(id);

        // Then
        assertFalse(found.isPresent());
    }
}

