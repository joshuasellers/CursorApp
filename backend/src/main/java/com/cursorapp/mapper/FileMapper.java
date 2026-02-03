package com.cursorapp.mapper;

import com.cursorapp.dto.response.FileMetadataResponse;
import com.cursorapp.dto.response.FileUploadResponse;
import com.cursorapp.model.FileMetadata;
import org.springframework.stereotype.Component;

@Component
public class FileMapper {

    public FileUploadResponse toUploadResponse(FileMetadata metadata) {
        if (metadata == null) {
            return null;
        }
        return new FileUploadResponse(
                metadata.getId(),
                metadata.getFileName(),
                metadata.getOriginalFileName(),
                metadata.getFileType(),
                metadata.getFileSize(),
                metadata.getUploadDate(),
                metadata.getMimeType()
        );
    }

    public FileMetadataResponse toMetadataResponse(FileMetadata metadata) {
        if (metadata == null) {
            return null;
        }
        return new FileMetadataResponse(
                metadata.getId(),
                metadata.getFileName(),
                metadata.getOriginalFileName(),
                metadata.getFileType(),
                metadata.getFileSize(),
                metadata.getUploadDate(),
                metadata.getMimeType()
        );
    }
}

