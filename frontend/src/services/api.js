import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/files';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  // Prevent axios from adding trailing slash
  validateStatus: function (status) {
    return status < 500; // Resolve only if the status code is less than 500
  }
});

export const uploadFile = async (file) => {
  if (!file) {
    throw new Error('No file provided');
  }
  
  if (file.size === 0) {
    throw new Error('Cannot upload empty file');
  }
  
  const formData = new FormData();
  formData.append('file', file);
  
  console.log('FormData file:', file.name, 'Size:', file.size, 'Type:', file.type);
  
  try {
    // Use axios directly - axios will automatically set Content-Type with boundary for FormData
    const response = await axios.post(`${API_BASE_URL}/upload`, formData, {
      // Don't set Content-Type header - axios handles it automatically for FormData
      withCredentials: true,
    headers: {
        // Explicitly let axios set Content-Type for multipart/form-data
    },
      maxContentLength: Infinity,
      maxBodyLength: Infinity,
  });
    console.log('Upload response:', response);
    // Extract the data from the ApiResponse wrapper
    // Response structure: { success: true, data: {...file...}, message: "..." }
    if (response.data && response.data.success && response.data.data) {
      return response.data.data;
    }
    // Fallback for backward compatibility
    return response.data.data || response.data;
  } catch (error) {
    console.error('Upload error:', error);
    console.error('Upload error response:', error.response);
    console.error('Upload error data:', error.response?.data);
    console.error('Upload error status:', error.response?.status);
    throw error;
  }
};

export const getFiles = async () => {
  try {
    // Use axios directly with full URL to avoid trailing slash issues
    const response = await axios.get(API_BASE_URL, {
      withCredentials: true,
    });
    console.log('API Response:', response);
    // Extract the data array from the ApiResponse wrapper
    // Response structure: { success: true, data: [...files...], message: "..." }
    if (response.data && response.data.success && Array.isArray(response.data.data)) {
      return response.data.data;
    }
    // Fallback for backward compatibility or error cases
    return response.data.data || response.data || [];
  } catch (error) {
    console.error('getFiles error:', error);
    console.error('Error response:', error.response);
    console.error('Error status:', error.response?.status);
    console.error('Error URL:', error.config?.url);
    throw error;
  }
};

export const getFileAnalysis = async (id) => {
  const response = await api.get(`/${id}`);
  // Extract the data from the ApiResponse wrapper
  // Response structure: { success: true, data: {...analysis...}, message: "..." }
  if (response.data && response.data.success && response.data.data) {
    return response.data.data;
  }
  // Fallback for backward compatibility
  return response.data.data || response.data;
};

export const deleteFile = async (id) => {
  await api.delete(`/${id}`);
};

export const downloadFile = async (id, filename) => {
  const response = await api.get(`/${id}/download`, {
    responseType: 'blob',
  });
  
  const url = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', filename);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
};

export default api;

