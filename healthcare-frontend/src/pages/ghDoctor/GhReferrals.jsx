import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import referralService from "../../services/referralService";
import doctorService from "../../services/doctorService";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";
import Modal from "../../components/common/Modal";

export function GhReferrals() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [referrals, setReferrals] = useState([]);
  const [filterStatus, setFilterStatus] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  // Reject Modal
  const [rejectModalOpen, setRejectModalOpen] = useState(false);
  const [selectedReferral, setSelectedReferral] = useState(null);
  const [rejectionReason, setRejectionReason] = useState("");

  const loadReferrals = async () => {
    try {
      setLoading(true);
      const data = await referralService.getAllReferrals();
      setReferrals(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load incoming referrals.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadReferrals();
  }, []);

  // 1. Accept Referral
  const handleAccept = async (referralId) => {
    if (!user?.staffId) {
      setError("Doctor staff ID not found.");
      return;
    }
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      await referralService.acceptReferral(referralId, user.staffId);
      setMessage("✓ Referral accepted by GH Doctor! Ambulance coordination initiated.");
      loadReferrals();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to accept referral.");
    } finally {
      setActionLoading(false);
    }
  };

  // 2. Reject Referral
  const handleReject = async (e) => {
    e.preventDefault();
    if (!rejectionReason.trim()) {
      setError("Rejection reason is required.");
      return;
    }
    try {
      setActionLoading(true);
      await referralService.rejectReferral(selectedReferral.id, {
        rejectionReason,
      });
      setMessage("✓ Referral rejected.");
      setRejectModalOpen(false);
      setRejectionReason("");
      setSelectedReferral(null);
      loadReferrals();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to reject referral.");
    } finally {
      setActionLoading(false);
    }
  };

  // 3. Mark In Transit
  const handleMarkInTransit = async (referralId) => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      await referralService.markInTransit(referralId);
      setMessage("✓ Patient marked as IN TRANSIT (en route to General Hospital).");
      loadReferrals();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to update transit status.");
    } finally {
      setActionLoading(false);
    }
  };

  // 4. Mark Arrived
  const handleMarkArrived = async (referralId) => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      await referralService.markArrived(referralId);
      setMessage("✓ Patient marked as ARRIVED at General Hospital triage desk!");
      loadReferrals();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to mark patient arrival.");
    } finally {
      setActionLoading(false);
    }
  };

  // 5. Create GH Visit from Referral -> Transitions to GH Consultation!
  const handleCreateGhVisit = async (referralId) => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      const ghVisit = await doctorService.createGhVisitFromReferral(referralId);
      setMessage(`✓ GH Visit #${ghVisit.visitNumber} created successfully! Redirecting to consultation...`);
      setTimeout(() => {
        navigate(`/phc-doctor/visit/${ghVisit.id}`);
      }, 1000);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to create GH visit from referral.");
    } finally {
      setActionLoading(false);
    }
  };

  // 6. Complete Referral
  const handleCompleteReferral = async (referralId) => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      await referralService.completeReferral(referralId);
      setMessage("✓ Referral marked as fully COMPLETED.");
      loadReferrals();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to complete referral.");
    } finally {
      setActionLoading(false);
    }
  };

  const filtered = referrals.filter((r) => {
    if (filterStatus === "ALL") return true;
    return r.status === filterStatus;
  });

  return (
    <div className="gh-referrals-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🚑 GH Referral Management Lifecycle</h1>
          <p className="page-subtitle">
            Accept, coordinate transport, log patient arrival, and create General Hospital clinical visits
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadReferrals} disabled={loading}>
            🔄 Refresh
          </button>
        </div>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Filter Tabs */}
      <div style={{ display: "flex", gap: "8px", marginBottom: "20px", flexWrap: "wrap" }}>
        {["ALL", "PENDING", "ACCEPTED", "IN_TRANSIT", "ARRIVED", "COMPLETED", "REJECTED"].map((st) => (
          <button
            key={st}
            className={`btn btn-sm ${filterStatus === st ? "btn-primary" : "btn-secondary"}`}
            onClick={() => setFilterStatus(st)}
          >
            {st} ({st === "ALL" ? referrals.length : referrals.filter((r) => r.status === st).length})
          </button>
        ))}
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Referred Patients ({filtered.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filtered.length === 0 ? (
            <div className="table-empty">No referrals found matching the selected filter.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Referral #</th>
                    <th>Patient Name</th>
                    <th>Priority</th>
                    <th>From PHC</th>
                    <th>Reason & Findings</th>
                    <th>Status</th>
                    <th>Action Lifecycle</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map((r) => (
                    <tr key={r.id}>
                      <td style={{ fontWeight: "700" }}>{r.referralNumber}</td>
                      <td>
                        <strong>{r.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{r.patientNumber}</div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={r.priority} />
                      </td>
                      <td>{r.referredFromFacilityName || "Feeder PHC"}</td>
                      <td style={{ maxWidth: "250px" }}>
                        <div><strong>Reason:</strong> {r.reason || "—"}</div>
                        {r.clinicalFindings && (
                          <div style={{ fontSize: "12px", color: "var(--text-muted)", marginTop: "2px" }}>
                            Findings: {r.clinicalFindings}
                          </div>
                        )}
                      </td>
                      <td>
                        <StatusBadge status={r.status} />
                      </td>
                      <td>
                        <div style={{ display: "flex", gap: "6px", flexWrap: "wrap" }}>
                          {/* 1. PENDING -> Accept or Reject */}
                          {r.status === "PENDING" && (
                            <>
                              <button
                                className="btn btn-sm btn-primary"
                                onClick={() => handleAccept(r.id)}
                                disabled={actionLoading}
                              >
                                ✓ Accept
                              </button>
                              <button
                                className="btn btn-sm btn-danger"
                                onClick={() => {
                                  setSelectedReferral(r);
                                  setRejectModalOpen(true);
                                }}
                                disabled={actionLoading}
                              >
                                ✕ Reject
                              </button>
                            </>
                          )}

                          {/* 2. ACCEPTED -> Mark In Transit */}
                          {r.status === "ACCEPTED" && (
                            <button
                              className="btn btn-sm btn-secondary"
                              onClick={() => handleMarkInTransit(r.id)}
                              disabled={actionLoading}
                            >
                              🚑 Mark In Transit
                            </button>
                          )}

                          {/* 3. IN_TRANSIT -> Mark Arrived */}
                          {r.status === "IN_TRANSIT" && (
                            <button
                              className="btn btn-sm btn-success"
                              onClick={() => handleMarkArrived(r.id)}
                              disabled={actionLoading}
                            >
                              🏥 Mark Arrived
                            </button>
                          )}

                          {/* 4. ARRIVED -> Create GH Visit */}
                          {r.status === "ARRIVED" && (
                            <button
                              className="btn btn-sm btn-primary"
                              onClick={() => handleCreateGhVisit(r.id)}
                              disabled={actionLoading}
                            >
                              ⚡ Create GH Visit & Consult
                            </button>
                          )}

                          {/* 5. Complete Referral option */}
                          {r.status !== "COMPLETED" && r.status !== "REJECTED" && r.status !== "CANCELLED" && (
                            <button
                              className="btn btn-sm btn-outline"
                              onClick={() => handleCompleteReferral(r.id)}
                              disabled={actionLoading}
                            >
                              Done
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

      {/* Reject Modal */}
      <Modal
        isOpen={rejectModalOpen}
        onClose={() => setRejectModalOpen(false)}
        title="Reject Incoming Referral"
      >
        <form onSubmit={handleReject}>
          <p style={{ fontSize: "14px", color: "var(--text-muted)", marginBottom: "16px" }}>
            Provide clinical reason for rejecting referral <strong>#{selectedReferral?.referralNumber}</strong>:
          </p>

          <div className="form-group" style={{ marginBottom: "20px" }}>
            <label className="form-label">Rejection Reason *</label>
            <input
              className="form-input"
              placeholder="e.g. ICU beds currently at full capacity / redirecting to tertiary unit"
              value={rejectionReason}
              onChange={(e) => setRejectionReason(e.target.value)}
              required
            />
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end" }}>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setRejectModalOpen(false)}
            >
              Cancel
            </button>
            <button type="submit" className="btn btn-danger" disabled={actionLoading}>
              {actionLoading ? "Rejecting..." : "Confirm Rejection"}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default GhReferrals;
