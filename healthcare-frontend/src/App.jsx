import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./context/AuthContext";
import { NotificationProvider } from "./context/NotificationContext";

// Layout & RBAC
import AppLayout from "./components/layout/AppLayout";
import ProtectedRoute from "./components/rbac/ProtectedRoute";
import Unauthorized from "./components/rbac/Unauthorized";

// Auth
import Login from "./pages/auth/Login";

// Shared Pages
import Notifications from "./pages/shared/Notifications";
import NotFound from "./pages/shared/NotFound";

// Nurse Pages
import NurseDashboard from "./pages/nurse/NurseDashboard";
import RegisterPatient from "./pages/nurse/RegisterPatient";
import Patients from "./pages/nurse/Patients";
import PatientDetails from "./pages/nurse/PatientDetails";
import NewTriage from "./pages/nurse/NewTriage";
import PriorityQueue from "./pages/nurse/PriorityQueue";
import MedicineAdmin from "./pages/nurse/MedicineAdmin";

// PHC Doctor Pages
import DoctorDashboard from "./pages/doctor/DoctorDashboard";
import DoctorConsultation from "./pages/doctor/DoctorConsultation";
import Referrals from "./pages/doctor/Referrals";
import DoctorPerformance from "./pages/doctor/DoctorPerformance";
import Leaderboard from "./pages/doctor/Leaderboard";
import WaitingPatients from "./pages/doctor/WaitingPatients";

// GH Doctor Pages
import GhDoctorDashboard from "./pages/ghDoctor/GhDoctorDashboard";
import GhReferrals from "./pages/ghDoctor/GhReferrals";
import GhPrescriptions from "./pages/ghDoctor/GhPrescriptions";

// GH Admin Pages
import GhAdminDashboard from "./pages/admin/GhAdminDashboard";
import CriticalPatients from "./pages/admin/CriticalPatients";
import WaitingPatientsAdmin from "./pages/admin/WaitingPatientsAdmin";
import DoctorManagement from "./pages/admin/DoctorManagement";
import StaffManagement from "./pages/admin/StaffManagement";
import StaffDutyRoster from "./pages/admin/StaffDutyRoster";
import MedicineInventory from "./pages/admin/MedicineInventory";
import MedicineCatalog from "./pages/admin/MedicineCatalog";
import TrendsAnalytics from "./pages/admin/TrendsAnalytics";
import AdminAuditLogs from "./pages/admin/AdminAuditLogs";

// Regional Head Pages
import RegionalDashboard from "./pages/regional/RegionalDashboard";
import FacilityMonitoring from "./pages/regional/FacilityMonitoring";
import RegionalAlerts from "./pages/regional/RegionalAlerts";
import FacilityDetails from "./pages/regional/FacilityDetails";
import RegionalDoctors from "./pages/regional/RegionalDoctors";

// State Head Pages
import StateDashboard from "./pages/state/StateDashboard";
import DistrictMonitoring from "./pages/state/DistrictMonitoring";
import DistrictFacilities from "./pages/state/DistrictFacilities";
import StateFacilities from "./pages/state/StateFacilities";
import StateAlerts from "./pages/state/StateAlerts";
import StateDoctors from "./pages/state/StateDoctors";

function RoleDashboard() {
  const { user, isAuthenticated } = useAuth();

  if (!isAuthenticated || !user) {
    return <Navigate to="/login" replace />;
  }

  const dashboardByRole = {
    PHC_NURSE: "/nurse",
    PHC_DOCTOR: "/phc-doctor",
    GH_DOCTOR: "/gh-doctor",
    GH_ADMIN: "/gh-admin",
    REGIONAL_HEAD: "/regional-head",
    STATE_HEAD: "/state-head",
  };

  const path = dashboardByRole[user.role] || "/login";
  return <Navigate to={path} replace />;
}

function App() {
  return (
    <AuthProvider>
      <NotificationProvider>
        <BrowserRouter>
          <Routes>
            {/* Public Routes */}
            <Route path="/login" element={<Login />} />
            <Route path="/unauthorized" element={<Unauthorized />} />
            <Route path="/dashboard" element={<RoleDashboard />} />
            <Route path="/" element={<Navigate to="/dashboard" replace />} />

            {/* Authenticated Layout for All Roles */}
            <Route element={<AppLayout />}>
              {/* Common Notifications accessible to all logged-in roles */}
              <Route
                element={
                  <ProtectedRoute
                    allowedRoles={[
                      "PHC_NURSE",
                      "PHC_DOCTOR",
                      "GH_DOCTOR",
                      "GH_ADMIN",
                      "REGIONAL_HEAD",
                      "STATE_HEAD",
                    ]}
                  />
                }
              >
                <Route path="/notifications" element={<Notifications />} />
              </Route>

              {/* 1. NURSE ROUTES (PHC_NURSE) */}
              <Route element={<ProtectedRoute allowedRoles={["PHC_NURSE"]} />}>
                <Route path="/nurse" element={<NurseDashboard />} />
                <Route path="/nurse/register-patient" element={<RegisterPatient />} />
                <Route path="/nurse/patients" element={<Patients />} />
                <Route path="/nurse/patients/:id" element={<PatientDetails />} />
                <Route path="/nurse/triage" element={<NewTriage />} />
                <Route path="/nurse/priority-queue" element={<PriorityQueue />} />
                <Route path="/nurse/medicine-admin" element={<MedicineAdmin />} />
              </Route>

              {/* 2. PHC DOCTOR ROUTES (PHC_DOCTOR) */}
              <Route element={<ProtectedRoute allowedRoles={["PHC_DOCTOR", "GH_DOCTOR"]} />}>
                <Route path="/phc-doctor" element={<DoctorDashboard />} />
                <Route path="/phc-doctor/waiting-patients" element={<WaitingPatients />} />
                <Route path="/phc-doctor/priority-queue" element={<PriorityQueue />} />
                <Route path="/phc-doctor/visit/:visitId" element={<DoctorConsultation />} />
                <Route path="/phc-doctor/referrals" element={<Referrals />} />
                <Route path="/phc-doctor/performance" element={<DoctorPerformance />} />
                <Route path="/phc-doctor/leaderboard" element={<Leaderboard />} />
              </Route>

              {/* 3. GH DOCTOR ROUTES (GH_DOCTOR) */}
              <Route element={<ProtectedRoute allowedRoles={["GH_DOCTOR"]} />}>
                <Route path="/gh-doctor" element={<GhDoctorDashboard />} />
                <Route path="/gh-doctor/referrals" element={<GhReferrals />} />
                <Route path="/gh-doctor/prescriptions" element={<GhPrescriptions />} />
                <Route path="/gh-doctor/performance" element={<DoctorPerformance />} />
              </Route>

              {/* 4. GH ADMIN ROUTES (GH_ADMIN) */}
              <Route element={<ProtectedRoute allowedRoles={["GH_ADMIN", "REGIONAL_HEAD", "STATE_HEAD"]} />}>
                <Route path="/gh-admin" element={<GhAdminDashboard />} />
                <Route path="/gh-admin/critical-patients" element={<CriticalPatients />} />
                <Route path="/gh-admin/waiting-patients" element={<WaitingPatientsAdmin />} />
                <Route path="/gh-admin/doctors" element={<DoctorManagement />} />
                <Route path="/gh-admin/staff" element={<StaffManagement />} />
                <Route path="/gh-admin/staff/roster" element={<StaffDutyRoster />} />
                <Route path="/gh-admin/inventory" element={<MedicineInventory />} />
                <Route path="/gh-admin/medicines" element={<MedicineCatalog />} />
                <Route path="/gh-admin/trends" element={<TrendsAnalytics />} />
                <Route path="/gh-admin/audit-logs" element={<AdminAuditLogs />} />
              </Route>

              {/* 5. REGIONAL HEAD ROUTES (REGIONAL_HEAD) */}
              <Route element={<ProtectedRoute allowedRoles={["REGIONAL_HEAD", "STATE_HEAD"]} />}>
                <Route path="/regional-head" element={<RegionalDashboard />} />
                <Route path="/regional-head/facilities" element={<FacilityMonitoring />} />
                <Route path="/regional-head/alerts" element={<RegionalAlerts />} />
                <Route path="/regional-head/facility/:facilityId" element={<FacilityDetails />} />
                <Route path="/regional-head/doctors" element={<RegionalDoctors />} />
                <Route path="/regional-head/audit-logs" element={<AdminAuditLogs />} />
              </Route>

              {/* 6. STATE HEAD ROUTES (STATE_HEAD) */}
              <Route element={<ProtectedRoute allowedRoles={["STATE_HEAD"]} />}>
                <Route path="/state-head" element={<StateDashboard />} />
                <Route path="/state-head/districts" element={<DistrictMonitoring />} />
                <Route path="/state-head/districts/:district" element={<DistrictFacilities />} />
                <Route path="/state-head/facilities" element={<StateFacilities />} />
                <Route path="/state-head/alerts" element={<StateAlerts />} />
                <Route path="/state-head/facility/:facilityId" element={<FacilityDetails />} />
                <Route path="/state-head/doctors" element={<StateDoctors />} />
                <Route path="/state-head/audit-logs" element={<AdminAuditLogs />} />
              </Route>

              {/* 404 Catch All */}
              <Route path="*" element={<NotFound />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </NotificationProvider>
    </AuthProvider>
  );
}

export default App;