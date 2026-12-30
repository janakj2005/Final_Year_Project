import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useNotifications } from "../../context/NotificationContext";

export function Notifications() {
  const { notifications, loading, fetchNotifications, markAsRead, markAllAsRead } =
    useNotifications();
  const navigate = useNavigate();
  const [filter, setFilter] = useState("ALL");

  useEffect(() => {
    fetchNotifications();
  }, [fetchNotifications]);

  const filtered = notifications.filter((n) => {
    if (filter === "UNREAD") return !n.read;
    if (filter === "READ") return n.read;
    return true;
  });

  const handleNotificationClick = (n) => {
    if (!n.read) markAsRead(n.id);
    if (n.referenceType === "PATIENT" && n.referenceId) {
      navigate(`/nurse/patients/${n.referenceId}`);
    } else if (n.referenceType === "REFERRAL") {
      navigate(`/gh-doctor/referrals`);
    } else if (n.referenceType === "TRIAGE" && n.referenceId) {
      navigate(`/phc-doctor/visit/${n.referenceId}`);
    }
  };

  return (
    <div className="notifications-center-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">🔔 Clinical Alerts & Notifications Center</h1>
          <p className="page-subtitle">
            Real-time notifications for critical ML triage, patient referrals, consultations, and pharmacy orders
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={fetchNotifications} disabled={loading}>
            🔄 Refresh Alerts
          </button>
          {notifications.length > 0 && (
            <button className="btn btn-primary" onClick={markAllAsRead}>
              ✓ Mark All as Read
            </button>
          )}
        </div>
      </div>

      {/* Filter Tabs */}
      <div style={{ display: "flex", gap: "8px", marginBottom: "20px" }}>
        <button
          className={`btn btn-sm ${filter === "ALL" ? "btn-primary" : "btn-secondary"}`}
          onClick={() => setFilter("ALL")}
        >
          All ({notifications.length})
        </button>
        <button
          className={`btn btn-sm ${filter === "UNREAD" ? "btn-primary" : "btn-secondary"}`}
          onClick={() => setFilter("UNREAD")}
        >
          Unread ({notifications.filter((n) => !n.read).length})
        </button>
        <button
          className={`btn btn-sm ${filter === "READ" ? "btn-primary" : "btn-secondary"}`}
          onClick={() => setFilter("READ")}
        >
          Read ({notifications.filter((n) => n.read).length})
        </button>
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Live Clinical Notification Feed ({filtered.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filtered.length === 0 ? (
            <div style={{ padding: "40px 24px", textAlign: "center" }}>
              <div style={{ fontSize: "42px", marginBottom: "12px" }}>📭</div>
              <h3 style={{ fontSize: "17px", fontWeight: "700", color: "var(--text-main)", marginBottom: "6px" }}>
                No Notifications Found
              </h3>
              <p style={{ color: "var(--text-muted)", maxWidth: "540px", margin: "0 auto 24px auto", fontSize: "13.5px" }}>
                You have no active alerts for this filter. Notifications are generated automatically when clinical activities occur in the network:
              </p>

              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))", gap: "14px", maxWidth: "750px", margin: "0 auto", textAlign: "left" }}>
                <div style={{ padding: "14px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--border-color)" }}>
                  <strong style={{ fontSize: "13px", color: "var(--primary)", display: "block", marginBottom: "4px" }}>
                    🩺 ML Triage Alerts
                  </strong>
                  <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>
                    When a nurse triages a patient with Critical or High risk, priority alerts are sent to facility doctors.
                  </span>
                </div>

                <div style={{ padding: "14px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--border-color)" }}>
                  <strong style={{ fontSize: "13px", color: "var(--primary)", display: "block", marginBottom: "4px" }}>
                    🚑 Emergency Referrals
                  </strong>
                  <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>
                    When a PHC doctor dispatches an emergency referral, receiving GH doctors are instantly notified.
                  </span>
                </div>

                <div style={{ padding: "14px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--border-color)" }}>
                  <strong style={{ fontSize: "13px", color: "var(--primary)", display: "block", marginBottom: "4px" }}>
                    💊 Prescriptions & Pharmacy
                  </strong>
                  <span style={{ fontSize: "12px", color: "var(--text-muted)" }}>
                    When medications are prescribed by a doctor or stock levels drop below reorder thresholds.
                  </span>
                </div>
              </div>
            </div>
          ) : (
            <div style={{ display: "flex", flexDirection: "column" }}>
              {filtered.map((n) => (
                <div
                  key={n.id}
                  className={`notification-item ${!n.read ? "unread" : ""}`}
                  style={{ padding: "18px 24px", cursor: "pointer", borderBottom: "1px solid var(--border-color)" }}
                  onClick={() => handleNotificationClick(n)}
                >
                  <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", gap: "12px" }}>
                    <div style={{ display: "flex", gap: "14px", alignItems: "flex-start" }}>
                      <span style={{ fontSize: "22px" }}>
                        {n.type === "CRITICAL" || n.type === "CRITICAL_PATIENT" || n.type === "PRIORITY_PATIENT"
                          ? "🚨"
                          : n.type === "REFERRAL" || n.type === "REFERRAL_CREATED"
                          ? "🚑"
                          : n.type === "STOCK" || n.type === "LOW_STOCK"
                          ? "⚠️"
                          : "🔔"}
                      </span>
                      <div>
                        <h4 style={{ fontSize: "14.5px", fontWeight: "700", color: "var(--text-main)" }}>
                          {n.title}
                        </h4>
                        <p style={{ fontSize: "13.5px", color: "var(--text-muted)", marginTop: "3px" }}>
                          {n.message}
                        </p>
                        <div style={{ fontSize: "11px", color: "var(--text-light)", marginTop: "6px" }}>
                          {n.createdAt ? new Date(n.createdAt).toLocaleString() : "Just now"}
                          {n.referenceType && ` • Reference: ${n.referenceType} #${n.referenceId}`}
                        </div>
                      </div>
                    </div>

                    {!n.read && (
                      <button
                        className="btn btn-sm btn-outline"
                        onClick={(e) => {
                          e.stopPropagation();
                          markAsRead(n.id);
                        }}
                      >
                        Mark Read
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default Notifications;
