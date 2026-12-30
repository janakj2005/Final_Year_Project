import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import dashboardService from "../../services/dashboardService";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function CriticalPatients() {
  const { user } = useAuth();
  const facilityId = user?.facilityId || 1;

  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadCritical = async () => {
    try {
      setLoading(true);
      const data = await dashboardService.getGhAdminCriticalPatients(facilityId);
      setPatients(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load critical patients surveillance data.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCritical();
  }, [facilityId]);

  return (
    <div className="critical-patients-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🚨 Critical Patients Active Surveillance</h1>
          <p className="page-subtitle">
            Patients identified with critical risk factors across emergency and general wards
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadCritical} disabled={loading}>
            🔄 Refresh
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Critical Risk Cases ({patients.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : patients.length === 0 ? (
            <div className="table-empty">No active critical patients detected.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>Risk Assessment</th>
                    <th>Confidence</th>
                    <th>Vitals (BP/SpO2/HR)</th>
                    <th>Symptoms</th>
                    <th>Status</th>
                    <th>Facility</th>
                  </tr>
                </thead>
                <tbody>
                  {patients.map((cp) => (
                    <tr key={cp.visitId || cp.id} style={{ backgroundColor: "#fef2f2" }}>
                      <td style={{ fontWeight: "700" }}>{cp.visitNumber}</td>
                      <td>
                        <strong>{cp.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{cp.patientNumber}</div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={cp.predictedRiskLevel || "CRITICAL"} confidence={cp.riskConfidence} />
                      </td>
                      <td>
                        {cp.riskConfidence != null ? `${(cp.riskConfidence * 100).toFixed(1)}%` : "—"}
                      </td>
                      <td>
                        {cp.systolicBp && cp.diastolicBp ? `${cp.systolicBp}/${cp.diastolicBp}` : "—"} mmHg • {cp.oxygenSaturation || "—"}% • {cp.heartRate || "—"} bpm
                      </td>
                      <td style={{ maxWidth: "250px" }}>{cp.symptoms || "—"}</td>
                      <td>
                        <StatusBadge status={cp.status} />
                      </td>
                      <td>{cp.facilityName || "GH"}</td>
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

export default CriticalPatients;
