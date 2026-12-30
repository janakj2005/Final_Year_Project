export function StatusBadge({ status }) {
  if (!status) return <span className="status-badge status-default">Unknown</span>;

  const normalized = String(status).toUpperCase();

  let className = "status-default";

  switch (normalized) {
    case "TRIAGE_COMPLETED":
    case "WAITING_FOR_DOCTOR":
    case "PENDING":
      className = "status-amber";
      break;
    case "IN_CONSULTATION":
    case "IN_TRANSIT":
    case "ACCEPTED":
      className = "status-blue";
      break;
    case "ARRIVED":
    case "DIAGNOSED":
      className = "status-purple";
      break;
    case "TREATMENT_COMPLETED":
    case "COMPLETED":
    case "ACTIVE":
    case "PRESENT":
      className = "status-green";
      break;
    case "CLOSED":
      className = "status-gray";
      break;
    case "REJECTED":
    case "CANCELLED":
    case "ABSENT":
      className = "status-red";
      break;
    default:
      className = "status-default";
  }

  const formatted = normalized.replace(/_/g, " ");

  return <span className={`status-badge ${className}`}>{formatted}</span>;
}

export default StatusBadge;
