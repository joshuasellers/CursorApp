import React, { useState, useEffect } from 'react';
import FileUpload from './components/FileUpload';
import FileList from './components/FileList';
import FileAnalysis from './components/FileAnalysis';
import { getFiles } from './services/api';
import './App.css';

function App() {
  const [files, setFiles] = useState([]);
  const [selectedFile, setSelectedFile] = useState(null);
  const [showAnalysis, setShowAnalysis] = useState(false);

  useEffect(() => {
    loadFiles();
  }, []);

  const loadFiles = async () => {
    try {
      const data = await getFiles();
      setFiles(data);
    } catch (error) {
      console.error('Failed to load files:', error);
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
      </main>
    </div>
  );
}

export default App;

