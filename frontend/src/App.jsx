import React, { useState, useEffect } from "react";
import { Routes, Route, Link } from "react-router-dom";
import "bootstrap/dist/css/bootstrap.min.css";

import FileUpload from "./components/FileUpload";
import StoryOptions from "./components/StoryOptions";
import ResponseTable from "./components/ResponseTable";
import Signup from "./pages/Signup";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import Evaluation from "./components/Evaluation";

import "./App.css";

function App() {
  const [selectedModel, setSelectedModel] = useState("");
  const [userStory, setUserStory] = useState("");
  const [showOptions, setShowOptions] = useState(false);
  const [responseData, setResponseData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [mode, setMode] = useState("Individual");
  const [isTxtFile, setIsTxtFile] = useState(false);
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [history, setHistory] = useState([]);

  useEffect(() => {
    const token = localStorage.getItem("token");
    setIsLoggedIn(!!token);

    if (token) fetchUserHistory();
  }, []);

  const fetchUserHistory = async () => {
    try {
      const token = localStorage.getItem("token");

      const res = await fetch("http://localhost:8080/api/history", {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (!res.ok) {
        setHistory([]);
        return;
      }

      const data = await res.json();
      if (Array.isArray(data)) setHistory(data);
      else setHistory([]);

    } catch (err) {
      console.error("History error:", err);
      setHistory([]);
    }
  };

  const handleSendClick = () => {
    if (!userStory.trim()) return alert("Please write or upload a story.");
    if (!selectedModel) return alert("Select a model.");

    const stories = userStory
      .split(/\r?\n/)
      .map((s) => s.trim())
      .filter((s) => s.length > 0);

    setMode(stories.length > 1 ? "Multiple" : "Individual");
    setShowOptions(true);

    setResponseData([]);
  };

  const sendToBackend = async (selectedMode) => {
    try {
      setLoading(true);

      const token = localStorage.getItem("token");

      let headers = { "Content-Type": "application/json" };
      if (token) headers["Authorization"] = `Bearer ${token}`;

      const res = await fetch("http://localhost:8080/api/llm", {
        method: "POST",
        headers,
        body: JSON.stringify({
          input: userStory,
          provider: selectedModel,
          mode: selectedMode,
        }),
      });

      if (!res.ok) throw new Error("Backend Error");

      const data = await res.json();

      if (Array.isArray(data)) {
        setResponseData((prev) => [...prev, ...data]);
      }

      if (token) fetchUserHistory();

    } catch (err) {
      console.error(err);
      alert("Something went wrong");
    } finally {
      setLoading(false);
      setShowOptions(false);
      setIsTxtFile(false);
    }
  };

  const handleOptionSelect = async (opt) => {
    await sendToBackend(opt);
  };

  return (
    <div className="app-container">

      <header className="app-header d-flex justify-content-between px-4">
        <div className="logo clickable-logo" onClick={() => (window.location.href = "/")}>
          🛡️ StoryGuard AI
        </div>

        <div className="auth-buttons">
          {!isLoggedIn ? (
            <>
              <Link to="/signup" className="btn signup-btn">Sign up</Link>
              <Link to="/login" className="btn login-btn">Log in</Link>
              <Link to="/evaluation" className="btn eval-btn">Evaluation</Link>
            </>
          ) : (
            <>
              <Link to="/evaluation" className="btn eval-btn">Evaluation</Link>
              <button
                className="btn logout-btn"
                onClick={() => {
                  localStorage.removeItem("token");
                  setIsLoggedIn(false);
                  setHistory([]);
                  window.location.href = "/";
                }}
              >
                Logout
              </button>
            </>
          )}
        </div>
      </header>

      <Routes>

        {/* ---------- HOME ---------- */}
        <Route
          path="/"
          element={
            <>
              <main className="app-main d-flex">

                {isLoggedIn && (
                  <aside className="history-sidebar">
                    <h4>Your History</h4>

                    {history.length === 0 && (
                      <p className="text-muted">No history available</p>
                    )}

                    {history.map((h, i) => (
                      <div key={i} className="history-item">
                        {h.title || "Story"}
                      </div>
                    ))}
                  </aside>
                )}

                <div className="chat-area flex-grow-1">

                  {!showOptions && responseData.length > 0 && (
                    <ResponseTable data={responseData} />
                  )}

                  {showOptions && <StoryOptions onSelect={handleOptionSelect} />}
                </div>
              </main>

              <footer className="app-footer">
                <div className="input-bar">

                  <select
                    className="form-select model-select"
                    value={selectedModel}
                    onChange={(e) => setSelectedModel(e.target.value)}
                  >
                    <option value="">Model</option>
                    <option value="gemini">Gemini</option>
                    <option value="openai">OpenAI</option>
                    <option value="perplexity">Perplexity</option>
                    <option value="llama">Llama</option>
                  </select>

                  <FileUpload
                    setUserStory={setUserStory}
                    setMode={setMode}
                    setIsTxtFile={setIsTxtFile}
                  />

                  <textarea
                    className="story-input-box"
                    placeholder="Write or upload your user story..."
                    value={userStory}
                    onChange={(e) => setUserStory(e.target.value)}
                  />

                  <button
                    className="btn btn-primary send-btn"
                    onClick={handleSendClick}
                    disabled={loading}
                  >
                    {loading ? "Sending..." : "Send"}
                  </button>

                </div>
              </footer>
            </>
          }
        />

        {/* ---------- DASHBOARD (FULL WORKING) ---------- */}
        <Route
          path="/dashboard"
          element={
            <Dashboard
              responseData={responseData}
              showOptions={showOptions}
              handleOptionSelect={handleOptionSelect}
              handleSendClick={handleSendClick}
              selectedModel={selectedModel}
              setSelectedModel={setSelectedModel}
              userStory={userStory}
              setUserStory={setUserStory}
              loading={loading}
              historyData={history}
            />
          }
        />

        <Route path="/signup" element={<Signup setIsLoggedIn={setIsLoggedIn} />} />
        <Route path="/login" element={<Login setIsLoggedIn={setIsLoggedIn} />} />
        <Route path="/evaluation" element={<Evaluation />} />
      </Routes>
    </div>
  );
}

export default App;
