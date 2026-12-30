import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import dashboardService from "../../services/dashboardService";
import StatCard from "../../components/common/StatCard";

export function RegionalDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [dashboard, setDashboard] = useState(null);
  const [facilities, setFacilities] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadRegionalData = async () => {
    try {
      setLoading(true);
      const [dashData, facData, alertData] = await Promise.all([
        dashboardService.getRegionalHeadDashboard().catch(() => null),
        dashboardService.getRegionalHeadFacilities().catch(() => []),
        dashboardService.getRegionalHeadAlerts().catch(() => []),
      ]);
      setDashboard(dashData);
      setFacilities(facData || []);
      setAlerts(alertData || []);
      setError("");
    } catch (err) {
      setError("Failed to load regional health analytics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRegionalData();
  }, []);

  return (
    <div className="regional-dashboard-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🌐 Regional Health Command Dashboard</h1>
          <p className="page-subtitle">
            Regional Directorate — Multi-Facility Surveillance, Resource Allocation & Alert Monitoring
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadRegionalData} disabled={loading}>
            🔄 Refresh Analytics
          </button>
          <Link to="/regional-head/facilities" className="btn btn-primary">
            🏥 Facility Grid
          </Link>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Regional KPI Stats */}
      <div className="stats-grid">
        <StatCard
          title="Total Supervised Facilities"
          value={dashboard?.totalFacilities ?? facilities.length}
          icon="🏥"
          variant="primary"
          subtitle="PHCs & General Hospitals"
          onClick={() => navigate("/regional-head/facilities")}
        />
        <StatCard
          title="Total Regional Patient Volume"
          value={dashboard?.totalVisits ?? 0}
          icon="👥"
          variant="secondary"
          subtitle="Cumulative regional footfall"
        />
        <StatCard
          title="Regional Critical Cases"
          value={dashboard?.criticalCases ?? alerts.length}
          icon="🚨"
          variant="critical"
          subtitle="Emergency cases requiring oversight"
          onClick={() => navigate("/regional-head/alerts")}
        />
        <StatCard
          title="Active Doctors in Region"
          value={dashboard?.totalDoctors ?? 0}
          icon="👨‍⚕️"
          variant="success"
          subtitle="Across all regional health centers"
          onClick={() => navigate("/regional-head/doctors")}
        />
      </div>

      {/* Critical Regional Alerts Banner */}
      {alerts.length > 0 && (
        <div className="alert-box alert-warning" style={{ marginBottom: "24px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
          <div>
            ⚠️ <strong>Active Facility Alerts:</strong> {alerts.length} facility(s) reporting elevated critical patient influx or resource constraints.
          </div>
          <Link to="/regional-head/alerts" className="btn btn-sm btn-outline">
            Review Alerts →
          </Link>
        </div>
      )}

      {/* Facilities Overview Grid */}
      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">🏥 Regional Healthcare Facilities Status ({facilities.length})</h2>
            <p className="card-subtitle">Real-time throughput, doctor staffing, and critical patient metrics</p>
          </div>
          <Link to="/regional-head/facilities" className="btn btn-sm btn-outline">
            Full Facility Directory →
          </Link>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : facilities.length === 0 ? (
            <div className="table-empty">No regional facilities data available.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Facility Name</th>
                    <th>Type</th>
                    <th>District / Location</th>
                    <th>Active Visits</th>
                    <th>Critical Patients</th>
                    <th>Doctor Staffing</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {facilities.map((fac) => (
                    <tr key={fac.facilityId || fac.id}>
                      <td>
                        <strong>{fac.facilityName || fac.name}</strong>
                      </td>
                      <td>
                        <span className={`status-badge ${String(fac.facilityType || fac.type).includes("GH") ? "status-purple" : "status-blue"}`}>
                          {fac.facilityType || fac.type || "PHC"}
                        </span>
                      </td>
                      <td>{fac.district || fac.location || "Tamil Nadu"}</td>
                      <td>
                        <span style={{ fontWeight: "700" }}>{fac.totalVisits || 0}</span>
                      </td>
                      <td>
                        <span style={{ color: (fac.criticalPatients || 0) > 0 ? "var(--critical-red)" : "inherit", fontWeight: "700" }}>
                          {fac.criticalPatients || 0}
                        </span>
                      </td>
                      <td>{fac.activeDoctors || fac.doctorCount || 0} Doctors</td>
                      <td>
                        <button
                          className="btn btn-sm btn-outline"
                          onClick={() => navigate(`/regional-head/facility/${fac.facilityId || fac.id}`)}
                        >
                          Deep-Dive 🔍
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

export default RegionalDashboard;
