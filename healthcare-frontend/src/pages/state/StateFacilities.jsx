import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dashboardService from "../../services/dashboardService";

export function StateFacilities() {
  const navigate = useNavigate();
  const [facilities, setFacilities] = useState([]);
  const [search, setSearch] = useState("");
  const [filterType, setFilterType] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadFacilities = async () => {
    try {
      setLoading(true);
      const data = await dashboardService.getStateHeadFacilities();
      setFacilities(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load statewide facilities directory.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadFacilities();
  }, []);

  const filtered = facilities.filter((f) => {
    const name = `${f.facilityName || f.name || ""} ${f.district || ""}`.toLowerCase();
    const matchSearch = name.includes(search.toLowerCase());
    const type = String(f.facilityType || f.type || "").toUpperCase();
    const matchType = filterType === "ALL" || type.includes(filterType);
    return matchSearch && matchType;
  });

  return (
    <div className="state-facilities-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🏥 Statewide Healthcare Facilities Directory</h1>
          <p className="page-subtitle">
            All Primary Health Centres (PHC) and General Hospitals (GH) across the state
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
              placeholder="Search by facility name or district..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <select
              className="form-select"
              style={{ width: "auto" }}
              value={filterType}
              onChange={(e) => setFilterType(e.target.value)}
            >
              <option value="ALL">All Facilities</option>
              <option value="PHC">Primary Health Centres (PHC)</option>
              <option value="GH">General Hospitals (GH)</option>
            </select>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Facilities Master List ({filtered.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filtered.length === 0 ? (
            <div className="table-empty">No facilities matched your filter.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Facility Name</th>
                    <th>Type</th>
                    <th>District</th>
                    <th>Total Visits</th>
                    <th>Critical Patients</th>
                    <th>Physicians</th>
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
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate(`/regional-head/facility/${fac.facilityId || fac.id}`)}
                        >
                          Audit Facility →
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

export default StateFacilities;
