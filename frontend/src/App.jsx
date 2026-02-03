import React, { useState, useEffect } from 'react';
import FileUpload from './components/FileUpload';
import FileList from './components/FileList';
import FileAnalysis from './components/FileAnalysis';
import { getFiles } from './services/api';
import './App.css';

function App() {
  const [activeTab, setActiveTab] = useState('upload'); // 'upload' or 'download'
  const [files, setFiles] = useState([]);
  const [selectedFile, setSelectedFile] = useState(null);
  const [showAnalysis, setShowAnalysis] = useState(false);
  const [loadingFiles, setLoadingFiles] = useState(false);
  const [loadError, setLoadError] = useState(null);

  useEffect(() => {
    loadFiles();
  }, []);

  // Reload files when switching to download tab
  useEffect(() => {
    if (activeTab === 'download') {
      loadFiles();
    }
  }, [activeTab]);

  const loadFiles = async () => {
    setLoadingFiles(true);
    setLoadError(null);
    try {
      const data = await getFiles();
      setFiles(data || []);
      console.log('Files loaded:', data);
    } catch (error) {
      console.error('Failed to load files:', error);
      setLoadError(error.message || 'Failed to load files');
      setFiles([]);
    } finally {
      setLoadingFiles(false);
    }
  };

  const handleUploadSuccess = () => {
    loadFiles();
  };

  const handleFileDeleted = () => {
    loadFiles();
    if (selectedFile && files.find(f => f.id === selectedFile.id)) {
      setSelectedFile(null);
      setShowAnalysis(false);
    }
  };

  const handleFileSelected = (file) => {
    setSelectedFile(file);
    setShowAnalysis(true);
  };

  const handleCloseAnalysis = () => {
    setShowAnalysis(false);
    setSelectedFile(null);
  };

  return (
    <div className="App">
      <header className="App-header">
        <h1>File Processing Application</h1>
        <p>Upload files and analyze their content</p>
      </header>

      <main className="App-main">
        <div className="tab-container">
          <button
            className={`tab-button ${activeTab === 'upload' ? 'active' : ''}`}
            onClick={() => setActiveTab('upload')}
          >
            Select File
          </button>
          <button
            className={`tab-button ${activeTab === 'download' ? 'active' : ''}`}
            onClick={() => setActiveTab('download')}
          >
            Download File
          </button>
        </div>

        {activeTab === 'upload' && (
          <>
            <section className="upload-section">
              <FileUpload onUploadSuccess={handleUploadSuccess} />
            </section>

            <section className="files-section">
              <FileList
                files={files}
                onFileDeleted={handleFileDeleted}
                onFileSelected={handleFileSelected}
              />
            </section>

            {showAnalysis && selectedFile && (
              <section className="analysis-section">
                <FileAnalysis
                  fileId={selectedFile.id}
                  onClose={handleCloseAnalysis}
                />
              </section>
            )}
          </>
        )}

        {activeTab === 'download' && (
          <section className="download-section">
            {loadingFiles ? (
              <div style={{ textAlign: 'center', padding: '40px' }}>
                <p>Loading files...</p>
              </div>
            ) : loadError ? (
              <div style={{ textAlign: 'center', padding: '40px' }}>
                <p style={{ color: 'red' }}>Error: {loadError}</p>
                <button onClick={loadFiles} style={{ marginTop: '20px', padding: '10px 20px' }}>
                  Retry
                </button>
              </div>
            ) : files.length === 0 ? (
              <div style={{ textAlign: 'center', padding: '40px' }}>
                <p>No files available for download. Upload files first!</p>
                <button onClick={loadFiles} style={{ marginTop: '20px', padding: '10px 20px' }}>
                  Refresh Files
                </button>
              </div>
            ) : (
              <FileList
                files={files}
                onFileDeleted={handleFileDeleted}
                onFileSelected={handleFileSelected}
                showDownloadOnly={true}
              />
            )}
          </section>
        )}
      </main>
    </div>
  );
}

export default App;

