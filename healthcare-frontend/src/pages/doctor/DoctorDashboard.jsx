import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import triageService from "../../services/triageService";
import doctorService from "../../services/doctorService";
import referralService from "../../services/referralService";
import StatCard from "../../components/common/StatCard";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function DoctorDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [patients, setPatients] = useState([]);
  const [referrals, setReferrals] = useState([]);
  const [performance, setPerformance] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const [priorityData, perfData, refData] = await Promise.all([
        triageService.getPriorityQueue().catch(() => []),
        user?.staffId
          ? doctorService.getDoctorSummary(user.staffId).catch(() => null)
          : null,
        referralService.getAllReferrals().catch(() => []),
      ]);
      setPatients(priorityData || []);
      setPerformance(perfData);
      setReferrals(refData || []);
      setError("");
    } catch (err) {
      setError("Failed to load doctor dashboard data.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, [user?.staffId]);

  const criticalCases = patients.filter(
    (p) => String(p.predictedRiskLevel).toUpperCase() === "CRITICAL"
  ).length;

  const activeReferrals = referrals.filter(
    (r) => r.status !== "CANCELLED" && r.status !== "REJECTED"
  );

  const getStepClass = (currentStatus, stepName) => {
    const statusOrder = ["PENDING", "ACCEPTED", "IN_TRANSIT", "ARRIVED", "COMPLETED"];
    const stepIndices = {
      PENDING: 0,
      ACCEPTED: 1,
      IN_TRANSIT: 2,
      ARRIVED: 3,
      COMPLETED: 4,
    };
    const currentIdx = stepIndices[currentStatus] ?? 0;
    const targetIdx = stepIndices[stepName] ?? 0;

    if (currentIdx > targetIdx) return "pipeline-step-done";
    if (currentIdx === targetIdx) return "pipeline-step-active";
    return "pipeline-step-pending";
  };

  return (
    <div className="doctor-dashboard-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Doctor Consultation Dashboard</h1>
          <p className="page-subtitle">
            Welcome, Dr. {user?.fullName || user?.username} — {user?.specialization || "Primary Care Physician"} ({user?.facilityName || "PHC Central"})
          </p>
        </div>
        <div className="header-actions">
          <Link to="/phc-doctor/referrals" className="btn btn-primary">
            🚑 All Dispatched Referrals ({referrals.length})
          </Link>
          <Link to="/phc-doctor/performance" className="btn btn-secondary">
            ⭐ My Performance
          </Link>
        </div>
      </div>

      {/* Doctor Performance Summary Banner */}
      {performance && (
        <div className="card" style={{ marginBottom: "24px", background: "linear-gradient(135deg, #ffffff 0%, #f8fafc 100%)" }}>
          <div className="card-body" style={{ padding: "20px 24px" }}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: "16px" }}>
              <div style={{ display: "flex", alignItems: "center", gap: "14px" }}>
                <div style={{ fontSize: "32px", background: "#eef2ff", width: "54px", height: "54px", borderRadius: "50%", display: "flex", alignItems: "center", justifyContent: "center" }}>
                  👨‍⚕️
                </div>
                <div>
                  <h3 style={{ fontSize: "16px", fontWeight: "700" }}>
                    Dr. {performance.doctorName || user?.fullName}
                  </h3>
                  <div style={{ display: "flex", gap: "8px", marginTop: "4px" }}>
                    <span className="status-badge status-green">
                      Rating: {performance.performanceRating || "EXCELLENT"}
                    </span>
                    <span className="status-badge status-purple">
                      {performance.totalPoints || 0} Reward Points
                    </span>
                  </div>
                </div>
              </div>

              <div style={{ display: "flex", gap: "24px", flexWrap: "wrap" }}>
                <div>
                  <span style={{ fontSize: "11px", color: "var(--text-muted)", textTransform: "uppercase", fontWeight: "600" }}>Total Cases</span>
                  <div style={{ fontSize: "20px", fontWeight: "800" }}>{performance.totalCases || 0}</div>
                </div>
                <div>
                  <span style={{ fontSize: "11px", color: "var(--text-muted)", textTransform: "uppercase", fontWeight: "600" }}>Avg Response</span>
                  <div style={{ fontSize: "20px", fontWeight: "800" }}>
                    {performance.averageResponseTimeMinutes ? `${performance.averageResponseTimeMinutes.toFixed(1)}m` : "—"}
                  </div>
                </div>
                <div>
                  <span style={{ fontSize: "11px", color: "var(--text-muted)", textTransform: "uppercase", fontWeight: "600" }}>Rewarded Cases</span>
                  <div style={{ fontSize: "20px", fontWeight: "800", color: "var(--low-green)" }}>{performance.rewardedCases || 0}</div>
                </div>
                <div>
                  <span style={{ fontSize: "11px", color: "var(--text-muted)", textTransform: "uppercase", fontWeight: "600" }}>GH Referrals</span>
                  <div style={{ fontSize: "20px", fontWeight: "800", color: "#3b82f6" }}>{referrals.length}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* KPI Stats */}
      <div className="stats-grid">
        <StatCard
          title="Waiting Queue"
          value={patients.length}
          icon="⏳"
          variant="primary"
          subtitle="Triage completed, awaiting consult"
        />
        <StatCard
          title="Critical Patients"
          value={criticalCases}
          icon="🚨"
          variant="critical"
          subtitle="Immediate consultation needed"
        />
        <StatCard
          title="Dispatched to GH"
          value={activeReferrals.length}
          icon="🚑"
          variant="secondary"
          subtitle="Active PHC → GH Emergency Referrals"
          onClick={() => navigate("/phc-doctor/referrals")}
        />
        <StatCard
          title="Leaderboard Rank"
          value="#1"
          icon="⭐"
          variant="warning"
          subtitle="View top facility doctors"
          onClick={() => navigate("/phc-doctor/leaderboard")}
        />
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Dispatched PHC -> GH Referrals Live Tracker */}
      {referrals.length > 0 && (
        <div className="card" style={{ marginBottom: "24px", border: "1px solid #e0e7ff" }}>
          <div className="card-header" style={{ background: "#f8faff", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <div>
              <h2 className="card-title" style={{ color: "#3730a3", display: "flex", alignItems: "center", gap: "8px" }}>
                <span>🚑</span> Dispatched PHC → GH Referrals Live Flow ({referrals.length})
              </h2>
              <p className="card-subtitle">Real-time status of patients referred from this clinic to General Hospitals</p>
            </div>
            <Link to="/phc-doctor/referrals" className="btn btn-sm btn-secondary">
              View All Referrals →
            </Link>
          </div>
          <div className="card-body" style={{ padding: "0" }}>
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Referral #</th>
                    <th>Patient Name</th>
                    <th>Priority</th>
                    <th>Destination Hospital</th>
                    <th>Live Referral Flow Status</th>
                    <th>Referral Reason</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {referrals.slice(0, 5).map((r) => (
                    <tr key={r.id}>
                      <td style={{ fontWeight: "700", color: "#4338ca" }}>{r.referralNumber}</td>
                      <td>
                        <strong>{r.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{r.patientNumber}</div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={r.priority} />
                      </td>
                      <td>
                        <strong>{r.referredToFacilityName || "Chennai Government Hospital"}</strong>
                      </td>
                      <td>
                        <div style={{ display: "flex", alignItems: "center", gap: "6px", flexWrap: "wrap" }}>
                          <span style={{ fontSize: "11px", padding: "2px 6px", borderRadius: "4px", background: r.status === "PENDING" ? "#fef3c7" : "#dcfce7", color: r.status === "PENDING" ? "#92400e" : "#166534", fontWeight: "600" }}>
                            1. PHC Dispatched ✓
                          </span>
                          <span style={{ color: "#cbd5e1" }}>➔</span>
                          <span style={{ fontSize: "11px", padding: "2px 6px", borderRadius: "4px", background: ["ACCEPTED", "IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(r.status) ? "#dcfce7" : "#f1f5f9", color: ["ACCEPTED", "IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(r.status) ? "#166534" : "#94a3b8", fontWeight: "600" }}>
                            2. GH Accepted
                          </span>
                          <span style={{ color: "#cbd5e1" }}>➔</span>
                          <span style={{ fontSize: "11px", padding: "2px 6px", borderRadius: "4px", background: ["IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(r.status) ? "#dbeafe" : "#f1f5f9", color: ["IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(r.status) ? "#1e40af" : "#94a3b8", fontWeight: "600" }}>
                            3. In Transit 🚑
                          </span>
                          <span style={{ color: "#cbd5e1" }}>➔</span>
                          <span style={{ fontSize: "11px", padding: "2px 6px", borderRadius: "4px", background: ["ARRIVED", "COMPLETED"].includes(r.status) ? "#f3e8ff" : "#f1f5f9", color: ["ARRIVED", "COMPLETED"].includes(r.status) ? "#6b21a8" : "#94a3b8", fontWeight: "600" }}>
                            4. GH Admitted 🏥
                          </span>
                        </div>
                      </td>
                      <td style={{ maxWidth: "180px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        {r.reason || "—"}
                      </td>
                      <td>
                        <StatusBadge status={r.status} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* Patient Priority Queue Table */}
      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">🚨 Priority Consultation Queue</h2>
            <p className="card-subtitle">Select patient to begin examination, diagnosis, and treatment</p>
          </div>
          <button className="btn btn-sm btn-secondary" onClick={loadDashboard}>
            🔄 Refresh
          </button>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : patients.length === 0 ? (
            <div className="table-empty">No patients currently waiting for doctor consultation.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>ML Risk Level</th>
                    <th>Confidence</th>
                    <th>Vitals (BP / SpO2 / HR)</th>
                    <th>Symptoms</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {patients.map((p) => (
                    <tr key={p.id} style={{ backgroundColor: p.predictedRiskLevel === "CRITICAL" ? "#fef2f2" : undefined }}>
                      <td style={{ fontWeight: "700" }}>{p.visitNumber}</td>
                      <td>
                        <strong>{p.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{p.patientNumber}</div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={p.predictedRiskLevel} confidence={p.riskConfidence} />
                      </td>
                      <td>
                        {p.riskConfidence != null
                          ? `${(p.riskConfidence * 100).toFixed(1)}%`
                          : "—"}
                      </td>
                      <td>
                        {p.systolicBp && p.diastolicBp ? `${p.systolicBp}/${p.diastolicBp}` : "—"} mmHg • {p.oxygenSaturation || "—"}% SpO2 • {p.heartRate || "—"} bpm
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
                          🩺 Consult Patient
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

export default DoctorDashboard;