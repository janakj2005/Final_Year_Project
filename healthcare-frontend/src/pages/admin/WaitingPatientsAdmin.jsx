import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import dashboardService from "../../services/dashboardService";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function WaitingPatientsAdmin() {
  const { user } = useAuth();
  const facilityId = user?.facilityId || 1;

  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadWaiting = async () => {
    try {
      setLoading(true);
      const data = await dashboardService.getGhAdminWaitingPatients(facilityId);
      setPatients(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load hospital waiting queue.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadWaiting();
  }, [facilityId]);

  return (
    <div className="waiting-patients-admin-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">⏳ Hospital Waiting Queue Surveillance</h1>
          <p className="page-subtitle">
            Patients registered and triaged waiting for doctor assignment or consultation
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadWaiting} disabled={loading}>
            🔄 Refresh
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Currently Queued Patients ({patients.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : patients.length === 0 ? (
            <div className="table-empty">No patients currently queued in the waiting list.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>Predicted Risk</th>
                    <th>Confidence</th>
                    <th>Assigned Doctor</th>
                    <th>Status</th>
                    <th>Wait Time</th>
                  </tr>
                </thead>
                <tbody>
                  {patients.map((p) => (
                    <tr key={p.visitId || p.id}>
                      <td style={{ fontWeight: "700" }}>{p.visitNumber}</td>
                      <td>
                        <strong>{p.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{p.patientNumber}</div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={p.predictedRiskLevel} confidence={p.riskConfidence} />
                      </td>
                      <td>
                        {p.riskConfidence != null ? `${(p.riskConfidence * 100).toFixed(1)}%` : "—"}
                      </td>
                      <td>{p.doctorName || "Unassigned"}</td>
                      <td>
                        <StatusBadge status={p.status} />
                      </td>
                      <td>{p.waitingTimeMinutes ? `${p.waitingTimeMinutes} mins` : "Just added"}</td>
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

export default WaitingPatientsAdmin;
