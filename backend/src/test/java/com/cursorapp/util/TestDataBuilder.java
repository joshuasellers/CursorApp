package com.cursorapp.util;

import com.cursorapp.model.BaseEntity;

import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Builder pattern utility for creating test data.
 * Simplifies test data creation with a fluent API.
 * 
 * Example:
 * <pre>
 * FileMetadata file = TestDataBuilder.of(FileMetadata::new)
 *     .with(FileMetadata::setFileName, "test.txt")
 *     .with(FileMetadata::setFileSize, 1024L)
 *     .build();
 * </pre>
 */
public class TestDataBuilder<T extends BaseEntity> {
    
    private final T entity;
    
    private TestDataBuilder(T entity) {
        this.entity = entity;
    }
    
    public static <T extends BaseEntity> TestDataBuilder<T> of(java.util.function.Supplier<T> supplier) {
        return new TestDataBuilder<>(supplier.get());
    }
    
    public <V> TestDataBuilder<T> with(java.util.function.BiConsumer<T, V> setter, V value) {
        setter.accept(entity, value);
        return this;
    }
    
    public TestDataBuilder<T> with(Consumer<T> customizer) {
        customizer.accept(entity);
        return this;
    }
    
    public TestDataBuilder<T> withId(Long id) {
        entity.setId(id);
        return this;
    }
    
    public TestDataBuilder<T> withCreatedAt(LocalDateTime createdAt) {
        entity.setCreatedAt(createdAt);
        return this;
    }
    
    public TestDataBuilder<T> withUpdatedAt(LocalDateTime updatedAt) {
        entity.setUpdatedAt(updatedAt);
        return this;
    }
    
    public T build() {
        return entity;
    }
}

