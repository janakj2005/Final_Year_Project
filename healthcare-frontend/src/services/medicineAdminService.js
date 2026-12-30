import api from "./api";

export const medicineAdminService = {
  administerMedicine: async (adminData) => {
    const response = await api.post("/api/medicine-administrations", adminData);
    return response.data;
  },

  getVisitMedicineHistory: async (visitId) => {
    const response = await api.get(`/api/medicine-administrations/visit/${visitId}`);
    return response.data;
  },

  getPatientMedicineHistory: async (patientId) => {
    const response = await api.get(`/api/medicine-administrations/patient/${patientId}`);
    return response.data;
  },
};

export default medicineAdminService;
