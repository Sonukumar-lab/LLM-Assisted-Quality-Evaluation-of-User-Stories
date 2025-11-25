import React, { useState } from "react";
import "./ResponseTable.css";

function ResponseTable({ data }) {
  const [popup, setPopup] = useState({ show: false, message: "" });

  const handlePopup = (message) => setPopup({ show: true, message });
  const closePopup = () => setPopup({ show: false, message: "" });

  const isMultiple = data.length === 1 && data[0].story === "Combined User Stories";

  // Only show reason for the specific criteria
  const handleGet = (row) => {
    if (row.reason) {
      const reason = typeof row.reason === "object" ? Object.values(row.reason)[0] : row.reason;
      handlePopup(row.criteria + ": " + row.yesNo + " - " + reason);
    }
  };

  const handleGo = (row, storyBlock) => {
    if (isMultiple && storyBlock.combinedFix?.length) {
      handlePopup(storyBlock.combinedFix);
    } else if (row.correct || row.fix) {
      handlePopup(row.correct || row.fix);
    }
  };

  return (
    <div className="mt-4 response-container">
      <h4>Response</h4>

      {data.map((storyBlock, storyIndex) => (
        <div key={storyIndex} className="mb-5">
          <h5 className="story-heading">{storyBlock.story}</h5>

          <table className="table table-bordered custom-table">
            <thead className="table-light">
              <tr>
                <th>S. No</th>
                <th>Criteria</th>
                <th>Yes/No</th>
                <th>Reason</th>
                <th>Correct</th>
              </tr>
            </thead>
            <tbody>
              {storyBlock.results.map((row, index) => (
                <tr key={index}>
                  <td>{index + 1}</td>
                  <td>{row.criteria}</td>
                  <td>
                    <span
                      className={`badge ${
                        row.yesNo.toLowerCase() === "yes" ? "bg-success" : "bg-danger"
                      }`}
                    >
                      {row.yesNo}
                    </span>
                  </td>
                  <td>
                    {row.reason ? (
                      <button
                        className="btn btn-sm btn-get"
                        onClick={() => handleGet(row)}
                      >
                        Get
                      </button>
                    ) : (
                      "-"
                    )}
                  </td>
                  <td>
                    {row.yesNo.toLowerCase() === "no" ? (
                      <button
                        className="btn btn-sm btn-go"
                        onClick={() => handleGo(row, storyBlock)}
                      >
                        Go →
                      </button>
                    ) : (
                      "-"
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ))}

      {popup.show && (
        <div className="popup-overlay">
          <div className="popup-box">
            <div className="popup-content">
              {Array.isArray(popup.message)
                ? popup.message.map((m, i) => <div key={i}>{m}</div>)
                : popup.message}
            </div>
            <button className="btn btn-close-popup mt-3" onClick={closePopup}>
              Close
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export default ResponseTable;
