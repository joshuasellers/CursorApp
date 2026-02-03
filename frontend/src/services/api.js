import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/files';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const uploadFile = async (file) => {
  const formData = new FormData();
  formData.append('file', file);
  
  const response = await api.post('/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  
  return response.data;
};

export const getFiles = async () => {
  const response = await api.get('/');
  return response.data;
};

export const getFileAnalysis = async (id) => {
  const response = await api.get(`/${id}`);
  return response.data;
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

