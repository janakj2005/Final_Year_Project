import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import patientService from "../../services/patientService";
import triageService from "../../services/triageService";
import StatCard from "../../components/common/StatCard";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function NurseDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [patients, setPatients] = useState([]);
  const [priorityQueue, setPriorityQueue] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        setLoading(true);
        const [patientsData, priorityData] = await Promise.all([
          patientService.getAllPatients().catch(() => []),
          triageService.getPriorityQueue().catch(() => []),
        ]);
        setPatients(patientsData || []);
        setPriorityQueue(priorityData || []);
      } catch (err) {
        setError("Failed to load nurse dashboard data.");
      } finally {
        setLoading(false);
      }
    };

    fetchDashboardData();
  }, []);

  const criticalCount = priorityQueue.filter(
    (p) => String(p.predictedRiskLevel).toUpperCase() === "CRITICAL"
  ).length;

  const highCount = priorityQueue.filter(
    (p) => String(p.predictedRiskLevel).toUpperCase() === "HIGH"
  ).length;

  return (
    <div className="dashboard-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">PHC Nurse Dashboard</h1>
          <p className="page-subtitle">
            Welcome, Nurse {user?.fullName || user?.username} — Facility: {user?.facilityName || "Primary Health Centre"}
          </p>
        </div>
        <div className="header-actions">
          <Link to="/nurse/register-patient" className="btn btn-primary">
            ➕ Register New Patient
          </Link>
          <Link to="/nurse/patients" className="btn btn-secondary">
            👥 Patient Directory
          </Link>
        </div>
      </div>

      {/* KPI Stats */}
      <div className="stats-grid">
        <StatCard
          title="Total Registered Patients"
          value={patients.length}
          icon="👥"
          variant="primary"
          subtitle="All-time patient records"
          onClick={() => navigate("/nurse/patients")}
        />
        <StatCard
          title="Triage Priority Queue"
          value={priorityQueue.length}
          icon="🩺"
          variant="secondary"
          subtitle="Waiting for doctor triage"
          onClick={() => navigate("/nurse/priority-queue")}
        />
        <StatCard
          title="Critical Patients"
          value={criticalCount}
          icon="🚨"
          variant="critical"
          subtitle="High priority ML alerts"
          onClick={() => navigate("/nurse/priority-queue")}
        />
        <StatCard
          title="High Risk Cases"
          value={highCount}
          icon="⚠️"
          variant="warning"
          subtitle="Urgent attention recommended"
          onClick={() => navigate("/nurse/priority-queue")}
        />
      </div>

      {/* Quick Action Navigation Grid */}
      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">⚡ Quick Clinical Actions</h2>
        </div>
        <div className="card-body">
          <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(200px, 1fr))", gap: "14px" }}>
            <button
              className="btn btn-outline"
              style={{ padding: "16px", display: "flex", flexDirection: "column", gap: "8px", height: "auto" }}
              onClick={() => navigate("/nurse/register-patient")}
            >
              <span style={{ fontSize: "24px" }}>📝</span>
              <span style={{ fontWeight: "700" }}>Register Patient</span>
              <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>Add personal & medical background</span>
            </button>

            <button
              className="btn btn-outline"
              style={{ padding: "16px", display: "flex", flexDirection: "column", gap: "8px", height: "auto" }}
              onClick={() => navigate("/nurse/patients")}
            >
              <span style={{ fontSize: "24px" }}>🩺</span>
              <span style={{ fontWeight: "700" }}>Start New Triage</span>
              <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>Record vitals & run ML Risk model</span>
            </button>

            <button
              className="btn btn-outline"
              style={{ padding: "16px", display: "flex", flexDirection: "column", gap: "8px", height: "auto" }}
              onClick={() => navigate("/nurse/priority-queue")}
            >
              <span style={{ fontSize: "24px" }}>🚨</span>
              <span style={{ fontWeight: "700" }}>Priority Patients Queue</span>
              <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>Live risk-ranked waiting queue</span>
            </button>

            <button
              className="btn btn-outline"
              style={{ padding: "16px", display: "flex", flexDirection: "column", gap: "8px", height: "auto" }}
              onClick={() => navigate("/nurse/medicine-admin")}
            >
              <span style={{ fontSize: "24px" }}>💊</span>
              <span style={{ fontWeight: "700" }}>Medicine Administration</span>
              <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>Record doses given to patient</span>
            </button>
          </div>
        </div>
      </div>

      {/* Priority Queue Table */}
      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">🚨 Active Triage & Priority Queue</h2>
            <p className="card-subtitle">Patients sorted by ML predicted severity</p>
          </div>
          <Link to="/nurse/priority-queue" className="btn btn-sm btn-outline">
            View All →
          </Link>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : error ? (
            <div className="alert-box alert-error" style={{ margin: "16px" }}>
              {error}
            </div>
          ) : priorityQueue.length === 0 ? (
            <div className="table-empty">
              No patients currently waiting in the priority queue.
            </div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Visit #</th>
                    <th>Patient Name</th>
                    <th>Patient No</th>
                    <th>ML Risk Level</th>
                    <th>Confidence</th>
                    <th>Status</th>
                    <th>Symptoms</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {priorityQueue.slice(0, 6).map((visit) => (
                    <tr key={visit.id}>
                      <td style={{ fontWeight: "700" }}>{visit.visitNumber}</td>
                      <td>
                        <strong>{visit.patientName}</strong>
                      </td>
                      <td>{visit.patientNumber}</td>
                      <td>
                        <RiskBadge
                          riskLevel={visit.predictedRiskLevel}
                          confidence={visit.riskConfidence}
                        />
                      </td>
                      <td>
                        {visit.riskConfidence != null
                          ? `${(visit.riskConfidence * 100).toFixed(1)}%`
                          : "—"}
                      </td>
                      <td>
                        <StatusBadge status={visit.status} />
                      </td>
                      <td style={{ maxWidth: "200px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        {visit.symptoms || "—"}
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-outline"
                          onClick={() => navigate(`/nurse/patients`)}
                        >
                          View Patient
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

export default NurseDashboard;