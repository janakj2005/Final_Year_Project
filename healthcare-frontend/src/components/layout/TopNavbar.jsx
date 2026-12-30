import { useState, useRef, useEffect } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { useNotifications } from "../../context/NotificationContext";

export function TopNavbar() {
  const { user, logout } = useAuth();
  const { unreadCount, notifications, fetchNotifications, markAsRead, markAllAsRead } =
    useNotifications();
  const navigate = useNavigate();

  const [dropdownOpen, setDropdownOpen] = useState(false);
  const dropdownRef = useRef(null);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setDropdownOpen(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const handleToggleNotifications = () => {
    if (!dropdownOpen) {
      fetchNotifications();
    }
    setDropdownOpen((prev) => !prev);
  };

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <header className="top-navbar">
      <div className="navbar-left">
        <div className="navbar-facility-tag">
          <span className="live-pulse-dot"></span>
          <span className="facility-label">
            {user?.facilityName ? `${user.facilityName}` : "Tamil Nadu Health Mission"}
          </span>
        </div>
      </div>

      <div className="navbar-right">
        {/* Notifications Dropdown */}
        <div className="notification-wrapper" ref={dropdownRef}>
          <button
            className="navbar-icon-btn"
            onClick={handleToggleNotifications}
            title="Notifications"
          >
            🔔
            {unreadCount > 0 && <span className="notification-badge">{unreadCount}</span>}
          </button>

          {dropdownOpen && (
            <div className="notifications-dropdown">
              <div className="dropdown-header">
                <h3>Notifications</h3>
                {unreadCount > 0 && (
                  <button className="text-btn" onClick={markAllAsRead}>
                    Mark all as read
                  </button>
                )}
              </div>

              <div className="dropdown-list">
                {notifications.length === 0 ? (
                  <p className="dropdown-empty">No notifications found.</p>
                ) : (
                  notifications.slice(0, 5).map((n) => (
                    <div
                      key={n.id}
                      className={`notification-item ${!n.read ? "unread" : ""}`}
                      onClick={() => {
                        if (!n.read) markAsRead(n.id);
                        setDropdownOpen(false);
                        navigate("/notifications");
                      }}
                    >
                      <div className="notif-title">{n.title}</div>
                      <div className="notif-msg">{n.message}</div>
                      <div className="notif-time">
                        {n.createdAt ? new Date(n.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) : "Just now"}
                      </div>
                    </div>
                  ))
                )}
              </div>

              <div className="dropdown-footer">
                <Link
                  to="/notifications"
                  onClick={() => setDropdownOpen(false)}
                  className="view-all-link"
                >
                  View All Notifications →
                </Link>
              </div>
            </div>
          )}
        </div>

        {/* User profile capsule */}
        <div className="navbar-user-capsule">
          <div className="user-text">
            <span className="user-fullname">{user?.fullName || user?.username}</span>
            <span className="user-role-text">{user?.role?.replace(/_/g, " ")}</span>
          </div>
          <button
            className="logout-btn"
            onClick={handleLogout}
            title="Logout"
          >
            Sign Out ⎋
          </button>
        </div>
      </div>
    </header>
  );
}

export default TopNavbar;
