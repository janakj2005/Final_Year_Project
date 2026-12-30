import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import triageService from "../../services/triageService";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function PriorityQueue() {
  const [queue, setQueue] = useState([]);
  const [filterRisk, setFilterRisk] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadQueue = async () => {
    try {
      setLoading(true);
      const data = await triageService.getPriorityQueue();
      setQueue(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load priority patient queue.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadQueue();
    const interval = setInterval(loadQueue, 15000); // refresh every 15s
    return () => clearInterval(interval);
  }, []);

  const filteredQueue = queue.filter((item) => {
    if (filterRisk === "ALL") return true;
    return String(item.predictedRiskLevel).toUpperCase() === filterRisk;
  });

  return (
    <div className="priority-queue-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🚨 Patient Priority Queue</h1>
          <p className="page-subtitle">
            Real-time queue ranked by Machine Learning severity classification
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadQueue} disabled={loading}>
            🔄 Refresh Queue
          </button>
          <Link to="/nurse/triage" className="btn btn-primary">
            ➕ New Triage
          </Link>
        </div>
      </div>

      {/* Filter Tabs */}
      <div style={{ display: "flex", gap: "8px", marginBottom: "20px", flexWrap: "wrap" }}>
        {["ALL", "CRITICAL", "HIGH", "MODERATE", "LOW"].map((risk) => (
          <button
            key={risk}
            className={`btn btn-sm ${filterRisk === risk ? "btn-primary" : "btn-secondary"}`}
            onClick={() => setFilterRisk(risk)}
          >
            {risk} ({risk === "ALL" ? queue.length : queue.filter((q) => String(q.predictedRiskLevel).toUpperCase() === risk).length})
          </button>
        ))}
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">
            Priority Ranked Waiting Patients ({filteredQueue.length})
          </h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading && queue.length === 0 ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filteredQueue.length === 0 ? (
            <div className="table-empty">No patients in the queue for the selected filter.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Rank</th>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>ML Risk Level</th>
                    <th>Confidence</th>
                    <th>Vitals (BP / SpO2 / HR)</th>
                    <th>Symptoms</th>
                    <th>Status</th>
                    <th>Facility</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredQueue.map((item, idx) => (
                    <tr key={item.id} style={{ backgroundColor: item.predictedRiskLevel === "CRITICAL" ? "#fef2f2" : undefined }}>
                      <td style={{ fontWeight: "800", color: item.predictedRiskLevel === "CRITICAL" ? "var(--critical-red)" : "var(--text-main)" }}>
                        #{idx + 1}
                      </td>
                      <td style={{ fontWeight: "700" }}>{item.visitNumber}</td>
                      <td>
                        <strong>{item.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>
                          {item.patientNumber}
                        </div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={item.predictedRiskLevel} confidence={item.riskConfidence} />
                      </td>
                      <td>
                        {item.riskConfidence != null
                          ? `${(item.riskConfidence * 100).toFixed(1)}%`
                          : "—"}
                      </td>
                      <td>
                        {item.systolicBp && item.diastolicBp ? `${item.systolicBp}/${item.diastolicBp}` : "—"} mmHg • {item.oxygenSaturation || "—"}% SpO2 • {item.heartRate || "—"} bpm
                      </td>
                      <td style={{ maxWidth: "220px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        {item.symptoms || "—"}
                      </td>
                      <td>
                        <StatusBadge status={item.status} />
                      </td>
                      <td>{item.facilityName || "—"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default PriorityQueue;
