import { createContext, useContext, useState, useEffect } from "react";
import api from "../services/api";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem("token"));

  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem("user");
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const [loading, setLoading] = useState(true);

  // Fetch full staff/facility details if user has staffId but no facility stored yet
  useEffect(() => {
    const enrichUserData = async () => {
      if (token && user && user.staffId && (!user.facilityId || !user.facilityName)) {
        try {
          const staffRes = await api.get(`/api/staff/${user.staffId}`);
          if (staffRes.data && staffRes.data.facility) {
            const enriched = {
              ...user,
              facilityId: staffRes.data.facility.id,
              facilityName: staffRes.data.facility.name,
              facilityType: staffRes.data.facility.type,
              department: staffRes.data.department,
              specialization: staffRes.data.specialization,
            };
            setUser(enriched);
            localStorage.setItem("user", JSON.stringify(enriched));
          }
        } catch (err) {
          console.warn("Could not enrich staff facility data", err);
        }
      }
      setLoading(false);
    };

    enrichUserData();
  }, [token, user?.staffId]);

  const login = async (loginResponse) => {
    localStorage.setItem("token", loginResponse.token);

    let userData = {
      username: loginResponse.username,
      role: loginResponse.role,
      staffId: loginResponse.staffId,
      fullName: loginResponse.fullName,
      facilityId: null,
      facilityName: null,
    };

    // Try fetching staff details immediately upon login
    if (loginResponse.staffId) {
      try {
        const staffRes = await api.get(`/api/staff/${loginResponse.staffId}`);
        if (staffRes.data && staffRes.data.facility) {
          userData.facilityId = staffRes.data.facility.id;
          userData.facilityName = staffRes.data.facility.name;
          userData.facilityType = staffRes.data.facility.type;
          userData.department = staffRes.data.department;
          userData.specialization = staffRes.data.specialization;
        }
      } catch (err) {
        console.warn("Could not load staff info on login", err);
      }
    }

    localStorage.setItem("user", JSON.stringify(userData));
    setToken(loginResponse.token);
    setUser(userData);
    return userData;
  };

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setToken(null);
    setUser(null);
  };

  const hasRole = (allowedRoles) => {
    if (!user || !user.role) return false;
    if (Array.isArray(allowedRoles)) {
      return allowedRoles.includes(user.role);
    }
    return user.role === allowedRoles;
  };

  return (
    <AuthContext.Provider
      value={{
        token,
        user,
        loading,
        login,
        logout,
        hasRole,
        isAuthenticated: !!token,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}