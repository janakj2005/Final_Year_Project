import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import dashboardService from "../../services/dashboardService";
import doctorService from "../../services/doctorService";

export function DoctorManagement() {
  const { user } = useAuth();
  const facilityId = user?.facilityId || 1;

  const [doctors, setDoctors] = useState([]);
  const [leaderboard, setLeaderboard] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadDoctors = async () => {
    try {
      setLoading(true);
      const [docData, leaderData] = await Promise.all([
        dashboardService.getGhAdminDoctorPerformance(facilityId).catch(() => []),
        doctorService.getFacilityLeaderboard(facilityId).catch(() => []),
      ]);
      setDoctors(docData || []);
      setLeaderboard(leaderData || []);
      setError("");
    } catch (err) {
      setError("Failed to load doctor performance directory.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDoctors();
  }, [facilityId]);

  return (
    <div className="doctor-management-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">👨‍⚕️ Doctor Clinical Performance & Leaderboards</h1>
          <p className="page-subtitle">
            Surveillance of physician response times, caseloads, and reward point distributions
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
          <h2 className="card-title">Hospital Doctors Roster & Metrics ({doctors.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : doctors.length === 0 ? (
            <div className="table-empty">No doctor performance data available for this hospital.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Doctor Name</th>
                    <th>Total Reward Points</th>
                    <th>Rating</th>
                    <th>Average Turnaround</th>
                    <th>Total Handled Cases</th>
                    <th>Rewarded (+10)</th>
                    <th>Penalized (-5)</th>
                    <th>Neutral</th>
                  </tr>
                </thead>
                <tbody>
                  {doctors.map((doc, idx) => (
                    <tr key={doc.doctorId || idx}>
                      <td>
                        <strong>Dr. {doc.doctorName}</strong>
                      </td>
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
                      <td>
                        {doc.averageResponseTimeMinutes ? `${doc.averageResponseTimeMinutes.toFixed(1)} mins` : "—"}
                      </td>
                      <td>{doc.totalCases || 0}</td>
                      <td>
                        <span style={{ color: "var(--low-green)", fontWeight: "700" }}>+{doc.rewardedCases || 0}</span>
                      </td>
                      <td>
                        <span style={{ color: "var(--critical-red)", fontWeight: "700" }}>-{doc.penaltyCases || 0}</span>
                      </td>
                      <td>{doc.neutralCases || 0}</td>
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

export default DoctorManagement;
