export function RiskBadge({ riskLevel, confidence }) {
  if (!riskLevel) return <span className="badge badge-gray">N/A</span>;

  const normalized = String(riskLevel).toUpperCase();

  let badgeClass = "badge-gray";
  let pulse = false;

  if (normalized === "CRITICAL") {
    badgeClass = "badge-critical";
    pulse = true;
  } else if (normalized === "HIGH") {
    badgeClass = "badge-high";
  } else if (normalized === "MODERATE" || normalized === "MEDIUM") {
    badgeClass = "badge-moderate";
  } else if (normalized === "LOW") {
    badgeClass = "badge-low";
  }

  return (
    <span className={`risk-badge ${badgeClass} ${pulse ? "pulse" : ""}`}>
      <span className="dot"></span>
      <span>{normalized}</span>
      {confidence != null && (
        <span className="confidence-pill">
          {typeof confidence === "number"
            ? `${(confidence > 1 ? confidence : confidence * 100).toFixed(1)}%`
            : confidence}
        </span>
      )}
    </span>
  );
}

export default RiskBadge;
