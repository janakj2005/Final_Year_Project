import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import dashboardService from "../../services/dashboardService";
import TrendBarChart from "../../components/common/TrendBarChart";

export function TrendsAnalytics() {
  const { user } = useAuth();
  const facilityId = user?.facilityId || 1;

  const [visitTrend, setVisitTrend] = useState([]);
  const [treatmentTrend, setTreatmentTrend] = useState([]);
  const [referralTrend, setReferralTrend] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadTrends = async () => {
    try {
      setLoading(true);
      const [vTrend, tTrend, rTrend] = await Promise.all([
        dashboardService.getGhAdminVisitTrend(facilityId).catch(() => []),
        dashboardService.getGhAdminTreatmentTrend(facilityId).catch(() => []),
        dashboardService.getGhAdminReferralTrend(facilityId).catch(() => []),
      ]);
      setVisitTrend(vTrend || []);
      setTreatmentTrend(tTrend || []);
      setReferralTrend(rTrend || []);
      setError("");
    } catch (err) {
      setError("Failed to load 7-day trend analytics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadTrends();
  }, [facilityId]);

  return (
    <div className="trends-analytics-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">📈 Hospital Operational Trends & Analytics</h1>
          <p className="page-subtitle">
            7-day rolling patterns for patient footfall, clinical discharge throughput, and incoming referrals
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={loadTrends} disabled={loading}>
            🔄 Refresh Trends
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      <div style={{ display: "flex", flexDirection: "column", gap: "24px" }}>
        <TrendBarChart
          title="📈 Daily Patient Visits (7-Day Trend)"
          data={visitTrend}
          color="#4f46e5"
          height={220}
        />

        <TrendBarChart
          title="✅ Daily Completed Treatments & Discharges (7-Day Trend)"
          data={treatmentTrend}
          color="#10b981"
          height={220}
        />

        <TrendBarChart
          title="🚑 Daily Inbound Emergency Referrals (7-Day Trend)"
          data={referralTrend}
          color="#f97316"
          height={220}
        />
      </div>
    </div>
  );
}

export default TrendsAnalytics;
