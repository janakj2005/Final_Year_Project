import { useEffect, useState } from "react";
import doctorService from "../../services/doctorService";

export function StateDoctors() {
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadDoctors = async () => {
    try {
      setLoading(true);
      const data = await doctorService.getGlobalLeaderboard();
      setDoctors(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load statewide doctor leaderboard.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDoctors();
  }, []);

  return (
    <div className="state-doctors-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🏆 Statewide Physician Performance & Honor Roll</h1>
          <p className="page-subtitle">
            Tamil Nadu State Health Mission — Best practicing physicians ranked by turnaround speed and care quality
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadDoctors} disabled={loading}>
            🔄 Refresh
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Top Performing Physicians Statewide ({doctors.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : doctors.length === 0 ? (
            <div className="table-empty">No doctor performance entries available.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Rank</th>
                    <th>Physician</th>
                    <th>Facility & District</th>
                    <th>Reward Points</th>
                    <th>Rating</th>
                    <th>Avg Response Time</th>
                    <th>Total Discharged Cases</th>
                  </tr>
                </thead>
                <tbody>
                  {doctors.map((doc, idx) => (
                    <tr key={doc.doctorId || idx}>
                      <td style={{ fontWeight: "800" }}>#{idx + 1}</td>
                      <td>
                        <strong>Dr. {doc.doctorName}</strong>
                      </td>
                      <td>{doc.facilityName || "State Medical Center"}</td>
                      <td>
                        <span style={{ fontSize: "15px", fontWeight: "800", color: "var(--primary)" }}>
                          {doc.totalPoints || 0} pts
                        </span>
                      </td>
                      <td>
                        <span className="status-badge status-green">
                          {doc.performanceRating || "EXCELLENT"}
                        </span>
                      </td>
                      <td>{doc.averageResponseTimeMinutes ? `${doc.averageResponseTimeMinutes.toFixed(1)} mins` : "—"}</td>
                      <td>{doc.totalCases || 0}</td>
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

export default StateDoctors;
