import React, { useState, useEffect } from 'react';
import { getFileAnalysis } from '../services/api';
import './FileAnalysis.css';

const FileAnalysis = ({ fileId, onClose }) => {
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchAnalysis = async () => {
      if (!fileId) return;
      
      setLoading(true);
      setError(null);
      
      try {
        const data = await getFileAnalysis(fileId);
        setAnalysis(data);
      } catch (err) {
        setError('Failed to load file analysis. Please try again.');
      } finally {
        setLoading(false);
      }
    };

    fetchAnalysis();
  }, [fileId]);

  const formatFileSize = (bytes) => {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleString();
  };

  if (loading) {
    return (
      <div className="analysis-container">
        <div className="loading">Loading analysis...</div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="analysis-container">
        <div className="error-message">{error}</div>
        {onClose && <button onClick={onClose} className="close-button">Close</button>}
      </div>
    );
  }

  if (!analysis) {
    return null;
  }

  const { metadata, analysis: fileAnalysis } = analysis;

  return (
    <div className="analysis-container">
      <div className="analysis-header">
        <h2>File Analysis</h2>
        {onClose && (
          <button onClick={onClose} className="close-button">✕</button>
        )}
      </div>

      <div className="analysis-content">
        <div className="analysis-section">
          <h3>File Information</h3>
          <div className="info-grid">
            <div className="info-item">
              <span className="info-label">File Name:</span>
              <span className="info-value">{metadata.originalFileName}</span>
            </div>
            <div className="info-item">
              <span className="info-label">File Type:</span>
              <span className="info-value">{metadata.fileType.toUpperCase()}</span>
            </div>
            <div className="info-item">
              <span className="info-label">MIME Type:</span>
              <span className="info-value">{metadata.mimeType}</span>
            </div>
            <div className="info-item">
              <span className="info-label">File Size:</span>
              <span className="info-value">{formatFileSize(metadata.fileSize)}</span>
            </div>
            <div className="info-item">
              <span className="info-label">Upload Date:</span>
              <span className="info-value">{formatDate(metadata.uploadDate)}</span>
            </div>
          </div>
        </div>

        <div className="analysis-section">
          <h3>Content Analysis</h3>
          <div className="analysis-grid">
            {fileAnalysis.fileExtension && (
              <div className="analysis-item">
                <span className="analysis-label">File Extension:</span>
                <span className="analysis-value">{fileAnalysis.fileExtension}</span>
              </div>
            )}
            {fileAnalysis.lineCount !== undefined && (
              <div className="analysis-item">
                <span className="analysis-label">Lines:</span>
                <span className="analysis-value">{fileAnalysis.lineCount}</span>
              </div>
            )}
            {fileAnalysis.wordCount !== undefined && (
              <div className="analysis-item">
                <span className="analysis-label">Words:</span>
                <span className="analysis-value">{fileAnalysis.wordCount}</span>
              </div>
            )}
            {fileAnalysis.characterCount !== undefined && (
              <div className="analysis-item">
                <span className="analysis-label">Characters:</span>
                <span className="analysis-value">{fileAnalysis.characterCount}</span>
              </div>
            )}
            {fileAnalysis.contentType && (
              <div className="analysis-item">
                <span className="analysis-label">Content Type:</span>
                <span className="analysis-value">{fileAnalysis.contentType}</span>
              </div>
            )}
            {fileAnalysis.imageFormat && (
              <div className="analysis-item">
                <span className="analysis-label">Image Format:</span>
                <span className="analysis-value">{fileAnalysis.imageFormat}</span>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default FileAnalysis;

