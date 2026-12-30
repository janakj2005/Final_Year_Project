import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import doctorService from "../../services/doctorService";
import StatCard from "../../components/common/StatCard";

export function DoctorPerformance() {
  const { user } = useAuth();
  const [summary, setSummary] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadPerformance = async () => {
      if (!user?.staffId) return;
      try {
        setLoading(true);
        const [sumData, histData] = await Promise.all([
          doctorService.getDoctorSummary(user.staffId),
          doctorService.getDoctorPerformanceHistory(user.staffId).catch(() => []),
        ]);
        setSummary(sumData);
        setHistory(histData || []);
      } catch (err) {
        setError("Failed to load doctor performance analytics.");
      } finally {
        setLoading(false);
      }
    };
    loadPerformance();
  }, [user?.staffId]);

  return (
    <div className="doctor-performance-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">⭐ My Performance & Reward Points</h1>
          <p className="page-subtitle">
            Clinical response speed, case quality, and reward point allocations
          </p>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Summary KPI Cards */}
      <div className="stats-grid">
        <StatCard
          title="Total Reward Points"
          value={summary?.totalPoints ?? 0}
          icon="🏆"
          variant="secondary"
          subtitle="Cumulative clinical score"
        />
        <StatCard
          title="Performance Rating"
          value={summary?.performanceRating || "EXCELLENT"}
          icon="⭐"
          variant="primary"
          subtitle="Based on turnaround times"
        />
        <StatCard
          title="Avg Response Time"
          value={summary?.averageResponseTimeMinutes ? `${summary.averageResponseTimeMinutes.toFixed(1)} mins` : "—"}
          icon="⏱️"
          variant="default"
          subtitle="From triage to consultation"
        />
        <StatCard
          title="Total Treated Cases"
          value={summary?.totalCases ?? 0}
          icon="🩺"
          variant="success"
          subtitle="Successfully closed cases"
        />
      </div>

      {/* Case Category Breakdown */}
      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">📊 Case Point Breakdown</h2>
        </div>
        <div className="card-body">
          <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(200px, 1fr))", gap: "16px" }}>
            <div style={{ padding: "16px", background: "#f0fdf4", borderRadius: "10px", border: "1px solid var(--low-border)" }}>
              <span style={{ fontSize: "12px", color: "#065f46", fontWeight: "700", textTransform: "uppercase" }}>
                Rewarded Cases (+10 pts)
              </span>
              <div style={{ fontSize: "28px", fontWeight: "800", color: "var(--low-green)", marginTop: "4px" }}>
                {summary?.rewardedCases ?? 0}
              </div>
              <p style={{ fontSize: "12px", color: "var(--text-muted)", marginTop: "4px" }}>
                Response time under target threshold
              </p>
            </div>

            <div style={{ padding: "16px", background: "#fef2f2", borderRadius: "10px", border: "1px solid var(--critical-border)" }}>
              <span style={{ fontSize: "12px", color: "#991b1b", fontWeight: "700", textTransform: "uppercase" }}>
                Penalty Cases (-5 pts)
              </span>
              <div style={{ fontSize: "28px", fontWeight: "800", color: "var(--critical-red)", marginTop: "4px" }}>
                {summary?.penaltyCases ?? 0}
              </div>
              <p style={{ fontSize: "12px", color: "var(--text-muted)", marginTop: "4px" }}>
                Delayed triage response
              </p>
            </div>

            <div style={{ padding: "16px", background: "#f8fafc", borderRadius: "10px", border: "1px solid var(--border-color)" }}>
              <span style={{ fontSize: "12px", color: "#475569", fontWeight: "700", textTransform: "uppercase" }}>
                Neutral Cases (0 pts)
              </span>
              <div style={{ fontSize: "28px", fontWeight: "800", color: "var(--text-main)", marginTop: "4px" }}>
                {summary?.neutralCases ?? 0}
              </div>
              <p style={{ fontSize: "12px", color: "var(--text-muted)", marginTop: "4px" }}>
                Standard response time
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Case Performance History Table */}
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">📜 Individual Case Logs ({history.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : history.length === 0 ? (
            <div className="table-empty">No individual case history records yet.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>Response Time</th>
                    <th>Points Awarded</th>
                    <th>Result Type</th>
                    <th>Timestamp</th>
                  </tr>
                </thead>
                <tbody>
                  {history.map((h) => (
                    <tr key={h.id}>
                      <td style={{ fontWeight: "700" }}>{h.visitNumber || `#${h.id}`}</td>
                      <td>{h.patientName || "Patient"}</td>
                      <td>{h.responseTimeMinutes ? `${h.responseTimeMinutes.toFixed(1)} mins` : "—"}</td>
                      <td style={{ fontWeight: "800", color: h.pointsAwarded > 0 ? "var(--low-green)" : h.pointsAwarded < 0 ? "var(--critical-red)" : "inherit" }}>
                        {h.pointsAwarded > 0 ? `+${h.pointsAwarded}` : h.pointsAwarded}
                      </td>
                      <td>
                        <span className={`status-badge ${h.rewardType === "REWARD" ? "status-green" : h.rewardType === "PENALTY" ? "status-red" : "status-gray"}`}>
                          {h.rewardType || "STANDARD"}
                        </span>
                      </td>
                      <td>{h.createdAt ? new Date(h.createdAt).toLocaleString() : "—"}</td>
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

export default DoctorPerformance;
