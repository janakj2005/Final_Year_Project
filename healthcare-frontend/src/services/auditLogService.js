import api from "./api";

export const auditLogService = {
  getAllAuditLogs: async () => {
    const response = await api.get("/api/audit-logs");
    return response.data;
  },

  getMyAuditLogs: async () => {
    const response = await api.get("/api/audit-logs/my");
    return response.data;
  },

  getEntityHistory: async (entityType, entityId) => {
    const response = await api.get(`/api/audit-logs/${entityType}/${entityId}`);
    return response.data;
  },
};

export default auditLogService;
