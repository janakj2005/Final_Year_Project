import api from "./api";

export const triageService = {
  createTriage: async (triageData) => {
    const response = await api.post("/api/triage", triageData);
    return response.data;
  },

  getAllVisits: async () => {
    const response = await api.get("/api/triage");
    return response.data;
  },

  getVisitById: async (id) => {
    const response = await api.get(`/api/triage/${id}`);
    return response.data;
  },

  getVisitByNumber: async (visitNumber) => {
    const response = await api.get(`/api/triage/number/${visitNumber}`);
    return response.data;
  },

  getPriorityQueue: async () => {
    const response = await api.get("/api/triage/priority");
    return response.data;
  },

  getFacilityPriorityQueue: async (facilityId) => {
    const response = await api.get(`/api/triage/priority/facility/${facilityId}`);
    return response.data;
  },

  getPatientVisits: async (patientId) => {
    const response = await api.get(`/api/triage/patient/${patientId}`);
    return response.data;
  },

  acceptPatient: async (visitId, doctorId) => {
    const response = await api.patch(`/api/triage/${visitId}/accept`, {
      doctorId,
    });
    return response.data;
  },

  diagnosePatient: async (visitId, diagnosisData) => {
    const response = await api.patch(`/api/triage/${visitId}/diagnose`, diagnosisData);
    return response.data;
  },

  completeTreatment: async (visitId) => {
    const response = await api.patch(`/api/triage/${visitId}/complete-treatment`);
    return response.data;
  },
};

export default triageService;
