export function TrendBarChart({ title, data, color = "#4f46e5", height = 180 }) {
  if (!data || data.length === 0) {
    return (
      <div className="trend-chart-card">
        <h3>{title}</h3>
        <p className="empty-text">No trend data available.</p>
      </div>
    );
  }

  // Find max value for scaling
  const values = data.map((d) => Number(d.count ?? d.totalVisits ?? d.totalTreatments ?? d.totalReferrals ?? 0));
  const maxVal = Math.max(...values, 1);

  return (
    <div className="trend-chart-card">
      <div className="chart-header">
        <h3>{title}</h3>
        <span className="chart-total">
          Total: {values.reduce((a, b) => a + b, 0)}
        </span>
      </div>
      <div className="chart-bars-container" style={{ height: `${height}px` }}>
        {data.map((item, idx) => {
          const val = values[idx];
          const heightPercent = Math.max(8, (val / maxVal) * 100);
          const rawDate = item.date || item.day || `Day ${idx + 1}`;
          const formattedDate = typeof rawDate === "string" && rawDate.includes("-")
            ? rawDate.split("-").slice(1).join("/")
            : rawDate;

          return (
            <div key={idx} className="chart-col">
              <div className="bar-wrapper">
                <div
                  className="bar"
                  style={{
                    height: `${heightPercent}%`,
                    backgroundColor: color,
                  }}
                  title={`${formattedDate}: ${val}`}
                >
                  <span className="bar-value">{val}</span>
                </div>
              </div>
              <span className="bar-label">{formattedDate}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default TrendBarChart;
