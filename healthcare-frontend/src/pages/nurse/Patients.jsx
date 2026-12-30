import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import patientService from "../../services/patientService";

export function Patients() {
  const navigate = useNavigate();
  const [patients, setPatients] = useState([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadPatients = async () => {
      try {
        setLoading(true);
        const data = await patientService.getAllPatients();
        setPatients(data || []);
      } catch (err) {
        setError("Failed to load patient records.");
      } finally {
        setLoading(false);
      }
    };
    loadPatients();
  }, []);

  const filtered = patients.filter((p) => {
    const term = `${p.fullName || ""} ${p.patientNumber || ""} ${p.phone || ""} ${p.facilityName || ""}`.toLowerCase();
    return term.includes(search.toLowerCase());
  });

  return (
    <div className="patients-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Patient Directory</h1>
          <p className="page-subtitle">
            Search, triage, and inspect registered patient medical records
          </p>
        </div>
        <div className="header-actions">
          <Link to="/nurse/register-patient" className="btn btn-primary">
            ➕ Register Patient
          </Link>
        </div>
      </div>

      {/* Search Bar & Filters */}
      <div className="card" style={{ marginBottom: "20px" }}>
        <div className="card-body" style={{ padding: "16px 20px" }}>
          <div style={{ display: "flex", gap: "12px", alignItems: "center" }}>
            <span style={{ fontSize: "18px" }}>🔍</span>
            <input
              className="form-input"
              style={{ flex: 1 }}
              type="text"
              placeholder="Search by Patient Name, Patient Number, Phone, or Facility..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            {search && (
              <button
                className="btn btn-sm btn-secondary"
                onClick={() => setSearch("")}
              >
                Clear
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Patients Data Table */}
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">
            📋 Registered Patients ({filtered.length})
          </h2>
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
          ) : filtered.length === 0 ? (
            <div className="table-empty">
              No patients matched your search criteria.
            </div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Patient #</th>
                    <th>Full Name</th>
                    <th>Gender & Age</th>
                    <th>Phone</th>
                    <th>Blood Group</th>
                    <th>Comorbidities</th>
                    <th>Facility</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map((patient) => {
                    const conditions = [];
                    if (patient.diabetes) conditions.push("Diabetes");
                    if (patient.hypertension) conditions.push("HTN");
                    if (patient.asthma) conditions.push("Asthma");
                    if (patient.heartDisease) conditions.push("Heart");

                    return (
                      <tr key={patient.id}>
                        <td style={{ fontWeight: "700", color: "var(--primary)" }}>
                          {patient.patientNumber}
                        </td>
                        <td>
                          <strong>{patient.fullName}</strong>
                        </td>
                        <td>
                          {patient.gender} • {patient.dateOfBirth}
                        </td>
                        <td>{patient.phone || "—"}</td>
                        <td>
                          <span className="status-badge status-default">
                            {patient.bloodGroup ? patient.bloodGroup.replace("_POSITIVE", "+").replace("_NEGATIVE", "-") : "—"}
                          </span>
                        </td>
                        <td>
                          {conditions.length > 0 ? (
                            <span style={{ fontSize: "12px", color: "var(--critical-red)", fontWeight: "600" }}>
                              {conditions.join(", ")}
                            </span>
                          ) : (
                            <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>None</span>
                          )}
                        </td>
                        <td>{patient.facilityName || "—"}</td>
                        <td>
                          <div style={{ display: "flex", gap: "8px" }}>
                            <button
                              className="btn btn-sm btn-primary"
                              onClick={() => navigate(`/nurse/triage?patientId=${patient.id}`)}
                            >
                              🩺 Triage
                            </button>
                            <button
                              className="btn btn-sm btn-outline"
                              onClick={() => navigate(`/nurse/patients/${patient.id}`)}
                            >
                              Details
                            </button>
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default Patients;