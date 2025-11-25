import React from "react";
import FileUpload from "../components/FileUpload";
import StoryOptions from "../components/StoryOptions";
import ResponseTable from "../components/ResponseTable";

function Dashboard({
  responseData,
  showOptions,
  handleOptionSelect,
  handleSendClick,
  selectedModel,
  setSelectedModel,
  userStory,
  setUserStory,
  loading,
  historyData,
}) {
  return (
    <div className="dashboard-container" style={{ display: "flex", height: "100vh" }}>

      <aside
        className="history-sidebar"
        style={{
          width: "25%",
          background: "#f4f4f7",
          padding: "20px",
          overflowY: "auto",
          borderRight: "1px solid #ddd",
        }}
      >
        <h3>History</h3>

        {historyData && historyData.length > 0 ? (
          historyData.map((item, index) => (
            <div key={index} className="history-item">
              {item.story || "Untitled Story"}
            </div>
          ))
        ) : (
          <p>No history available</p>
        )}
      </aside>

      <main style={{ width: "75%", padding: "20px", display: "flex", flexDirection: "column" }}>

        <div style={{ flexGrow: 1, overflowY: "auto" }}>
          {responseData?.length > 0 && <ResponseTable data={responseData} />}
          {showOptions && <StoryOptions onSelect={handleOptionSelect} />}
        </div>

        <footer
          style={{
            borderTop: "1px solid #ddd",
            padding: "15px",
            display: "flex",
            gap: "10px",
            background: "#fff",
          }}
        >
          <select
            className="form-select model-select"
            value={selectedModel}
            onChange={(e) => setSelectedModel(e.target.value)}
            style={{ width: "120px" }}
          >
            <option value="">Model</option>
            <option value="gemini">Gemini</option>
            <option value="openai">OpenAI</option>
            <option value="perplexity">Perplexity</option>
            <option value="llama">Llama</option>
          </select>

          <FileUpload setUserStory={setUserStory} />

          <textarea
            className="story-input-box"
            placeholder="Write or upload your user story..."
            value={userStory}
            onChange={(e) => setUserStory(e.target.value)}
            style={{ flexGrow: 1 }}
          />

          <button
            className="btn btn-primary send-btn"
            onClick={handleSendClick}
            disabled={loading}
          >
            {loading ? "Sending..." : "Send"}
          </button>
        </footer>
      </main>
    </div>
  );
}

export default Dashboard;
