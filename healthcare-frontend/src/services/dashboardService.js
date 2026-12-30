import api from "./api";

export const dashboardService = {
  // ================= GH ADMIN DASHBOARD =================
  getGhAdminDashboard: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}`);
    return response.data;
  },

  getGhAdminCriticalPatients: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/critical-patients`);
    return response.data;
  },

  getGhAdminWaitingPatients: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/waiting-patients`);
    return response.data;
  },

  getGhAdminInConsultation: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/in-consultation`);
    return response.data;
  },

  getGhAdminRecentTreatments: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/recent-treatments`);
    return response.data;
  },

  getGhAdminDoctorPerformance: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/doctor-performance`);
    return response.data;
  },

  getGhAdminVisitTrend: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/visit-trend`);
    return response.data;
  },

  getGhAdminTreatmentTrend: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/treatment-trend`);
    return response.data;
  },

  getGhAdminReferralTrend: async (facilityId) => {
    const response = await api.get(`/api/dashboard/gh-admin/facility/${facilityId}/referral-trend`);
    return response.data;
  },

  // ================= REGIONAL HEAD DASHBOARD =================
  getRegionalHeadDashboard: async () => {
    const response = await api.get("/api/regional-head/dashboard");
    return response.data;
  },

  getRegionalHeadFacilities: async () => {
    const response = await api.get("/api/regional-head/dashboard/facilities");
    return response.data;
  },

  getRegionalHeadAlerts: async () => {
    const response = await api.get("/api/regional-head/dashboard/alerts");
    return response.data;
  },

  getRegionalHeadFacilityDetail: async (facilityId) => {
    const response = await api.get(`/api/regional-head/dashboard/facilities/${facilityId}`);
    return response.data;
  },

  getRegionalHeadDoctorPerformanceByFacility: async (facilityId) => {
    const response = await api.get(`/api/regional-head/dashboard/facilities/${facilityId}/doctors/performance`);
    return response.data;
  },

  // ================= STATE HEAD DASHBOARD =================
  getStateHeadDashboard: async () => {
    const response = await api.get("/api/state-head/dashboard");
    return response.data;
  },

  getStateHeadFacilities: async () => {
    const response = await api.get("/api/state-head/dashboard/facilities");
    return response.data;
  },

  getStateHeadAlerts: async () => {
    const response = await api.get("/api/state-head/dashboard/alerts");
    return response.data;
  },

  getStateHeadDistricts: async () => {
    const response = await api.get("/api/state-head/dashboard/districts");
    return response.data;
  },

  getStateHeadFacilitiesByDistrict: async (district) => {
    const response = await api.get(`/api/state-head/dashboard/districts/${encodeURIComponent(district)}/facilities`);
    return response.data;
  },

  getStateHeadFacilityDetail: async (facilityId) => {
    const response = await api.get(`/api/state-head/dashboard/facilities/${facilityId}`);
    return response.data;
  },

  getStateHeadDoctorPerformanceByFacility: async (facilityId) => {
    const response = await api.get(`/api/state-head/dashboard/facilities/${facilityId}/doctors/performance`);
    return response.data;
  },
};

export default dashboardService;
