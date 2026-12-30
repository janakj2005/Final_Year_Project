import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import dashboardService from "../../services/dashboardService";

export function DistrictFacilities() {
  const { district } = useParams();
  const navigate = useNavigate();

  const [facilities, setFacilities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadFacilities = async () => {
      try {
        setLoading(true);
        const data = await dashboardService.getStateHeadFacilitiesByDistrict(district);
        setFacilities(data || []);
        setError("");
      } catch (err) {
        setError(`Failed to load facilities in ${district} district.`);
      } finally {
        setLoading(false);
      }
    };
    loadFacilities();
  }, [district]);

  return (
    <div className="district-facilities-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🏥 Healthcare Facilities in {district}</h1>
          <p className="page-subtitle">
            Municipal breakdown of PHCs and General Hospitals operating within {district} district
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={() => navigate("/state-head/districts")}>
            ← Back to Districts
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Facilities in {district} ({facilities.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : facilities.length === 0 ? (
            <div className="table-empty">No facilities found for {district} district.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Facility Name</th>
                    <th>Type</th>
                    <th>Patient Visits</th>
                    <th>Critical Patients</th>
                    <th>Doctors On-Duty</th>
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
                      <td>{fac.totalVisits || 0}</td>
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

export default DistrictFacilities;
