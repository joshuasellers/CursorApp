package com.cursorapp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileAnalysisResponse {
    private FileMetadataResponse metadata;
    private Map<String, Object> analysis;
}

