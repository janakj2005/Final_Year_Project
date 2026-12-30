import api from "./api";

export const referralService = {
  createReferral: async (referralData) => {
    const response = await api.post("/api/referrals", referralData);
    return response.data;
  },

  getAllReferrals: async () => {
    const response = await api.get("/api/referrals");
    return response.data;
  },

  getReferralById: async (id) => {
    const response = await api.get(`/api/referrals/${id}`);
    return response.data;
  },

  getReferralByNumber: async (referralNumber) => {
    const response = await api.get(`/api/referrals/number/${referralNumber}`);
    return response.data;
  },

  getPatientReferrals: async (patientId) => {
    const response = await api.get(`/api/referrals/patient/${patientId}`);
    return response.data;
  },

  getPendingReferralsForFacility: async (facilityId) => {
    const response = await api.get(`/api/referrals/pending/facility/${facilityId}`);
    return response.data;
  },

  // Referral Lifecycle Actions
  acceptReferral: async (referralId, doctorId) => {
    const response = await api.patch(`/api/referrals/${referralId}/accept?doctorId=${doctorId}`);
    return response.data;
  },

  rejectReferral: async (referralId, rejectionData) => {
    const response = await api.patch(`/api/referrals/${referralId}/reject`, rejectionData);
    return response.data;
  },

  cancelReferral: async (referralId, cancelData) => {
    const response = await api.patch(`/api/referrals/${referralId}/cancel`, cancelData);
    return response.data;
  },

  markInTransit: async (referralId) => {
    const response = await api.patch(`/api/referrals/${referralId}/in-transit`);
    return response.data;
  },

  markArrived: async (referralId) => {
    const response = await api.patch(`/api/referrals/${referralId}/arrived`);
    return response.data;
  },

  completeReferral: async (referralId) => {
    const response = await api.patch(`/api/referrals/${referralId}/complete`);
    return response.data;
  },
};

export default referralService;
