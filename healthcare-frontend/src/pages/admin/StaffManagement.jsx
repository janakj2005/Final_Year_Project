import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import staffService from "../../services/staffService";
import facilityService from "../../services/facilityService";
import Modal from "../../components/common/Modal";

export function StaffManagement() {
  const [staffList, setStaffList] = useState([]);
  const [facilities, setFacilities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  // Staff Modal
  const [staffModalOpen, setStaffModalOpen] = useState(false);
  const [staffForm, setStaffForm] = useState({
    employeeCode: "",
    fullName: "",
    email: "",
    phone: "",
    department: "Clinical",
    specialization: "GENERAL_MEDICINE",
    status: "ACTIVE",
    facilityId: "",
  });

  // User Account Modal
  const [userModalOpen, setUserModalOpen] = useState(false);
  const [userForm, setUserForm] = useState({
    username: "",
    password: "",
    role: "GH_DOCTOR",
    staffId: "",
    enabled: true,
  });

  const loadData = async () => {
    try {
      setLoading(true);
      const [staffData, facData] = await Promise.all([
        staffService.getAllStaff().catch(() => []),
        facilityService.getAllFacilities().catch(() => []),
      ]);
      setStaffList(staffData || []);
      setFacilities(facData || []);
      if (facData && facData.length > 0 && !staffForm.facilityId) {
        setStaffForm((prev) => ({ ...prev, facilityId: String(facData[0].id) }));
      }
      setError("");
    } catch (err) {
      setError("Failed to load staff list.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleCreateStaff = async (e) => {
    e.preventDefault();
    try {
      setMessage("");
      setError("");
      const created = await staffService.createStaff({
        ...staffForm,
        facilityId: Number(staffForm.facilityId),
      });
      setMessage(`✓ Staff ${created.fullName} (${created.employeeCode}) created successfully!`);
      setStaffModalOpen(false);
      setStaffForm({
        employeeCode: "",
        fullName: "",
        email: "",
        phone: "",
        department: "Clinical",
        specialization: "GENERAL_MEDICINE",
        status: "ACTIVE",
        facilityId: facilities[0]?.id ? String(facilities[0].id) : "",
      });
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to create staff member.");
    }
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    try {
      setMessage("");
      setError("");
      await staffService.createUser({
        username: userForm.username,
        password: userForm.password,
        role: userForm.role,
        staffId: Number(userForm.staffId),
        enabled: userForm.enabled,
      });
      setMessage(`✓ Login account for user '${userForm.username}' created successfully!`);
      setUserModalOpen(false);
      setUserForm({
        username: "",
        password: "",
        role: "GH_DOCTOR",
        staffId: "",
        enabled: true,
      });
    } catch (err) {
      setError(err.response?.data?.message || "Failed to create user login account.");
    }
  };

  return (
    <div className="staff-management-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">👥 Staff & User Account Administration</h1>
          <p className="page-subtitle">
            Manage hospital staff profiles, medical specialties, and system login credentials
          </p>
        </div>
        <div className="header-actions">
          <Link to="/gh-admin/staff/roster" className="btn btn-outline">
            📅 View Duty Roster
          </Link>
          <button className="btn btn-primary" onClick={() => setStaffModalOpen(true)}>
            ➕ Register Staff
          </button>
          <button className="btn btn-secondary" onClick={() => setUserModalOpen(true)}>
            🔑 Create Login
          </button>
        </div>
      </div>

      {/* Navigation Tabs */}
      <div style={{ display: "flex", gap: "8px", marginBottom: "20px" }}>
        <button className="btn btn-sm btn-primary">
          Staff Members Directory ({staffList.length})
        </button>
        <Link to="/gh-admin/staff/roster" className="btn btn-sm btn-secondary">
          Shift Duty Roster & Attendance →
        </Link>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Staff Members Directory ({staffList.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : staffList.length === 0 ? (
            <div className="table-empty">No staff members found.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Emp Code</th>
                    <th>Full Name</th>
                    <th>Department</th>
                    <th>Specialization</th>
                    <th>Contact Info</th>
                    <th>Facility</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {staffList.map((s) => (
                    <tr key={s.id}>
                      <td style={{ fontWeight: "700" }}>{s.employeeCode}</td>
                      <td>
                        <strong>{s.fullName}</strong>
                      </td>
                      <td>{s.department || "Clinical"}</td>
                      <td>
                        <span className="status-badge status-purple">
                          {s.specialization?.replace(/_/g, " ") || "GENERAL"}
                        </span>
                      </td>
                      <td>
                        <div>{s.email || "—"}</div>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{s.phone}</div>
                      </td>
                      <td>{s.facility?.name || "Hospital"}</td>
                      <td>
                        <span className={`status-badge ${s.status === "ACTIVE" ? "status-green" : "status-gray"}`}>
                          {s.status}
                        </span>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-outline"
                          onClick={() => {
                            setUserForm((prev) => ({ ...prev, staffId: String(s.id), username: s.employeeCode.toLowerCase() }));
                            setUserModalOpen(true);
                          }}
                        >
                          🔑 Create Login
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

      {/* Staff Registration Modal */}
      <Modal
        isOpen={staffModalOpen}
        onClose={() => setStaffModalOpen(false)}
        title="➕ Register New Staff Member"
      >
        <form onSubmit={handleCreateStaff}>
          <div className="form-grid">
            <div className="form-group">
              <label className="form-label">Employee Code *</label>
              <input
                className="form-input"
                placeholder="e.g. DOC-105 / NUR-204"
                value={staffForm.employeeCode}
                onChange={(e) => setStaffForm({ ...staffForm, employeeCode: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Full Name *</label>
              <input
                className="form-input"
                placeholder="e.g. Dr. K. Anitha"
                value={staffForm.fullName}
                onChange={(e) => setStaffForm({ ...staffForm, fullName: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Email Address</label>
              <input
                className="form-input"
                type="email"
                placeholder="doctor@hospital.gov.in"
                value={staffForm.email}
                onChange={(e) => setStaffForm({ ...staffForm, email: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Phone Number</label>
              <input
                className="form-input"
                placeholder="e.g. 9876543210"
                value={staffForm.phone}
                onChange={(e) => setStaffForm({ ...staffForm, phone: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Department</label>
              <input
                className="form-input"
                placeholder="e.g. Emergency, General Medicine"
                value={staffForm.department}
                onChange={(e) => setStaffForm({ ...staffForm, department: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Specialization</label>
              <select
                className="form-select"
                value={staffForm.specialization}
                onChange={(e) => setStaffForm({ ...staffForm, specialization: e.target.value })}
              >
                <option value="GENERAL_MEDICINE">General Medicine</option>
                <option value="CARDIOLOGY">Cardiology</option>
                <option value="PULMONOLOGY">Pulmonology</option>
                <option value="PEDIATRICS">Pediatrics</option>
                <option value="OBSTETRICS_GYNECOLOGY">OB / GYN</option>
                <option value="ORTHOPEDICS">Orthopedics</option>
                <option value="EMERGENCY_CARE">Emergency Care</option>
                <option value="NURSING">Nursing</option>
              </select>
            </div>

            <div className="form-group full-width">
              <label className="form-label">Assigned Facility *</label>
              <select
                className="form-select"
                value={staffForm.facilityId}
                onChange={(e) => setStaffForm({ ...staffForm, facilityId: e.target.value })}
                required
              >
                <option value="">-- Choose Facility --</option>
                {facilities.map((f) => (
                  <option key={f.id} value={f.id}>
                    {f.name} ({f.type}) - {f.district || f.location}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end", marginTop: "20px" }}>
            <button type="button" className="btn btn-secondary" onClick={() => setStaffModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              ✓ Save Staff Member
            </button>
          </div>
        </form>
      </Modal>

      {/* User Login Creation Modal */}
      <Modal
        isOpen={userModalOpen}
        onClose={() => setUserModalOpen(false)}
        title="🔑 Create System User Login Account"
      >
        <form onSubmit={handleCreateUser}>
          <div className="form-group" style={{ marginBottom: "14px" }}>
            <label className="form-label">Select Staff Member *</label>
            <select
              className="form-select"
              value={userForm.staffId}
              onChange={(e) => setUserForm({ ...userForm, staffId: e.target.value })}
              required
            >
              <option value="">-- Choose Staff --</option>
              {staffList.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.fullName} ({s.employeeCode}) - {s.department}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group" style={{ marginBottom: "14px" }}>
            <label className="form-label">Username *</label>
            <input
              className="form-input"
              placeholder="e.g. dranitha"
              value={userForm.username}
              onChange={(e) => setUserForm({ ...userForm, username: e.target.value })}
              required
            />
          </div>

          <div className="form-group" style={{ marginBottom: "14px" }}>
            <label className="form-label">Initial Password *</label>
            <input
              className="form-input"
              type="password"
              placeholder="Secure password"
              value={userForm.password}
              onChange={(e) => setUserForm({ ...userForm, password: e.target.value })}
              required
            />
          </div>

          <div className="form-group" style={{ marginBottom: "20px" }}>
            <label className="form-label">Assigned System Role *</label>
            <select
              className="form-select"
              value={userForm.role}
              onChange={(e) => setUserForm({ ...userForm, role: e.target.value })}
              required
            >
              <option value="PHC_NURSE">PHC Nurse</option>
              <option value="PHC_DOCTOR">PHC Doctor</option>
              <option value="GH_DOCTOR">GH Doctor</option>
              <option value="GH_ADMIN">GH Admin</option>
              <option value="REGIONAL_HEAD">Regional Head</option>
              <option value="STATE_HEAD">State Head</option>
            </select>
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end" }}>
            <button type="button" className="btn btn-secondary" onClick={() => setUserModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              ✓ Create User Account
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default StaffManagement;
