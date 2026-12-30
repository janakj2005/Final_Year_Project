import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import dashboardService from "../../services/dashboardService";
import StatCard from "../../components/common/StatCard";

export function StateDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [dashboard, setDashboard] = useState(null);
  const [districts, setDistricts] = useState([]);
  const [facilities, setFacilities] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadStateData = async () => {
    try {
      setLoading(true);
      const [dashData, distData, facData, alertData] = await Promise.all([
        dashboardService.getStateHeadDashboard().catch(() => null),
        dashboardService.getStateHeadDistricts().catch(() => []),
        dashboardService.getStateHeadFacilities().catch(() => []),
        dashboardService.getStateHeadAlerts().catch(() => []),
      ]);
      setDashboard(dashData);
      setDistricts(distData || []);
      setFacilities(facData || []);
      setAlerts(alertData || []);
      setError("");
    } catch (err) {
      setError("Failed to load state healthcare command analytics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadStateData();
  }, []);

  return (
    <div className="state-dashboard-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🏛️ State Health Mission Command Center</h1>
          <p className="page-subtitle">
            Tamil Nadu State Health Mission — Macro-Surveillance, District Allocations & Clinical Governance
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadStateData} disabled={loading}>
            🔄 Refresh Command View
          </button>
          <Link to="/state-head/districts" className="btn btn-primary">
            🗺️ District Matrix
          </Link>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* State Macro KPIs */}
      <div className="stats-grid">
        <StatCard
          title="Monitored Districts"
          value={dashboard?.totalDistricts ?? (districts.length || 38)}
          icon="🗺️"
          variant="primary"
          subtitle="Administrative health zones"
          onClick={() => navigate("/state-head/districts")}
        />
        <StatCard
          title="Total State Facilities"
          value={dashboard?.totalFacilities ?? facilities.length}
          icon="🏥"
          variant="secondary"
          subtitle="Network of PHCs & GHs"
          onClick={() => navigate("/state-head/facilities")}
        />
        <StatCard
          title="Statewide Critical Cases"
          value={dashboard?.criticalCases ?? alerts.length}
          icon="🚨"
          variant="critical"
          subtitle="High-risk ML flagged cases"
          onClick={() => navigate("/state-head/alerts")}
        />
        <StatCard
          title="Statewide Active Doctors"
          value={dashboard?.totalDoctors ?? 0}
          icon="👨‍⚕️"
          variant="success"
          subtitle="Registered clinical workforce"
          onClick={() => navigate("/state-head/doctors")}
        />
      </div>

      {/* State Outbreak Alerts */}
      {alerts.length > 0 && (
        <div className="alert-box alert-error" style={{ marginBottom: "24px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
          <div>
            🚨 <strong>Statewide Health Alert:</strong> {alerts.length} facility(s) have critical patient surges or acute inventory shortages requiring state-level intervention.
          </div>
          <Link to="/state-head/alerts" className="btn btn-sm btn-danger">
            View Alert Facilities →
          </Link>
        </div>
      )}

      {/* District Breakdown Table */}
      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">🗺️ District-Wise Performance Matrix ({districts.length})</h2>
            <p className="card-subtitle">Click district to drill down into municipal and rural health units</p>
          </div>
          <Link to="/state-head/districts" className="btn btn-sm btn-outline">
            Full District Matrix →
          </Link>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : districts.length === 0 ? (
            <div className="table-empty">No district surveillance data available.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>District Name</th>
                    <th>Total Facilities</th>
                    <th>Patient Load</th>
                    <th>Critical Patients</th>
                    <th>Doctor Staffing</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {districts.map((d, idx) => (
                    <tr key={d.district || idx}>
                      <td>
                        <strong>{d.district || "Vellore"}</strong>
                      </td>
                      <td>{d.totalFacilities || d.facilityCount || 1} Facilities</td>
                      <td>
                        <span style={{ fontWeight: "700" }}>{d.totalVisits || 0} visits</span>
                      </td>
                      <td>
                        <span style={{ color: (d.criticalPatients || 0) > 0 ? "var(--critical-red)" : "inherit", fontWeight: "700" }}>
                          {d.criticalPatients || 0}
                        </span>
                      </td>
                      <td>{d.totalDoctors || d.doctorCount || 0} Doctors</td>
                      <td>
                        <span className={`status-badge ${(d.criticalPatients || 0) > 0 ? "status-amber" : "status-green"}`}>
                          {(d.criticalPatients || 0) > 0 ? "SURGE" : "OPTIMAL"}
                        </span>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate(`/state-head/districts/${encodeURIComponent(d.district || "Vellore")}`)}
                        >
                          Drill Down 🔍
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

export default StateDashboard;
