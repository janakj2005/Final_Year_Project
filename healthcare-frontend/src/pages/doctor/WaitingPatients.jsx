import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import triageService from "../../services/triageService";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function WaitingPatients() {
  const navigate = useNavigate();
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadWaiting = async () => {
    try {
      setLoading(true);
      const data = await triageService.getPriorityQueue();
      setPatients(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load waiting patients.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadWaiting();
  }, []);

  return (
    <div className="waiting-patients-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">⏳ Waiting Patients Queue</h1>
          <p className="page-subtitle">
            All patients waiting for doctor consultation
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
          <h2 className="card-title">Waiting Queue ({patients.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : patients.length === 0 ? (
            <div className="table-empty">No patients currently in the waiting queue.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>ML Risk Level</th>
                    <th>Confidence</th>
                    <th>Vitals (BP/SpO2/HR)</th>
                    <th>Symptoms</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {patients.map((p) => (
                    <tr key={p.id}>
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
                      <td>
                        {p.systolicBp && p.diastolicBp ? `${p.systolicBp}/${p.diastolicBp}` : "—"} mmHg • {p.oxygenSaturation || "—"}% • {p.heartRate || "—"} bpm
                      </td>
                      <td style={{ maxWidth: "200px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        {p.symptoms || "—"}
                      </td>
                      <td>
                        <StatusBadge status={p.status} />
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate(`/phc-doctor/visit/${p.id}`)}
                        >
                          🩺 Examine Patient
                        </button>
                      </td>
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

export default WaitingPatients;
