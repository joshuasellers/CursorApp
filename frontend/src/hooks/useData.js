import { useState, useEffect, useCallback } from 'react';
import { useGet, usePost, usePut, useDelete } from './useApi';

/**
 * Custom hook for CRUD operations on a resource.
 * Provides a complete interface for managing data (list, create, update, delete).
 * 
 * @param {string} resource - The resource name (e.g., 'files', 'users', 'products')
 * @param {Object} options - Configuration options
 * @param {boolean} options.autoLoad - Whether to automatically load data on mount (default: true)
 * @returns {Object} - CRUD operations and state
 */
export const useData = (resource, options = {}) => {
  const { autoLoad = true } = options;
  
  const [items, setItems] = useState([]);
  const [selectedItem, setSelectedItem] = useState(null);
  
  const { data: listData, loading: listLoading, error: listError, get: getList } = useGet(`/${resource}`);
  const { loading: createLoading, error: createError, post: createItem } = usePost(`/${resource}`);
  const { loading: updateLoading, error: updateError, put: updateItem } = usePut(`/${resource}`);
  const { loading: deleteLoading, error: deleteError, delete: deleteItem } = useDelete(`/${resource}`);
  
  // Auto-load on mount if enabled
  useEffect(() => {
    if (autoLoad) {
      load();
    }
  }, [autoLoad]);
  
  // Update items when listData changes
  useEffect(() => {
    if (listData) {
      // Handle both ApiResponse wrapper and direct array responses
      const data = listData.data || listData;
      if (Array.isArray(data)) {
        setItems(data);
      }
    }
  }, [listData]);
  
  /**
   * Load all items.
   */
  const load = useCallback(async () => {
    try {
      const response = await getList();
      const data = response?.data || response;
      if (Array.isArray(data)) {
        setItems(data);
      }
      return data;
    } catch (error) {
      console.error(`Failed to load ${resource}:`, error);
      throw error;
    }
  }, [getList, resource]);
  
  /**
   * Create a new item.
   */
  const create = useCallback(async (itemData) => {
    try {
      const response = await createItem(itemData);
      const newItem = response?.data || response;
      setItems(prev => [...prev, newItem]);
      return newItem;
    } catch (error) {
      console.error(`Failed to create ${resource}:`, error);
      throw error;
    }
  }, [createItem, resource]);
  
  /**
   * Update an existing item.
   */
  const update = useCallback(async (id, itemData) => {
    try {
      const response = await updateItem(id, itemData);
      const updatedItem = response?.data || response;
      setItems(prev => prev.map(item => item.id === id ? updatedItem : item));
      if (selectedItem?.id === id) {
        setSelectedItem(updatedItem);
      }
      return updatedItem;
    } catch (error) {
      console.error(`Failed to update ${resource}:`, error);
      throw error;
    }
  }, [updateItem, resource, selectedItem]);
  
  /**
   * Delete an item.
   */
  const remove = useCallback(async (id) => {
    try {
      await deleteItem(id);
      setItems(prev => prev.filter(item => item.id !== id));
      if (selectedItem?.id === id) {
        setSelectedItem(null);
      }
    } catch (error) {
      console.error(`Failed to delete ${resource}:`, error);
      throw error;
    }
  }, [deleteItem, resource, selectedItem]);
  
  /**
   * Select an item.
   */
  const select = useCallback((item) => {
    setSelectedItem(item);
  }, []);
  
  /**
   * Clear selection.
   */
  const clearSelection = useCallback(() => {
    setSelectedItem(null);
  }, []);
  
  return {
    // Data
    items,
    selectedItem,
    
    // Loading states
    loading: listLoading || createLoading || updateLoading || deleteLoading,
    listLoading,
    createLoading,
    updateLoading,
    deleteLoading,
    
    // Error states
    error: listError || createError || updateError || deleteError,
    listError,
    createError,
    updateError,
    deleteError,
    
    // Actions
    load,
    create,
    update,
    remove,
    select,
    clearSelection,
    
    // Setters (for manual state management if needed)
    setItems,
    setSelectedItem,
  };
};

