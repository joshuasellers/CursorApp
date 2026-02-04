package com.cursorapp.repository;

import com.cursorapp.model.FileMetadata;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileMetadataRepository extends BaseRepository<FileMetadata> {
    Optional<FileMetadata> findByFileName(String fileName);
}

