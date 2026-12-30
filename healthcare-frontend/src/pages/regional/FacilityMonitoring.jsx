import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dashboardService from "../../services/dashboardService";

export function FacilityMonitoring() {
  const navigate = useNavigate();
  const [facilities, setFacilities] = useState([]);
  const [search, setSearch] = useState("");
  const [filterType, setFilterType] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadFacilities = async () => {
    try {
      setLoading(true);
      const data = await dashboardService.getRegionalHeadFacilities();
      setFacilities(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load facility monitoring records.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadFacilities();
  }, []);

  const filtered = facilities.filter((f) => {
    const name = `${f.facilityName || f.name || ""} ${f.district || f.location || ""}`.toLowerCase();
    const matchSearch = name.includes(search.toLowerCase());
    const type = String(f.facilityType || f.type || "").toUpperCase();
    const matchType = filterType === "ALL" || type.includes(filterType);
    return matchSearch && matchType;
  });

  return (
    <div className="facility-monitoring-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🏥 Regional Healthcare Facility Monitoring</h1>
          <p className="page-subtitle">
            Comparative performance, patient footfall, and doctor distribution across all regional facilities
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadFacilities} disabled={loading}>
            🔄 Refresh
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card" style={{ marginBottom: "20px" }}>
        <div className="card-body" style={{ padding: "16px 20px" }}>
          <div style={{ display: "flex", gap: "12px", flexWrap: "wrap", alignItems: "center" }}>
            <input
              className="form-input"
              style={{ flex: 1, minWidth: "240px" }}
              type="text"
              placeholder="Search by facility name or location..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <select
              className="form-select"
              style={{ width: "auto" }}
              value={filterType}
              onChange={(e) => setFilterType(e.target.value)}
            >
              <option value="ALL">All Facility Types</option>
              <option value="PHC">Primary Health Centres (PHC)</option>
              <option value="GH">General Hospitals (GH)</option>
            </select>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Facilities Matrix ({filtered.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filtered.length === 0 ? (
            <div className="table-empty">No facilities match your filter.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Facility</th>
                    <th>Type</th>
                    <th>District</th>
                    <th>Total Patient Visits</th>
                    <th>Critical Patients</th>
                    <th>Doctors On-Duty</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map((fac) => (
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
                        <span style={{ fontSize: "15px", fontWeight: "800" }}>{fac.totalVisits || 0}</span>
                      </td>
                      <td>
                        <span style={{ fontSize: "15px", fontWeight: "800", color: (fac.criticalPatients || 0) > 0 ? "var(--critical-red)" : "inherit" }}>
                          {fac.criticalPatients || 0}
                        </span>
                      </td>
                      <td>{fac.activeDoctors || fac.doctorCount || 0} Physicians</td>
                      <td>
                        <button
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate(`/regional-head/facility/${fac.facilityId || fac.id}`)}
                        >
                          Detailed Audit →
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

export default FacilityMonitoring;
