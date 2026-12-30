import api from "./api";

export const prescriptionService = {
  createPrescription: async (prescriptionData) => {
    const response = await api.post("/api/prescriptions", prescriptionData);
    return response.data;
  },

  getVisitPrescriptions: async (visitId) => {
    const response = await api.get(`/api/prescriptions/visit/${visitId}`);
    return response.data;
  },

  getPatientPrescriptions: async (patientId) => {
    const response = await api.get(`/api/prescriptions/patient/${patientId}`);
    return response.data;
  },

  updatePrescription: async (id, updateData) => {
    const response = await api.put(`/api/prescriptions/${id}`, updateData);
    return response.data;
  },
};

export default prescriptionService;
