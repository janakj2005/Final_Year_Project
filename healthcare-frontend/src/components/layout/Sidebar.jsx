import { NavLink } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { useNotifications } from "../../context/NotificationContext";
import BrandLogo from "../common/BrandLogo";

export function Sidebar() {
  const { user } = useAuth();
  const { unreadCount } = useNotifications();

  const getRoleMenuItems = (role) => {
    switch (role) {
      case "PHC_NURSE":
        return [
          { label: "Dashboard", path: "/nurse", icon: "📊" },
          { label: "Register Patient", path: "/nurse/register-patient", icon: "➕" },
          { label: "Patients", path: "/nurse/patients", icon: "👥" },
          { label: "New Triage", path: "/nurse/triage", icon: "🩺" },
          { label: "Priority Patients", path: "/nurse/priority-queue", icon: "🚨" },
          { label: "Medicine Admin", path: "/nurse/medicine-admin", icon: "💊" },
          { label: "Notifications", path: "/notifications", icon: "🔔", badge: unreadCount },
        ];

      case "PHC_DOCTOR":
        return [
          { label: "Dashboard", path: "/phc-doctor", icon: "📊" },
          { label: "Waiting Patients", path: "/phc-doctor/waiting-patients", icon: "⏳" },
          { label: "Priority Queue", path: "/phc-doctor/priority-queue", icon: "🚨" },
          { label: "Referrals (PHC → GH)", path: "/phc-doctor/referrals", icon: "🚑" },
          { label: "My Performance", path: "/phc-doctor/performance", icon: "⭐" },
          { label: "Leaderboard", path: "/phc-doctor/leaderboard", icon: "🏆" },
          { label: "Notifications", path: "/notifications", icon: "🔔", badge: unreadCount },
        ];

      case "GH_DOCTOR":
        return [
          { label: "GH Dashboard", path: "/gh-doctor", icon: "🏥" },
          { label: "Referred Patients", path: "/gh-doctor/referrals", icon: "🚑" },
          { label: "Prescriptions", path: "/gh-doctor/prescriptions", icon: "📋" },
          { label: "My Performance", path: "/gh-doctor/performance", icon: "⭐" },
          { label: "Notifications", path: "/notifications", icon: "🔔", badge: unreadCount },
        ];

      case "GH_ADMIN":
        return [
          { label: "Overview Dashboard", path: "/gh-admin", icon: "📊" },
          { label: "Critical Patients", path: "/gh-admin/critical-patients", icon: "🚨" },
          { label: "Waiting Queue", path: "/gh-admin/waiting-patients", icon: "⏳" },
          { label: "Doctor Management", path: "/gh-admin/doctors", icon: "👨‍⚕️" },
          { label: "Staff & Duty Roster", path: "/gh-admin/staff", icon: "📅" },
          { label: "Medicine Stock", path: "/gh-admin/inventory", icon: "📦" },
          { label: "Medicine Catalog", path: "/gh-admin/medicines", icon: "💊" },
          { label: "Trends & Analytics", path: "/gh-admin/trends", icon: "📈" },
          { label: "System Audit Logs", path: "/gh-admin/audit-logs", icon: "📜" },
          { label: "Notifications", path: "/notifications", icon: "🔔", badge: unreadCount },
        ];

      case "REGIONAL_HEAD":
        return [
          { label: "Regional Dashboard", path: "/regional-head", icon: "🌐" },
          { label: "Facilities Monitoring", path: "/regional-head/facilities", icon: "🏥" },
          { label: "Regional Alerts", path: "/regional-head/alerts", icon: "🚨" },
          { label: "Doctor Performance", path: "/regional-head/doctors", icon: "🏆" },
          { label: "Audit Logs", path: "/regional-head/audit-logs", icon: "📜" },
          { label: "Notifications", path: "/notifications", icon: "🔔", badge: unreadCount },
        ];

      case "STATE_HEAD":
        return [
          { label: "State Command Center", path: "/state-head", icon: "🏛️" },
          { label: "Districts Monitoring", path: "/state-head/districts", icon: "🗺️" },
          { label: "State Facilities", path: "/state-head/facilities", icon: "🏥" },
          { label: "Statewide Alerts", path: "/state-head/alerts", icon: "🚨" },
          { label: "Doctor Leaderboard", path: "/state-head/doctors", icon: "🏆" },
          { label: "State Audit Logs", path: "/state-head/audit-logs", icon: "📜" },
          { label: "Notifications", path: "/notifications", icon: "🔔", badge: unreadCount },
        ];

      default:
        return [];
    }
  };

  const menuItems = getRoleMenuItems(user?.role);

  const getRoleDisplayName = (role) => {
    switch (role) {
      case "PHC_NURSE":
        return "PHC Nurse";
      case "PHC_DOCTOR":
        return "PHC Doctor";
      case "GH_DOCTOR":
        return "GH Doctor";
      case "GH_ADMIN":
        return "GH Admin";
      case "REGIONAL_HEAD":
        return "Regional Head";
      case "STATE_HEAD":
        return "State Head";
      default:
        return role;
    }
  };

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <BrandLogo size={38} />
        <div className="brand-info">
          <span className="brand-name">HealthCare</span>
          <span className="brand-tagline">Clinical Network</span>
        </div>
      </div>

      <div className="sidebar-role-card">
        <div className="role-avatar">
          {user?.fullName ? user.fullName.charAt(0).toUpperCase() : "U"}
        </div>
        <div className="role-details">
          <span className="user-name">{user?.fullName || user?.username}</span>
          <span className="role-badge">{getRoleDisplayName(user?.role)}</span>
        </div>
      </div>

      <nav className="sidebar-nav">
        <div className="nav-section-title">MAIN NAVIGATION</div>
        {menuItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            end={item.path === "/nurse" || item.path === "/phc-doctor" || item.path === "/gh-doctor" || item.path === "/gh-admin" || item.path === "/regional-head" || item.path === "/state-head"}
            className={({ isActive }) =>
              `nav-link ${isActive ? "nav-link-active" : ""}`
            }
          >
            <span className="nav-icon">{item.icon}</span>
            <span className="nav-label">{item.label}</span>
            {Boolean(item.badge) && item.badge > 0 && (
              <span className="nav-badge">{item.badge}</span>
            )}
          </NavLink>
        ))}
      </nav>

      <div className="sidebar-footer">
        <div className="facility-pill">
          <span className="facility-icon">📍</span>
          <span className="facility-name" title={user?.facilityName || "Primary Facility"}>
            {user?.facilityName || "Facility #1"}
          </span>
        </div>
      </div>
    </aside>
  );
}

export default Sidebar;
