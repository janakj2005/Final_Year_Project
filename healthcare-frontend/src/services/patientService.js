import api from "./api";

export const patientService = {
  registerPatient: async (patientData) => {
    const response = await api.post("/api/patients", patientData);
    return response.data;
  },

  getAllPatients: async () => {
    const response = await api.get("/api/patients");
    return response.data;
  },

  getPatientById: async (id) => {
    const response = await api.get(`/api/patients/${id}`);
    return response.data;
  },

  getPatientByNumber: async (patientNumber) => {
    const response = await api.get(`/api/patients/number/${patientNumber}`);
    return response.data;
  },
};

export default patientService;
