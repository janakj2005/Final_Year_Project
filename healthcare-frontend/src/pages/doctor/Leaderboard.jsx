import { useEffect, useState } from "react";
import doctorService from "../../services/doctorService";

export function Leaderboard() {
  const [leaderboard, setLeaderboard] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadLeaderboard = async () => {
    try {
      setLoading(true);
      const data = await doctorService.getGlobalLeaderboard();
      setLeaderboard(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load doctor performance leaderboard.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadLeaderboard();
  }, []);

  return (
    <div className="leaderboard-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🏆 Doctor Clinical Leaderboard</h1>
          <p className="page-subtitle">
            Top clinical practitioners ranked by points, case turnaround times, and patient outcomes
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadLeaderboard} disabled={loading}>
            🔄 Refresh
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Ranking of Top Doctors</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : leaderboard.length === 0 ? (
            <div className="table-empty">No leaderboard entries available yet.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Rank</th>
                    <th>Doctor Name</th>
                    <th>Facility</th>
                    <th>Total Points</th>
                    <th>Performance Rating</th>
                    <th>Avg Response Time</th>
                    <th>Total Cases</th>
                    <th>Rewarded / Penalized</th>
                  </tr>
                </thead>
                <tbody>
                  {leaderboard.map((doc, idx) => {
                    const isTop3 = idx < 3;
                    const medal = idx === 0 ? "🥇" : idx === 1 ? "🥈" : idx === 2 ? "🥉" : `#${idx + 1}`;

                    return (
                      <tr key={doc.doctorId || idx} style={{ backgroundColor: idx === 0 ? "#fefce8" : undefined }}>
                        <td style={{ fontSize: isTop3 ? "18px" : "14px", fontWeight: "800" }}>
                          {medal}
                        </td>
                        <td>
                          <strong>Dr. {doc.doctorName}</strong>
                        </td>
                        <td>{doc.facilityName || "Primary Facility"}</td>
                        <td>
                          <span style={{ fontSize: "16px", fontWeight: "800", color: "var(--primary)" }}>
                            {doc.totalPoints || 0} pts
                          </span>
                        </td>
                        <td>
                          <span className="status-badge status-green">
                            {doc.performanceRating || "EXCELLENT"}
                          </span>
                        </td>
                        <td>
                          {doc.averageResponseTimeMinutes ? `${doc.averageResponseTimeMinutes.toFixed(1)} mins` : "—"}
                        </td>
                        <td>{doc.totalCases || 0}</td>
                        <td>
                          <span style={{ color: "var(--low-green)", fontWeight: "700" }}>+{doc.rewardedCases || 0}</span>
                          {" / "}
                          <span style={{ color: "var(--critical-red)", fontWeight: "700" }}>-{doc.penaltyCases || 0}</span>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default Leaderboard;
