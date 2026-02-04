import React from 'react';
import { deleteFile, downloadFile } from '../services/api';
import './FileList.css';

const FileList = ({ files, onFileDeleted, onFileSelected, showDownloadOnly = false }) => {
  // Ensure files is always an array
  const filesArray = Array.isArray(files) ? files : [];
  
  const handleDelete = async (id, fileName) => {
    if (window.confirm(`Are you sure you want to delete ${fileName}?`)) {
      try {
        await deleteFile(id);
        if (onFileDeleted) {
          onFileDeleted();
        }
      } catch (error) {
        alert('Failed to delete file. Please try again.');
      }
    }
  };

  const handleDownload = async (id, fileName) => {
    try {
      await downloadFile(id, fileName);
    } catch (error) {
      alert('Failed to download file. Please try again.');
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleString();
  };

  if (filesArray.length === 0) {
    return (
      <div className="file-list-empty">
        <p>{showDownloadOnly ? 'No files available for download. Upload files first!' : 'No files uploaded yet. Upload a file to get started!'}</p>
      </div>
    );
  }

  return (
    <div className="file-list-container">
      <h2>{showDownloadOnly ? 'Available Files for Download' : 'Uploaded Files'}</h2>
      <div className="file-list">
        {filesArray.map((file) => (
          <div key={file.id} className="file-item">
            <div className={`file-item-info ${showDownloadOnly ? 'download-mode' : ''}`} onClick={showDownloadOnly ? () => handleDownload(file.id, file.originalFileName) : () => onFileSelected && onFileSelected(file)}>
              <div className="file-name">{file.originalFileName}</div>
              <div className="file-details">
                <span className="file-type">{file.fileType.toUpperCase()}</span>
                <span className="file-size">{formatFileSize(file.fileSize)}</span>
                <span className="file-date">{formatDate(file.uploadDate)}</span>
              </div>
            </div>
            <div className="file-actions">
              <button
                className="action-button download-button"
                onClick={() => handleDownload(file.id, file.originalFileName)}
                title="Download"
              >
                ⬇️
              </button>
              {!showDownloadOnly && (
                <>
              <button
                className="action-button view-button"
                onClick={() => onFileSelected && onFileSelected(file)}
                title="View Analysis"
              >
                👁️
              </button>
              <button
                className="action-button delete-button"
                onClick={() => handleDelete(file.id, file.originalFileName)}
                title="Delete"
              >
                🗑️
              </button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default FileList;

