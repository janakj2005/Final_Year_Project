import api from "./api";

export const staffService = {
  // Staff APIs
  createStaff: async (staffData) => {
    const response = await api.post("/api/staff", staffData);
    return response.data;
  },

  getAllStaff: async () => {
    const response = await api.get("/api/staff");
    return response.data;
  },

  getStaffById: async (id) => {
    const response = await api.get(`/api/staff/${id}`);
    return response.data;
  },

  getStaffMonitoring: async (facilityId) => {
    const response = await api.get(`/api/staff/monitoring/${facilityId}`);
    return response.data;
  },

  // User Account API
  createUser: async (userData) => {
    const response = await api.post("/api/users", userData);
    return response.data;
  },

  // Staff Duty & Roster
  assignDuty: async (dutyData) => {
    const response = await api.post("/api/staff-duties", dutyData);
    return response.data;
  },

  getFacilityDutyRoster: async (facilityId, date) => {
    const response = await api.get(`/api/staff-duties/facility/${facilityId}?date=${date}`);
    return response.data;
  },

  getOnDutyStaff: async (facilityId) => {
    const response = await api.get(`/api/staff-duties/facility/${facilityId}/on-duty`);
    return response.data;
  },

  getStaffDutyHistory: async (staffId) => {
    const response = await api.get(`/api/staff-duties/staff/${staffId}`);
    return response.data;
  },

  getDutySummary: async (facilityId, date) => {
    const response = await api.get(`/api/staff-duties/facility/${facilityId}/summary?date=${date}`);
    return response.data;
  },

  checkIn: async (dutyId) => {
    const response = await api.patch(`/api/staff-duties/${dutyId}/check-in`);
    return response.data;
  },

  checkOut: async (dutyId) => {
    const response = await api.patch(`/api/staff-duties/${dutyId}/check-out`);
    return response.data;
  },

  markAbsent: async (dutyId) => {
    const response = await api.patch(`/api/staff-duties/${dutyId}/absent`);
    return response.data;
  },

  cancelDuty: async (dutyId) => {
    const response = await api.patch(`/api/staff-duties/${dutyId}/cancel`);
    return response.data;
  },
};

export default staffService;
