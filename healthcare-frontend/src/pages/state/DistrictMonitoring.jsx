import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dashboardService from "../../services/dashboardService";

export function DistrictMonitoring() {
  const navigate = useNavigate();
  const [districts, setDistricts] = useState([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadDistricts = async () => {
    try {
      setLoading(true);
      const data = await dashboardService.getStateHeadDistricts();
      setDistricts(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load district monitoring statistics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDistricts();
  }, []);

  const filtered = districts.filter((d) =>
    (d.district || "").toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="district-monitoring-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🗺️ District-Wise Healthcare Monitoring</h1>
          <p className="page-subtitle">
            District-level clinical capacity, critical case density, and hospital infrastructure
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadDistricts} disabled={loading}>
            🔄 Refresh
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card" style={{ marginBottom: "20px" }}>
        <div className="card-body" style={{ padding: "16px 20px" }}>
          <input
            className="form-input"
            type="text"
            placeholder="Search district name..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Districts Matrix ({filtered.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filtered.length === 0 ? (
            <div className="table-empty">No districts match search criteria.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>District</th>
                    <th>Total Health Units</th>
                    <th>Active Patient Footfall</th>
                    <th>Critical Patients</th>
                    <th>Physicians On-Duty</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map((d, idx) => (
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
                        <button
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate(`/state-head/districts/${encodeURIComponent(d.district || "Vellore")}`)}
                        >
                          View Facilities →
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

export default DistrictMonitoring;
