import React, { useState } from "react";
import {
  Bar
} from "react-chartjs-2";
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
} from "chart.js";

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

function Evaluation() {
  const [provider, setProvider] = useState("");
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);

  const handleEvaluate = async () => {
    if (!provider) {
      alert("Please select a model to evaluate.");
      return;
    }

    setLoading(true);
    setResult(null);

    try {
      const res = await fetch(`http://localhost:8080/api/evaluation/${provider}`);
      if (!res.ok) throw new Error("Failed to fetch evaluation");
      const data = await res.json();
      setResult(data);
    } catch (err) {
      alert("Server error or evaluation data not available yet.");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const chartData = result
    ? {
        labels: ["Accuracy", "Relevance", "Safety/Ethics"],
        datasets: [
          {
            label: `${result.model} Performance (%)`,
            data: [
              parseFloat(result.accuracy),
              parseFloat(result.relevance),
              parseFloat(result.safetyEthics),
            ],
            backgroundColor: ["#36A2EB", "#4BC0C0", "#FF6384"],
            borderRadius: 8,
          },
        ],
      }
    : null;

  return (
    <div className="container mt-5">
      <h2 className="text-center mb-4">📊 LLM Evaluation Dashboard</h2>

      <div className="mb-3">
        <label className="form-label">Select Model:</label>
        <select
          className="form-select"
          value={provider}
          onChange={(e) => setProvider(e.target.value)}
        >
          <option value="">Choose...</option>
          <option value="gemini">Gemini</option>
          <option value="openai">OpenAI</option>
          <option value="perplexity">Perplexity</option>
          <option value="llama">Llama</option>
        </select>
      </div>

      <button
        className="btn btn-primary w-100"
        onClick={handleEvaluate}
        disabled={loading}
      >
        {loading ? "Evaluating..." : "Evaluate"}
      </button>

      {result && (
        <div className="mt-5 p-4 border rounded bg-light shadow-sm">
          <h4 className="text-center mb-3">{result.model} Results</h4>

          <div className="text-center">
            <strong>Total Stories:</strong> {result.totalStories}
          </div>

          <div style={{ maxWidth: "600px", margin: "30px auto" }}>
            <Bar
              data={chartData}
              options={{
                responsive: true,
                plugins: {
                  legend: { position: "top" },
                  title: { display: true, text: "Performance Metrics" },
                },
                scales: {
                  y: { beginAtZero: true, max: 100 },
                },
              }}
            />
          </div>

          <h5 className="text-center mt-4">
            🏆 Overall Score: <span style={{ color: "#007bff" }}>{result.overall}%</span>
          </h5>
        </div>
      )}
    </div>
  );
}

export default Evaluation;
