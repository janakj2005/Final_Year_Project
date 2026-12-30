import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import referralService from "../../services/referralService";
import triageService from "../../services/triageService";
import StatCard from "../../components/common/StatCard";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";

export function GhDoctorDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [referrals, setReferrals] = useState([]);
  const [activeVisits, setActiveVisits] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const [refData, visitsData] = await Promise.all([
        referralService.getAllReferrals().catch(() => []),
        triageService.getAllVisits().catch(() => []),
      ]);
      setReferrals(refData || []);
      setActiveVisits(visitsData || []);
      setError("");
    } catch (err) {
      setError("Failed to load GH Doctor dashboard data.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  const pendingReferrals = referrals.filter((r) => r.status === "PENDING");
  const inTransitReferrals = referrals.filter((r) => r.status === "IN_TRANSIT");
  const arrivedReferrals = referrals.filter((r) => r.status === "ARRIVED");

  return (
    <div className="gh-doctor-dashboard-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">General Hospital (GH) Doctor Dashboard</h1>
          <p className="page-subtitle">
            Welcome, Dr. {user?.fullName || user?.username} — Facility: {user?.facilityName || "Vellore Government Hospital"}
          </p>
        </div>
        <div className="header-actions">
          <Link to="/gh-doctor/referrals" className="btn btn-primary">
            🚑 Manage Incoming Referrals
          </Link>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* KPI Stats */}
      <div className="stats-grid">
        <StatCard
          title="Pending Referrals"
          value={pendingReferrals.length}
          icon="⏳"
          variant="warning"
          subtitle="Feeder PHCs awaiting GH acceptance"
          onClick={() => navigate("/gh-doctor/referrals")}
        />
        <StatCard
          title="In-Transit Ambulances"
          value={inTransitReferrals.length}
          icon="🚑"
          variant="secondary"
          subtitle="Patients currently en route to GH"
          onClick={() => navigate("/gh-doctor/referrals")}
        />
        <StatCard
          title="Patients Arrived"
          value={arrivedReferrals.length}
          icon="🏥"
          variant="critical"
          subtitle="Ready for GH visit creation"
          onClick={() => navigate("/gh-doctor/referrals")}
        />
        <StatCard
          title="Total Referrals Handled"
          value={referrals.length}
          icon="✅"
          variant="success"
          subtitle="All incoming emergency cases"
        />
      </div>

      {/* Incoming Referrals Grid */}
      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">🚨 Incoming Emergency Referrals ({referrals.length})</h2>
            <p className="card-subtitle">Manage emergency patient acceptance and clinical admission</p>
          </div>
          <Link to="/gh-doctor/referrals" className="btn btn-sm btn-outline">
            Full Referral Manager →
          </Link>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : referrals.length === 0 ? (
            <div className="table-empty">No incoming referrals found for this facility.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Referral #</th>
                    <th>Patient Name</th>
                    <th>Priority</th>
                    <th>From PHC</th>
                    <th>Reason</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {referrals.slice(0, 6).map((r) => (
                    <tr key={r.id}>
                      <td style={{ fontWeight: "700" }}>{r.referralNumber}</td>
                      <td>
                        <strong>{r.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{r.patientNumber}</div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={r.priority} />
                      </td>
                      <td>{r.referredFromFacilityName || "PHC"}</td>
                      <td style={{ maxWidth: "220px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        {r.reason || "—"}
                      </td>
                      <td>
                        <StatusBadge status={r.status} />
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate("/gh-doctor/referrals")}
                        >
                          Process Referral →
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

export default GhDoctorDashboard;
