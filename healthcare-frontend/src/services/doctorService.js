import api from "./api";

export const doctorService = {
  startConsultation: async (visitId) => {
    const response = await api.patch(`/api/doctor/visits/${visitId}/start-consultation`);
    return response.data;
  },

  diagnosePatient: async (visitId, diagnosisData) => {
    const response = await api.patch(`/api/doctor/visits/${visitId}/diagnose`, diagnosisData);
    return response.data;
  },

  completeTreatment: async (visitId) => {
    const response = await api.patch(`/api/doctor/visits/${visitId}/complete-treatment`);
    return response.data;
  },

  closeVisit: async (visitId) => {
    const response = await api.patch(`/api/doctor/visits/${visitId}/close`);
    return response.data;
  },

  assignDoctor: async (visitId, doctorId) => {
    const response = await api.patch(`/api/doctor/visits/${visitId}/assign-doctor/${doctorId}`);
    return response.data;
  },

  createGhVisitFromReferral: async (referralId) => {
    const response = await api.post(`/api/doctor/referrals/${referralId}/create-gh-visit`);
    return response.data;
  },

  // Performance APIs
  getDoctorSummary: async (doctorId) => {
    const response = await api.get(`/api/doctor-performance/doctor/${doctorId}/summary`);
    return response.data;
  },

  getDoctorPerformanceHistory: async (doctorId) => {
    const response = await api.get(`/api/doctor-performance/doctor/${doctorId}`);
    return response.data;
  },

  getGlobalLeaderboard: async () => {
    const response = await api.get("/api/doctor-performance/leaderboard");
    return response.data;
  },

  getFacilityLeaderboard: async (facilityId) => {
    const response = await api.get(`/api/doctor-performance/leaderboard/facility/${facilityId}`);
    return response.data;
  },
};

export default doctorService;
