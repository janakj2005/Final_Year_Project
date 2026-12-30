import { useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

export function NotFound() {
  const navigate = useNavigate();
  const { user } = useAuth();

  const handleReturn = () => {
    switch (user?.role) {
      case "PHC_NURSE":
        navigate("/nurse");
        break;
      case "PHC_DOCTOR":
        navigate("/phc-doctor");
        break;
      case "GH_DOCTOR":
        navigate("/gh-doctor");
        break;
      case "GH_ADMIN":
        navigate("/gh-admin");
        break;
      case "REGIONAL_HEAD":
        navigate("/regional-head");
        break;
      case "STATE_HEAD":
        navigate("/state-head");
        break;
      default:
        navigate("/login");
    }
  };

  return (
    <div style={{
      display: "flex",
      flexDirection: "column",
      alignItems: "center",
      justifyContent: "center",
      minHeight: "80vh",
      padding: "20px",
      textAlign: "center",
    }}>
      <div style={{ fontSize: "64px", marginBottom: "16px" }}>🔍</div>
      <h1 style={{ fontSize: "28px", fontWeight: "800", color: "var(--text-main)", marginBottom: "8px" }}>
        404 - Page Not Found
      </h1>
      <p style={{ color: "var(--text-muted)", maxWidth: "450px", marginBottom: "24px" }}>
        The requested healthcare portal resource or URL does not exist or has been relocated.
      </p>
      <button className="btn btn-primary btn-lg" onClick={handleReturn}>
        Return to Dashboard →
      </button>
    </div>
  );
}

export default NotFound;
