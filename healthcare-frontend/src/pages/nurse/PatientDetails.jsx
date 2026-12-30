import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import patientService from "../../services/patientService";
import triageService from "../../services/triageService";
import referralService from "../../services/referralService";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function PatientDetails() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [patient, setPatient] = useState(null);
  const [visits, setVisits] = useState([]);
  const [referrals, setReferrals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchPatientData = async () => {
      try {
        setLoading(true);
        const [patientData, visitsData, referralsData] = await Promise.all([
          patientService.getPatientById(id),
          triageService.getPatientVisits(id).catch(() => []),
          referralService.getPatientReferrals(id).catch(() => []),
        ]);
        setPatient(patientData);
        setVisits(visitsData || []);
        setReferrals(referralsData || []);
      } catch (err) {
        setError("Failed to load patient history records.");
      } finally {
        setLoading(false);
      }
    };
    fetchPatientData();
  }, [id]);

  if (loading) {
    return (
      <div style={{ display: "flex", justifyContent: "center", padding: "60px" }}>
        <div className="spinner"></div>
      </div>
    );
  }

  if (error || !patient) {
    return (
      <div>
        <div className="alert-box alert-error">{error || "Patient not found."}</div>
        <button className="btn btn-secondary" onClick={() => navigate("/nurse/patients")}>
          ← Back to Directory
        </button>
      </div>
    );
  }

  return (
    <div className="patient-details-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">{patient.fullName}</h1>
          <p className="page-subtitle">
            Patient No: <strong>{patient.patientNumber}</strong> • Registered at: {patient.facilityName}
          </p>
        </div>
        <div className="header-actions">
          <button
            className="btn btn-primary"
            onClick={() => navigate(`/nurse/triage?patientId=${patient.id}`)}
          >
            🩺 New Triage Visit
          </button>
          <button className="btn btn-secondary" onClick={() => navigate("/nurse/patients")}>
            ← Back to Directory
          </button>
        </div>
      </div>

      {/* Demographics Card */}
      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">👤 Patient Clinical Profile</h2>
        </div>
        <div className="card-body">
          <div className="vitals-summary-grid">
            <div className="vital-tile">
              <span className="vital-label">Gender</span>
              <div className="vital-value" style={{ fontSize: "15px" }}>{patient.gender}</div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Date of Birth</span>
              <div className="vital-value" style={{ fontSize: "15px" }}>{patient.dateOfBirth}</div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Blood Group</span>
              <div className="vital-value" style={{ fontSize: "15px" }}>
                {patient.bloodGroup ? patient.bloodGroup.replace("_POSITIVE", "+").replace("_NEGATIVE", "-") : "—"}
              </div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Contact Phone</span>
              <div className="vital-value" style={{ fontSize: "15px" }}>{patient.phone || "—"}</div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Emergency Phone</span>
              <div className="vital-value" style={{ fontSize: "15px" }}>{patient.emergencyContact || "—"}</div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Facility</span>
              <div className="vital-value" style={{ fontSize: "14px" }}>{patient.facilityName || "—"}</div>
            </div>
          </div>

          <div style={{ marginTop: "16px", display: "grid", gridTemplateColumns: "1fr 1fr", gap: "16px" }}>
            <div style={{ padding: "14px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--border-color)" }}>
              <strong style={{ fontSize: "13px", color: "#334155" }}>Chronic Conditions:</strong>
              <div style={{ marginTop: "6px", display: "flex", gap: "8px", flexWrap: "wrap" }}>
                {patient.diabetes && <span className="status-badge status-red">Diabetes</span>}
                {patient.hypertension && <span className="status-badge status-amber">Hypertension</span>}
                {patient.asthma && <span className="status-badge status-blue">Asthma</span>}
                {patient.heartDisease && <span className="status-badge status-red">Heart Disease</span>}
                {!patient.diabetes && !patient.hypertension && !patient.asthma && !patient.heartDisease && (
                  <span style={{ fontSize: "13px", color: "var(--text-muted)" }}>None recorded</span>
                )}
              </div>
            </div>

            <div style={{ padding: "14px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--border-color)" }}>
              <strong style={{ fontSize: "13px", color: "#334155" }}>Allergies & Existing Illness:</strong>
              <p style={{ fontSize: "13px", color: "var(--text-main)", marginTop: "4px" }}>
                Allergies: {patient.allergies || "None declared"} | Existing: {patient.existingDiseases || "None declared"}
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Clinical Visits Timeline */}
      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">🩺 Clinical Visit History ({visits.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {visits.length === 0 ? (
            <div className="table-empty">No clinical visits recorded yet for this patient.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Status</th>
                    <th>Predicted Risk</th>
                    <th>Vitals (BP/HR/SpO2)</th>
                    <th>Symptoms</th>
                    <th>Final Diagnosis</th>
                    <th>Prescription</th>
                  </tr>
                </thead>
                <tbody>
                  {visits.map((v) => (
                    <tr key={v.id}>
                      <td style={{ fontWeight: "700" }}>{v.visitNumber}</td>
                      <td>
                        <StatusBadge status={v.status} />
                      </td>
                      <td>
                        <RiskBadge riskLevel={v.predictedRiskLevel} confidence={v.riskConfidence} />
                      </td>
                      <td>
                        {v.systolicBp && v.diastolicBp ? `${v.systolicBp}/${v.diastolicBp}` : "—"} mmHg • {v.heartRate || "—"} bpm • {v.oxygenSaturation || "—"}%
                      </td>
                      <td style={{ maxWidth: "200px" }}>{v.symptoms || "—"}</td>
                      <td>{v.finalDiagnosis || "Pending diagnosis"}</td>
                      <td style={{ maxWidth: "200px" }}>{v.prescription || "—"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Referral History */}
      {referrals.length > 0 && (
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">🚑 Referral History ({referrals.length})</h2>
          </div>
          <div className="card-body" style={{ padding: "0" }}>
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Referral #</th>
                    <th>From PHC</th>
                    <th>To GH</th>
                    <th>Priority</th>
                    <th>Status</th>
                    <th>Reason</th>
                  </tr>
                </thead>
                <tbody>
                  {referrals.map((r) => (
                    <tr key={r.id}>
                      <td style={{ fontWeight: "700" }}>{r.referralNumber}</td>
                      <td>{r.referredFromFacilityName || "PHC"}</td>
                      <td>{r.referredToFacilityName || "GH"}</td>
                      <td>
                        <RiskBadge riskLevel={r.priority} />
                      </td>
                      <td>
                        <StatusBadge status={r.status} />
                      </td>
                      <td>{r.reason || "—"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default PatientDetails;
