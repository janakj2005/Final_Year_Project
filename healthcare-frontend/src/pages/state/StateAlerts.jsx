import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dashboardService from "../../services/dashboardService";

export function StateAlerts() {
  const navigate = useNavigate();
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadAlerts = async () => {
    try {
      setLoading(true);
      const data = await dashboardService.getStateHeadAlerts();
      setAlerts(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load statewide healthcare emergency alerts.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAlerts();
  }, []);

  return (
    <div className="state-alerts-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🚨 Statewide Emergency & Outbreak Alert Center</h1>
          <p className="page-subtitle">
            Critical surge indicators, hospital bed pressure, and regional health warnings
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadAlerts} disabled={loading}>
            🔄 Refresh Alerts
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Facilities Under Critical Condition ({alerts.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : alerts.length === 0 ? (
            <div className="table-empty">🎉 No statewide critical alerts currently active.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Facility Name</th>
                    <th>Type</th>
                    <th>District</th>
                    <th>Critical Patients</th>
                    <th>Total Patient Load</th>
                    <th>Doctors On-Duty</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {alerts.map((al) => (
                    <tr key={al.facilityId || al.id} style={{ backgroundColor: "#fef2f2" }}>
                      <td>
                        <strong>{al.facilityName || al.name}</strong>
                      </td>
                      <td>
                        <span className="status-badge status-red">
                          {al.facilityType || al.type || "PHC"}
                        </span>
                      </td>
                      <td>{al.district || al.location || "Tamil Nadu"}</td>
                      <td>
                        <span style={{ fontSize: "16px", fontWeight: "800", color: "var(--critical-red)" }}>
                          {al.criticalPatients || 0} Critical
                        </span>
                      </td>
                      <td>{al.totalVisits || 0} visits</td>
                      <td>{al.activeDoctors || al.doctorCount || 0} Doctors</td>
                      <td>
                        <button
                          className="btn btn-sm btn-danger"
                          onClick={() => navigate(`/regional-head/facility/${al.facilityId || al.id}`)}
                        >
                          Emergency Audit 🔍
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

export default StateAlerts;
