export function StatCard({
  title,
  value,
  subtitle,
  icon,
  variant = "default",
  trend,
  onClick,
}) {
  return (
    <div
      className={`stat-card stat-card-${variant} ${onClick ? "clickable" : ""}`}
      onClick={onClick}
    >
      <div className="stat-header">
        <span className="stat-title">{title}</span>
        {icon && <span className="stat-icon">{icon}</span>}
      </div>
      <div className="stat-body">
        <span className="stat-value">{value ?? "—"}</span>
        {trend && (
          <span className={`stat-trend ${trend.positive ? "trend-up" : "trend-down"}`}>
            {trend.positive ? "▲" : "▼"} {trend.text}
          </span>
        )}
      </div>
      {subtitle && <p className="stat-subtitle">{subtitle}</p>}
    </div>
  );
}

export default StatCard;
