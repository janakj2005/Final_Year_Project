import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import dashboardService from "../../services/dashboardService";
import inventoryService from "../../services/inventoryService";
import StatCard from "../../components/common/StatCard";

export function FacilityDetails() {
  const { facilityId } = useParams();
  const navigate = useNavigate();

  const [facility, setFacility] = useState(null);
  const [doctors, setDoctors] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadFacilityData = async () => {
      try {
        setLoading(true);
        const [facData, docData, invData] = await Promise.all([
          dashboardService.getRegionalHeadFacilityDetail(facilityId).catch(() => null),
          dashboardService.getRegionalHeadDoctorPerformanceByFacility(facilityId).catch(() => []),
          inventoryService.getFacilityInventory(facilityId).catch(() => []),
        ]);
        setFacility(facData);
        setDoctors(docData || []);
        setInventory(invData || []);
        setError("");
      } catch (err) {
        setError("Failed to load facility audit detail.");
      } finally {
        setLoading(false);
      }
    };
    loadFacilityData();
  }, [facilityId]);

  if (loading) {
    return (
      <div style={{ display: "flex", justifyContent: "center", padding: "60px" }}>
        <div className="spinner"></div>
      </div>
    );
  }

  return (
    <div className="facility-details-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">{facility?.facilityName || `Facility #${facilityId}`}</h1>
          <p className="page-subtitle">
            Location: {facility?.district || "Tamil Nadu"} • Type: {facility?.facilityType || "Healthcare Unit"}
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={() => navigate("/regional-head/facilities")}>
            ← Back to Facilities
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* KPI Stats */}
      <div className="stats-grid">
        <StatCard
          title="Patient Footfall"
          value={facility?.totalVisits ?? 0}
          icon="👥"
          variant="primary"
          subtitle="Cumulative registered visits"
        />
        <StatCard
          title="Critical Patients"
          value={facility?.criticalPatients ?? 0}
          icon="🚨"
          variant="critical"
          subtitle="Active critical cases"
        />
        <StatCard
          title="Doctors On-Duty"
          value={doctors.length || facility?.activeDoctors || 0}
          icon="👨‍⚕️"
          variant="success"
          subtitle="Physicians assigned"
        />
        <StatCard
          title="Medicine Batches"
          value={inventory.length}
          icon="📦"
          variant="secondary"
          subtitle="Active stock in pharmacy"
        />
      </div>

      {/* Doctors Table */}
      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">👨‍⚕️ Facility Doctors & Performance ({doctors.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {doctors.length === 0 ? (
            <div className="table-empty">No doctor performance data for this facility.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Doctor Name</th>
                    <th>Rating</th>
                    <th>Total Reward Points</th>
                    <th>Average Turnaround</th>
                    <th>Total Cases</th>
                  </tr>
                </thead>
                <tbody>
                  {doctors.map((d, i) => (
                    <tr key={d.doctorId || i}>
                      <td><strong>Dr. {d.doctorName}</strong></td>
                      <td>
                        <span className="status-badge status-green">{d.performanceRating || "EXCELLENT"}</span>
                      </td>
                      <td>
                        <span style={{ fontSize: "15px", fontWeight: "800", color: "var(--primary)" }}>
                          {d.totalPoints || 0} pts
                        </span>
                      </td>
                      <td>{d.averageResponseTimeMinutes ? `${d.averageResponseTimeMinutes.toFixed(1)} mins` : "—"}</td>
                      <td>{d.totalCases || 0}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Inventory Table */}
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">📦 Pharmacy Stock Snapshot ({inventory.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {inventory.length === 0 ? (
            <div className="table-empty">No medicine inventory data found.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Medicine Name</th>
                    <th>Batch #</th>
                    <th>Available Units</th>
                    <th>Expiry Date</th>
                  </tr>
                </thead>
                <tbody>
                  {inventory.slice(0, 8).map((inv) => (
                    <tr key={inv.id}>
                      <td><strong>{inv.medicineName}</strong></td>
                      <td>{inv.batchNumber}</td>
                      <td>
                        <span style={{ fontWeight: "700" }}>{inv.availableQuantity}</span>
                      </td>
                      <td>{inv.expiryDate || "—"}</td>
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

export default FacilityDetails;
