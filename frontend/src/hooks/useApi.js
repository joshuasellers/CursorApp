import { useState, useCallback } from 'react';
import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/api';

/**
 * Custom hook for making API calls with loading and error states.
 * Provides a consistent way to handle API requests across components.
 * 
 * @param {string} endpoint - The API endpoint (relative to base URL)
 * @returns {Object} - { data, loading, error, execute, reset }
 */
export const useApi = (endpoint) => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const execute = useCallback(async (config = {}) => {
    setLoading(true);
    setError(null);
    
    try {
      const response = await axios({
        url: `${API_BASE_URL}${endpoint}`,
        ...config,
        withCredentials: true,
        validateStatus: (status) => status < 500, // Resolve statuses less than 500
      });
      
      if (response.status >= 200 && response.status < 300) {
        setData(response.data);
        return response.data;
      } else {
        const errorMessage = response.data?.message || response.data?.error || `Request failed with status ${response.status}`;
        setError(errorMessage);
        throw new Error(errorMessage);
      }
    } catch (err) {
      const errorMessage = err.response?.data?.message || 
                          err.response?.data?.error || 
                          err.message || 
                          'An unexpected error occurred';
      setError(errorMessage);
      throw err;
    } finally {
      setLoading(false);
    }
  }, [endpoint]);

  const reset = useCallback(() => {
    setData(null);
    setError(null);
    setLoading(false);
  }, []);

  return { data, loading, error, execute, reset };
};

/**
 * Hook for GET requests.
 */
export const useGet = (endpoint) => {
  const api = useApi(endpoint);
  
  const get = useCallback((params = {}) => {
    return api.execute({
      method: 'GET',
      params,
    });
  }, [api]);

  return { ...api, get };
};

/**
 * Hook for POST requests.
 */
export const usePost = (endpoint) => {
  const api = useApi(endpoint);
  
  const post = useCallback((data, config = {}) => {
    return api.execute({
      method: 'POST',
      data,
      ...config,
    });
  }, [api]);

  return { ...api, post };
};

/**
 * Hook for PUT requests.
 */
export const usePut = (endpoint) => {
  const api = useApi(endpoint);
  
  const put = useCallback((id, data, config = {}) => {
    return api.execute({
      method: 'PUT',
      url: `${API_BASE_URL}${endpoint}/${id}`,
      data,
      ...config,
    });
  }, [endpoint, api]);

  return { ...api, put };
};

/**
 * Hook for DELETE requests.
 */
export const useDelete = (endpoint) => {
  const api = useApi(endpoint);
  
  const del = useCallback((id, config = {}) => {
    return api.execute({
      method: 'DELETE',
      url: `${API_BASE_URL}${endpoint}/${id}`,
      ...config,
    });
  }, [endpoint, api]);

  return { ...api, delete: del };
};

