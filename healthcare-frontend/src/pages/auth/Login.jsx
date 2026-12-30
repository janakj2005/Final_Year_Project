import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { loginUser } from "../../services/authService";
import { useAuth } from "../../context/AuthContext";
import BrandLogo from "../../components/common/BrandLogo";

function Login() {
  const navigate = useNavigate();
  const { login } = useAuth();

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const demoAccounts = [
    { role: "Nurse", username: "Priya", pass: "Nurse@123", icon: "🩺" },
    { role: "PHC Doctor", username: "arun", pass: "Doctor@123", icon: "👨‍⚕️" },
    { role: "GH Doctor", username: "velloredoctor", pass: "Test@1234", icon: "🏥" },
    { role: "GH Admin", username: "rajeshhead", pass: "Rajesh@123", icon: "🏢" },
    { role: "Regional Head", username: "regionalhead", pass: "Regional@123", icon: "🌐" },
    { role: "State Head", username: "statehead", pass: "StateHead@123", icon: "🏛️" },
  ];

  const handleDemoFill = (u, p) => {
    setUsername(u);
    setPassword(p);
  };

  const handleLogin = async (e, customUser = null, customPass = null) => {
    if (e) e.preventDefault();

    const u = customUser || username;
    const p = customPass || password;

    setError("");
    setLoading(true);

    try {
      const response = await loginUser(u, p);
      const user = await login(response);

      // Route by role
      switch (user.role) {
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
          navigate("/dashboard");
      }
    } catch (err) {
      if (err.response?.data?.message) {
        setError(err.response.data.message);
      } else {
        setError("Invalid username or password. Please check your credentials.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page-container">
      <div className="login-glass-card">
        <div className="login-left-brand">
          <div>
            <div style={{ marginBottom: "20px" }}>
              <BrandLogo size={58} />
            </div>
            <h1 className="brand-hero-title">
              HealthCare<br />Clinical Network
            </h1>
            <p className="brand-hero-desc">
              Integrated Multi-Tier Health Information Management & Risk Intelligence System with Role-Based Access Control.
            </p>
          </div>

          <div style={{ marginTop: "40px" }}>
            <div style={{ display: "flex", gap: "10px", alignItems: "center", marginBottom: "10px" }}>
              <span style={{ fontSize: "20px" }}>🛡️</span>
              <span style={{ fontSize: "13px", color: "#c7d2fe" }}>Secure End-to-End JWT Auth</span>
            </div>
            <div style={{ display: "flex", gap: "10px", alignItems: "center", marginBottom: "10px" }}>
              <span style={{ fontSize: "20px" }}>🧠</span>
              <span style={{ fontSize: "13px", color: "#c7d2fe" }}>Machine Learning Triage Risk Model</span>
            </div>
            <div style={{ display: "flex", gap: "10px", alignItems: "center" }}>
              <span style={{ fontSize: "20px" }}>🚑</span>
              <span style={{ fontSize: "13px", color: "#c7d2fe" }}>PHC → GH Emergency Referral Pipeline</span>
            </div>
          </div>
        </div>

        <div className="login-right-form">
          <div className="login-header">
            <h2>Welcome Back</h2>
            <p>Sign in to access your clinical dashboard</p>
          </div>

          {error && <div className="alert-box alert-error">{error}</div>}

          <form onSubmit={(e) => handleLogin(e)}>
            <div className="form-group" style={{ marginBottom: "16px" }}>
              <label className="form-label">Username</label>
              <input
                className="form-input"
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="Enter clinical username"
                required
              />
            </div>

            <div className="form-group" style={{ marginBottom: "20px" }}>
              <label className="form-label">Password</label>
              <input
                className="form-input"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter password"
                required
              />
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-lg"
              style={{ width: "100%" }}
              disabled={loading}
            >
              {loading ? "Authenticating..." : "Sign In to Healthcare Portal →"}
            </button>
          </form>

          {/* Quick Demo Logins Section */}
          <div className="demo-login-section">
            <div className="demo-title">⚡ Quick 1-Click Role Login</div>
            <div className="demo-buttons-grid">
              {demoAccounts.map((item) => (
                <button
                  key={item.role}
                  type="button"
                  className="demo-role-btn"
                  onClick={() => {
                    handleDemoFill(item.username, item.pass);
                    handleLogin(null, item.username, item.pass);
                  }}
                  disabled={loading}
                >
                  <span>{item.icon}</span>
                  <span>{item.role}</span>
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Login;