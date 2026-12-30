import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import staffService from "../../services/staffService";
import Modal from "../../components/common/Modal";
import StatusBadge from "../../components/common/StatusBadge";

export function StaffDutyRoster() {
  const { user } = useAuth();
  const facilityId = user?.facilityId || 1;

  const [date, setDate] = useState(() => new Date().toISOString().split("T")[0]);
  const [duties, setDuties] = useState([]);
  const [staffList, setStaffList] = useState([]);
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  // Assign Duty Modal
  const [dutyModalOpen, setDutyModalOpen] = useState(false);
  const [dutyForm, setDutyForm] = useState({
    staffId: "",
    dutyDate: date,
    shift: "MORNING",
    assignedArea: "General Ward",
    startTime: "08:00:00",
    endTime: "16:00:00",
    notes: "",
  });

  const loadRoster = async () => {
    try {
      setLoading(true);
      const [dutyData, sumData, allStaff] = await Promise.all([
        staffService.getFacilityDutyRoster(facilityId, date).catch(() => []),
        staffService.getDutySummary(facilityId, date).catch(() => null),
        staffService.getAllStaff().catch(() => []),
      ]);
      setDuties(dutyData || []);
      setSummary(sumData);
      setStaffList(allStaff || []);
      setError("");
    } catch (err) {
      setError("Failed to load duty roster data.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRoster();
  }, [facilityId, date]);

  const handleAssignDuty = async (e) => {
    e.preventDefault();
    if (!dutyForm.staffId) {
      setError("Please select staff member.");
      return;
    }

    try {
      setMessage("");
      setError("");
      await staffService.assignDuty({
        ...dutyForm,
        staffId: Number(dutyForm.staffId),
        facilityId: Number(facilityId),
      });
      setMessage("✓ Duty assigned successfully!");
      setDutyModalOpen(false);
      setDutyForm({
        staffId: "",
        dutyDate: date,
        shift: "MORNING",
        assignedArea: "General Ward",
        startTime: "08:00:00",
        endTime: "16:00:00",
        notes: "",
      });
      loadRoster();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to assign duty.");
    }
  };

  const handleCheckIn = async (id) => {
    try {
      await staffService.checkIn(id);
      setMessage("✓ Staff checked in.");
      loadRoster();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to check in.");
    }
  };

  const handleCheckOut = async (id) => {
    try {
      await staffService.checkOut(id);
      setMessage("✓ Staff checked out.");
      loadRoster();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to check out.");
    }
  };

  const handleMarkAbsent = async (id) => {
    try {
      await staffService.markAbsent(id);
      setMessage("✓ Staff marked absent.");
      loadRoster();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to mark absent.");
    }
  };

  return (
    <div className="staff-duty-roster-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">📅 Staff Duty Scheduling & Attendance</h1>
          <p className="page-subtitle">
            Facility duty roster, shift allocations, check-ins, and attendance summaries
          </p>
        </div>
        <div className="header-actions">
          <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
            <span style={{ fontSize: "13px", fontWeight: "600" }}>Date:</span>
            <input
              className="form-input"
              style={{ width: "auto" }}
              type="date"
              value={date}
              onChange={(e) => setDate(e.target.value)}
            />
          </div>
          <button className="btn btn-primary" onClick={() => setDutyModalOpen(true)}>
            ➕ Assign New Shift
          </button>
        </div>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Summary KPI Cards */}
      {summary && (
        <div className="stats-grid" style={{ marginBottom: "20px" }}>
          <div className="stat-card stat-card-primary">
            <span className="stat-title">Total Scheduled</span>
            <div className="stat-value">{summary.totalAssigned || 0}</div>
          </div>
          <div className="stat-card stat-card-success">
            <span className="stat-title">Currently Present</span>
            <div className="stat-value">{summary.presentCount || 0}</div>
          </div>
          <div className="stat-card stat-card-critical">
            <span className="stat-title">Marked Absent</span>
            <div className="stat-value">{summary.absentCount || 0}</div>
          </div>
          <div className="stat-card stat-card-warning">
            <span className="stat-title">Completed Shifts</span>
            <div className="stat-value">{summary.completedCount || 0}</div>
          </div>
        </div>
      )}

      {/* Duty Table */}
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Duty Roster for {date} ({duties.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : duties.length === 0 ? (
            <div className="table-empty">No duties scheduled for this date.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Staff Name</th>
                    <th>Shift</th>
                    <th>Assigned Area</th>
                    <th>Timing</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {duties.map((d) => (
                    <tr key={d.id}>
                      <td>
                        <strong>{d.staffName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{d.staffEmployeeCode}</div>
                      </td>
                      <td>
                        <span className="status-badge status-purple">{d.shift}</span>
                      </td>
                      <td>{d.assignedArea}</td>
                      <td>{d.startTime} - {d.endTime}</td>
                      <td>
                        <StatusBadge status={d.status} />
                      </td>
                      <td>
                        <div style={{ display: "flex", gap: "6px" }}>
                          {d.status === "SCHEDULED" && (
                            <>
                              <button
                                className="btn btn-sm btn-success"
                                onClick={() => handleCheckIn(d.id)}
                              >
                                Check In
                              </button>
                              <button
                                className="btn btn-sm btn-danger"
                                onClick={() => handleMarkAbsent(d.id)}
                              >
                                Absent
                              </button>
                            </>
                          )}
                          {d.status === "IN_PROGRESS" && (
                            <button
                              className="btn btn-sm btn-primary"
                              onClick={() => handleCheckOut(d.id)}
                            >
                              Check Out
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Duty Assignment Modal */}
      <Modal
        isOpen={dutyModalOpen}
        onClose={() => setDutyModalOpen(false)}
        title="➕ Assign Shift Duty"
      >
        <form onSubmit={handleAssignDuty}>
          <div className="form-grid">
            <div className="form-group full-width">
              <label className="form-label">Staff Member *</label>
              <select
                className="form-select"
                value={dutyForm.staffId}
                onChange={(e) => setDutyForm({ ...dutyForm, staffId: e.target.value })}
                required
              >
                <option value="">-- Select Staff Member --</option>
                {staffList.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.fullName} ({s.employeeCode}) - {s.department}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Duty Date *</label>
              <input
                className="form-input"
                type="date"
                value={dutyForm.dutyDate}
                onChange={(e) => setDutyForm({ ...dutyForm, dutyDate: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Shift *</label>
              <select
                className="form-select"
                value={dutyForm.shift}
                onChange={(e) => setDutyForm({ ...dutyForm, shift: e.target.value })}
                required
              >
                <option value="MORNING">Morning (08:00 - 16:00)</option>
                <option value="EVENING">Evening (16:00 - 00:00)</option>
                <option value="NIGHT">Night (00:00 - 08:00)</option>
                <option value="GENERAL">General Day</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Assigned Area *</label>
              <input
                className="form-input"
                placeholder="e.g. Emergency Ward, ICU, Pharmacy"
                value={dutyForm.assignedArea}
                onChange={(e) => setDutyForm({ ...dutyForm, assignedArea: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Start Time</label>
              <input
                className="form-input"
                type="time"
                value={dutyForm.startTime}
                onChange={(e) => setDutyForm({ ...dutyForm, startTime: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">End Time</label>
              <input
                className="form-input"
                type="time"
                value={dutyForm.endTime}
                onChange={(e) => setDutyForm({ ...dutyForm, endTime: e.target.value })}
              />
            </div>
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end", marginTop: "20px" }}>
            <button type="button" className="btn btn-secondary" onClick={() => setDutyModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              ✓ Assign Duty
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default StaffDutyRoster;
