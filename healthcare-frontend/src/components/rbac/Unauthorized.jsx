import { useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

export function Unauthorized() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  const getDashboardPath = () => {
    switch (user?.role) {
      case "PHC_NURSE":
        return "/nurse";
      case "PHC_DOCTOR":
        return "/phc-doctor";
      case "GH_DOCTOR":
        return "/gh-doctor";
      case "GH_ADMIN":
        return "/gh-admin";
      case "REGIONAL_HEAD":
        return "/regional-head";
      case "STATE_HEAD":
        return "/state-head";
      default:
        return "/login";
    }
  };

  return (
    <div style={{
      display: "flex",
      flexDirection: "column",
      alignItems: "center",
      justifyContent: "center",
      minHeight: "100vh",
      padding: "20px",
      textAlign: "center",
      background: "#f8fafc"
    }}>
      <div style={{
        background: "#fff",
        padding: "40px",
        borderRadius: "16px",
        boxShadow: "0 10px 25px -5px rgba(0, 0, 0, 0.1)",
        maxWidth: "480px",
        width: "100%"
      }}>
        <div style={{
          fontSize: "48px",
          marginBottom: "16px",
          lineHeight: "1"
        }}>🚫</div>
        <h1 style={{ fontSize: "24px", color: "#0f172a", marginBottom: "8px" }}>Access Restricted</h1>
        <p style={{ color: "#64748b", marginBottom: "24px", fontSize: "15px" }}>
          You do not have permission to view this resource with your current role (<strong>{user?.role || "GUEST"}</strong>).
        </p>
        <div style={{ display: "flex", gap: "12px", justifyContent: "center" }}>
          <button
            onClick={() => navigate(getDashboardPath())}
            style={{
              padding: "10px 20px",
              background: "#4f46e5",
              color: "#fff",
              border: "none",
              borderRadius: "8px",
              fontWeight: "600",
              cursor: "pointer"
            }}
          >
            Go to My Dashboard
          </button>
          <button
            onClick={logout}
            style={{
              padding: "10px 20px",
              background: "#f1f5f9",
              color: "#475569",
              border: "1px solid #cbd5e1",
              borderRadius: "8px",
              fontWeight: "600",
              cursor: "pointer"
            }}
          >
            Sign Out
          </button>
        </div>
      </div>
    </div>
  );
}

export default Unauthorized;
