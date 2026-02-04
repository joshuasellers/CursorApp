package com.cursorapp.repository;

import com.cursorapp.model.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;

/**
 * Base repository interface extending JpaRepository.
 * Provides common CRUD operations for all entities.
 * 
 * @param <T> The entity type extending BaseEntity
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity> extends JpaRepository<T, Long> {
    
    /**
     * Find entity by ID, returning Optional for null-safe handling.
     * This is already provided by JpaRepository, but included for clarity.
     */
    Optional<T> findById(Long id);
    
    /**
     * Check if entity exists by ID.
     * This is already provided by JpaRepository, but included for clarity.
     */
    boolean existsById(Long id);
}

