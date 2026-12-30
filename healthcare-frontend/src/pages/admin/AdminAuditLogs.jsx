import { useEffect, useState } from "react";
import auditLogService from "../../services/auditLogService";

export function AdminAuditLogs() {
  const [logs, setLogs] = useState([]);
  const [search, setSearch] = useState("");
  const [filterAction, setFilterAction] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadLogs = async () => {
    try {
      setLoading(true);
      const data = await auditLogService.getAllAuditLogs();
      setLogs(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load system audit trail.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadLogs();
  }, []);

  const filtered = logs.filter((log) => {
    const term = `${log.username || ""} ${log.action || ""} ${log.entityType || ""} ${log.description || ""}`.toLowerCase();
    const matchSearch = term.includes(search.toLowerCase());
    const matchAction = filterAction === "ALL" || log.action === filterAction;
    return matchSearch && matchAction;
  });

  return (
    <div className="admin-audit-logs-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">📜 System Security & Clinical Audit Logs</h1>
          <p className="page-subtitle">
            Immutable tracking of user actions, patient record modifications, and clinical events
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadLogs} disabled={loading}>
            🔄 Refresh Logs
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
              placeholder="Search by user, description, entity type, or action..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <select
              className="form-select"
              style={{ width: "auto" }}
              value={filterAction}
              onChange={(e) => setFilterAction(e.target.value)}
            >
              <option value="ALL">All Actions</option>
              <option value="LOGIN">LOGIN</option>
              <option value="CREATE_PATIENT">CREATE_PATIENT</option>
              <option value="CREATE_TRIAGE">CREATE_TRIAGE</option>
              <option value="START_CONSULTATION">START_CONSULTATION</option>
              <option value="DIAGNOSIS">DIAGNOSIS</option>
              <option value="CREATE_REFERRAL">CREATE_REFERRAL</option>
              <option value="STOCK_IN">STOCK_IN</option>
              <option value="STOCK_OUT">STOCK_OUT</option>
            </select>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Audit Trail Entries ({filtered.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filtered.length === 0 ? (
            <div className="table-empty">No audit logs found matching the filter.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Timestamp</th>
                    <th>User</th>
                    <th>Action</th>
                    <th>Entity Type</th>
                    <th>Entity ID</th>
                    <th>Description</th>
                    <th>IP Address</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map((log) => (
                    <tr key={log.id}>
                      <td style={{ fontSize: "12px", color: "var(--text-muted)", whiteSpace: "nowrap" }}>
                        {log.createdAt ? new Date(log.createdAt).toLocaleString() : "—"}
                      </td>
                      <td>
                        <strong>{log.username || `User #${log.userId}`}</strong>
                      </td>
                      <td>
                        <span className="status-badge status-purple">{log.action}</span>
                      </td>
                      <td>{log.entityType || "—"}</td>
                      <td>#{log.entityId || "—"}</td>
                      <td style={{ maxWidth: "300px" }}>{log.description}</td>
                      <td style={{ fontSize: "12px", color: "var(--text-light)" }}>{log.ipAddress || "127.0.0.1"}</td>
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

export default AdminAuditLogs;
