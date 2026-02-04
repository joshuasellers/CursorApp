package com.cursorapp.mapper;

import com.cursorapp.model.BaseEntity;

import java.util.List;

/**
 * Base mapper interface for converting between entities and DTOs.
 * All mapper interfaces should extend this for consistency.
 * 
 * @param <E> The entity type extending BaseEntity
 * @param <D> The DTO type
 */
public interface BaseMapper<E extends BaseEntity, D> {
    
    /**
     * Convert entity to DTO.
     * @param entity The entity to convert
     * @return The DTO
     */
    D toDto(E entity);
    
    /**
     * Convert DTO to entity.
     * @param dto The DTO to convert
     * @return The entity
     */
    E toEntity(D dto);
    
    /**
     * Convert list of entities to list of DTOs.
     * @param entities List of entities
     * @return List of DTOs
     */
    default List<D> toDtoList(List<E> entities) {
        return entities.stream()
                .map(this::toDto)
                .toList();
    }
    
    /**
     * Convert list of DTOs to list of entities.
     * @param dtos List of DTOs
     * @return List of entities
     */
    default List<E> toEntityList(List<D> dtos) {
        return dtos.stream()
                .map(this::toEntity)
                .toList();
    }
}

