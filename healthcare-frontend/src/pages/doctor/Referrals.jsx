import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import referralService from "../../services/referralService";
import facilityService from "../../services/facilityService";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";
import Modal from "../../components/common/Modal";

export function Referrals() {
  const { user } = useAuth();
  const [referrals, setReferrals] = useState([]);
  const [facilities, setFacilities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  // Cancel Modal
  const [cancelModalOpen, setCancelModalOpen] = useState(false);
  const [selectedReferral, setSelectedReferral] = useState(null);
  const [cancelReason, setCancelReason] = useState("");
  const [actionLoading, setActionLoading] = useState(false);

  const loadReferrals = async () => {
    try {
      setLoading(true);
      const [refData, facData] = await Promise.all([
        referralService.getAllReferrals().catch(() => []),
        facilityService.getAllFacilities().catch(() => []),
      ]);
      setReferrals(refData || []);
      setFacilities(facData || []);
      setError("");
    } catch (err) {
      setError("Failed to load referrals list.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadReferrals();
  }, []);

  const handleCancelReferral = async (e) => {
    e.preventDefault();
    if (!cancelReason.trim()) {
      setError("Cancellation reason is required.");
      return;
    }

    try {
      setActionLoading(true);
      await referralService.cancelReferral(selectedReferral.id, {
        cancellationReason: cancelReason,
      });
      setMessage("✓ Referral cancelled successfully.");
      setCancelModalOpen(false);
      setCancelReason("");
      setSelectedReferral(null);
      loadReferrals();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to cancel referral.");
    } finally {
      setActionLoading(false);
    }
  };

  return (
    <div className="doctor-referrals-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🚑 Emergency PHC → GH Referrals</h1>
          <p className="page-subtitle">
            Monitor referral pipeline, transport status, and hospital acceptance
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

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Referral Pipeline ({referrals.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : referrals.length === 0 ? (
            <div className="table-empty">No referrals recorded yet.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Referral #</th>
                    <th>Patient Name</th>
                    <th>Priority</th>
                    <th>From PHC</th>
                    <th>To GH</th>
                    <th>Status</th>
                    <th>Reason</th>
                    <th>Dispatched At</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {referrals.map((r) => (
                    <tr key={r.id}>
                      <td style={{ fontWeight: "700" }}>{r.referralNumber}</td>
                      <td>
                        <strong>{r.patientName}</strong>
                        <div style={{ fontSize: "11px", color: "var(--text-muted)" }}>{r.patientNumber}</div>
                      </td>
                      <td>
                        <RiskBadge riskLevel={r.riskLevel || r.priority} />
                      </td>
                      <td>{r.sourceFacilityName || r.referredFromFacilityName || "PHC"}</td>
                      <td>
                        <strong>{r.destinationFacilityName || r.referredToFacilityName || "General Hospital"}</strong>
                      </td>
                      <td>
                        <StatusBadge status={r.status} />
                      </td>
                      <td style={{ maxWidth: "200px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                        {r.referralReason || r.reason || "—"}
                      </td>
                      <td>
                        {r.referredAt || r.createdAt ? new Date(r.referredAt || r.createdAt).toLocaleDateString([], { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }) : "—"}
                      </td>
                      <td>
                        {r.status === "PENDING" && (
                          <button
                            className="btn btn-sm btn-danger"
                            onClick={() => {
                              setSelectedReferral(r);
                              setCancelModalOpen(true);
                            }}
                          >
                            Cancel Referral
                          </button>
                        )}
                        {r.status !== "PENDING" && (
                          <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>Locked</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Cancel Referral Modal */}
      <Modal
        isOpen={cancelModalOpen}
        onClose={() => setCancelModalOpen(false)}
        title="Cancel Pending Referral"
      >
        <form onSubmit={handleCancelReferral}>
          <p style={{ fontSize: "14px", color: "var(--text-muted)", marginBottom: "16px" }}>
            Are you sure you want to cancel referral <strong>#{selectedReferral?.referralNumber}</strong> for patient {selectedReferral?.patientName}?
          </p>

          <div className="form-group" style={{ marginBottom: "20px" }}>
            <label className="form-label">Cancellation Reason *</label>
            <input
              className="form-input"
              placeholder="e.g. Patient condition stabilized at PHC"
              value={cancelReason}
              onChange={(e) => setCancelReason(e.target.value)}
              required
            />
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end" }}>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setCancelModalOpen(false)}
            >
              Back
            </button>
            <button type="submit" className="btn btn-danger" disabled={actionLoading}>
              {actionLoading ? "Cancelling..." : "Confirm Cancel Referral"}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default Referrals;
