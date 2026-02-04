package com.cursorapp.service;

import com.cursorapp.model.BaseEntity;

import java.util.List;
import java.util.Optional;

/**
 * Base service interface providing common CRUD operations.
 * All service classes should implement this interface or extend a base implementation.
 * 
 * @param <T> The entity type extending BaseEntity
 */
public interface BaseService<T extends BaseEntity> {
    
    /**
     * Create a new entity.
     * @param entity The entity to create
     * @return The created entity with generated ID
     */
    T create(T entity);
    
    /**
     * Get all entities.
     * @return List of all entities
     */
    List<T> findAll();
    
    /**
     * Find entity by ID.
     * @param id The entity ID
     * @return Optional containing the entity if found
     */
    Optional<T> findById(Long id);
    
    /**
     * Get entity by ID, throwing exception if not found.
     * @param id The entity ID
     * @return The entity
     * @throws RuntimeException if entity not found
     */
    T getById(Long id);
    
    /**
     * Update an existing entity.
     * @param id The entity ID
     * @param entity The updated entity data
     * @return The updated entity
     */
    T update(Long id, T entity);
    
    /**
     * Delete an entity by ID.
     * @param id The entity ID
     */
    void delete(Long id);
    
    /**
     * Check if entity exists by ID.
     * @param id The entity ID
     * @return true if exists, false otherwise
     */
    boolean exists(Long id);
}

