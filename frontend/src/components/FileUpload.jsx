// src/components/FileUpload.jsx
import React from "react";

function FileUpload({ setUserStory, setMode, setIsTxtFile }) {
  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;

    // ✅ Allow only .txt
    if (file.type !== "text/plain") {
      alert("Only .txt files are allowed.");
      setIsTxtFile(false);
      return;
    }

    const reader = new FileReader();

    reader.onload = (event) => {
      const content = event.target.result.trim();

      if (!content) {
        alert("The uploaded file is empty.");
        setIsTxtFile(false);
        return;
      }

      // ✅ Reset old story first
      setUserStory("");

      // ✅ Assign new story
      setUserStory(content);

      // ✅ Auto-detect mode
      const stories = content
        .split(/\r?\n/)
        .map((line) => line.trim())
        .filter((line) => line.length > 0);

      if (stories.length > 1) {
        setMode("Multiple");
      } else {
        setMode("Individual");
      }

      // ✅ Wait a moment so userStory updates before send
      setTimeout(() => setIsTxtFile(true), 100);
    };

    reader.onerror = () => {
      alert("Error reading the file. Please try again.");
      setIsTxtFile(false);
    };

    reader.readAsText(file);
  };

  return (
    <div className="file-upload">
      <input
        type="file"
        accept=".txt"
        className="file-upload-input"
        onChange={handleFileChange}
      />
    </div>
  );
}

export default FileUpload;
