import api from "./api";

export const facilityService = {
  createFacility: async (facilityData) => {
    const response = await api.post("/api/facilities", facilityData);
    return response.data;
  },

  getAllFacilities: async () => {
    const response = await api.get("/api/facilities");
    return response.data;
  },

  getFacilityById: async (id) => {
    const response = await api.get(`/api/facilities/${id}`);
    return response.data;
  },
};

export default facilityService;
