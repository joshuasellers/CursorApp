package com.cursorapp.api.rest;

import com.cursorapp.dto.response.ApiResponse;
import com.cursorapp.model.BaseEntity;
import com.cursorapp.service.BaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Base REST controller providing standard CRUD endpoints.
 * Controllers for specific domains can extend this class to get common endpoints.
 * 
 * @param <T> The entity type extending BaseEntity
 * @param <DTO> The DTO type for requests/responses
 */
public abstract class BaseController<T extends BaseEntity, DTO> {
    
    protected final BaseService<T> service;
    
    protected BaseController(BaseService<T> service) {
        this.service = service;
    }
    
    /**
     * Create a new entity.
     * POST /api/{resource}
     */
    @PostMapping
    public ResponseEntity<ApiResponse<DTO>> create(@Valid @RequestBody DTO dto) {
        T entity = mapToEntity(dto);
        T created = service.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(mapToDto(created), "Entity created successfully"));
    }
    
    /**
     * Get all entities.
     * GET /api/{resource}
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DTO>>> getAll() {
        List<T> entities = service.findAll();
        List<DTO> dtos = entities.stream()
                .map(this::mapToDto)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(dtos, "Entities retrieved successfully"));
    }
    
    /**
     * Get entity by ID.
     * GET /api/{resource}/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DTO>> getById(@PathVariable Long id) {
        T entity = service.getById(id);
        return ResponseEntity.ok(ApiResponse.success(mapToDto(entity), "Entity retrieved successfully"));
    }
    
    /**
     * Update an entity.
     * PUT /api/{resource}/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DTO>> update(@PathVariable Long id, @Valid @RequestBody DTO dto) {
        T entity = mapToEntity(dto);
        T updated = service.update(id, entity);
        return ResponseEntity.ok(ApiResponse.success(mapToDto(updated), "Entity updated successfully"));
    }
    
    /**
     * Delete an entity.
     * DELETE /api/{resource}/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Entity deleted successfully"));
    }
    
    /**
     * Convert DTO to entity. Must be implemented by subclasses.
     */
    protected abstract T mapToEntity(DTO dto);
    
    /**
     * Convert entity to DTO. Must be implemented by subclasses.
     */
    protected abstract DTO mapToDto(T entity);
}

