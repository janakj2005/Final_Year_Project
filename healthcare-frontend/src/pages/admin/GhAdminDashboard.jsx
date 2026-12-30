import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import dashboardService from "../../services/dashboardService";
import StatCard from "../../components/common/StatCard";
import TrendBarChart from "../../components/common/TrendBarChart";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function GhAdminDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const facilityId = user?.facilityId || 1;

  const [dashboard, setDashboard] = useState(null);
  const [criticalPatients, setCriticalPatients] = useState([]);
  const [waitingPatients, setWaitingPatients] = useState([]);
  const [visitTrend, setVisitTrend] = useState([]);
  const [treatmentTrend, setTreatmentTrend] = useState([]);
  const [referralTrend, setReferralTrend] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadAdminData = async () => {
    try {
      setLoading(true);
      const [dashData, critData, waitData, vTrend, tTrend, rTrend] =
        await Promise.all([
          dashboardService.getGhAdminDashboard(facilityId).catch(() => null),
          dashboardService.getGhAdminCriticalPatients(facilityId).catch(() => []),
          dashboardService.getGhAdminWaitingPatients(facilityId).catch(() => []),
          dashboardService.getGhAdminVisitTrend(facilityId).catch(() => []),
          dashboardService.getGhAdminTreatmentTrend(facilityId).catch(() => []),
          dashboardService.getGhAdminReferralTrend(facilityId).catch(() => []),
        ]);

      setDashboard(dashData);
      setCriticalPatients(critData || []);
      setWaitingPatients(waitData || []);
      setVisitTrend(vTrend || []);
      setTreatmentTrend(tTrend || []);
      setReferralTrend(rTrend || []);
      setError("");
    } catch (err) {
      setError("Failed to load GH Admin hospital analytics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAdminData();
  }, [facilityId]);

  return (
    <div className="gh-admin-dashboard-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Hospital Administration Command Center</h1>
          <p className="page-subtitle">
            Overview & Operational Surveillance — {user?.facilityName || "General Hospital"} (Facility #{facilityId})
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadAdminData} disabled={loading}>
            🔄 Refresh Analytics
          </button>
          <Link to="/gh-admin/inventory" className="btn btn-primary">
            📦 Pharmacy Inventory
          </Link>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Hospital KPI Stats */}
      <div className="stats-grid">
        <StatCard
          title="Total Hospital Visits"
          value={dashboard?.totalVisits ?? waitingPatients.length}
          icon="🏥"
          variant="primary"
          subtitle="Cumulative patient footfall"
        />
        <StatCard
          title="Active Critical Patients"
          value={criticalPatients.length}
          icon="🚨"
          variant="critical"
          subtitle="Real-time emergency monitoring"
          onClick={() => navigate("/gh-admin/critical-patients")}
        />
        <StatCard
          title="Currently Waiting"
          value={waitingPatients.length}
          icon="⏳"
          variant="warning"
          subtitle="Queued for doctor consult"
          onClick={() => navigate("/gh-admin/waiting-patients")}
        />
        <StatCard
          title="Completed Treatments"
          value={dashboard?.completedTreatments ?? 0}
          icon="✅"
          variant="success"
          subtitle="Successfully discharged"
        />
      </div>

      {/* 7-Day Trend Visualizations */}
      <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(320px, 1fr))", gap: "20px", marginBottom: "24px" }}>
        <TrendBarChart
          title="📈 7-Day Patient Visit Footfall"
          data={visitTrend}
          color="#4f46e5"
        />
        <TrendBarChart
          title="✅ 7-Day Completed Treatments"
          data={treatmentTrend}
          color="#10b981"
        />
        <TrendBarChart
          title="🚑 7-Day Incoming Referral Volume"
          data={referralTrend}
          color="#f97316"
        />
      </div>

      {/* Critical Patients Surveillance Table */}
      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <div>
            <h2 className="card-title">🚨 Active Critical Patients Surveillance ({criticalPatients.length})</h2>
            <p className="card-subtitle">Patients flagged with high-risk clinical scores currently inside the facility</p>
          </div>
          <Link to="/gh-admin/critical-patients" className="btn btn-sm btn-outline">
            Full Critical List →
          </Link>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {criticalPatients.length === 0 ? (
            <div className="table-empty">No active critical patients detected in hospital.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>Risk Level</th>
                    <th>Confidence</th>
                    <th>Vitals (BP/SpO2/HR)</th>
                    <th>Symptoms</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {criticalPatients.slice(0, 5).map((cp) => (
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
                        {cp.systolicBp && cp.diastolicBp ? `${cp.systolicBp}/${cp.diastolicBp}` : "—"} mmHg • {cp.oxygenSaturation || "—"}% SpO2 • {cp.heartRate || "—"} bpm
                      </td>
                      <td style={{ maxWidth: "220px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        {cp.symptoms || "—"}
                      </td>
                      <td>
                        <StatusBadge status={cp.status} />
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

export default GhAdminDashboard;
