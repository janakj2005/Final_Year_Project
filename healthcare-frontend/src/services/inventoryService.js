import api from "./api";

export const inventoryService = {
  // Medicine Master Catalog
  createMedicine: async (medicineData) => {
    const response = await api.post("/api/medicines", medicineData);
    return response.data;
  },

  getActiveMedicines: async () => {
    const response = await api.get("/api/medicines");
    return response.data;
  },

  getMedicineById: async (medicineId) => {
    const response = await api.get(`/api/medicines/${medicineId}`);
    return response.data;
  },

  searchMedicines: async (name) => {
    const response = await api.get(`/api/medicines/search?name=${encodeURIComponent(name)}`);
    return response.data;
  },

  // Inventory & Stock
  stockIn: async (stockInData) => {
    const response = await api.post("/api/medicine-inventory/stock-in", stockInData);
    return response.data;
  },

  stockOut: async (stockOutData) => {
    const response = await api.post("/api/medicine-inventory/stock-out", stockOutData);
    return response.data;
  },

  getFacilityInventory: async (facilityId) => {
    const response = await api.get(`/api/medicine-inventory/facility/${facilityId}`);
    return response.data;
  },

  getLowStockMedicines: async (facilityId) => {
    const response = await api.get(`/api/medicine-inventory/facility/${facilityId}/low-stock`);
    return response.data;
  },

  getExpiringSoonMedicines: async (facilityId, days = 30) => {
    const response = await api.get(`/api/medicine-inventory/facility/${facilityId}/expiring-soon?days=${days}`);
    return response.data;
  },

  getExpiredMedicines: async (facilityId) => {
    const response = await api.get(`/api/medicine-inventory/facility/${facilityId}/expired`);
    return response.data;
  },

  getFacilityTransactions: async (facilityId) => {
    const response = await api.get(`/api/medicine-inventory/facility/${facilityId}/transactions`);
    return response.data;
  },

  getBatchTransactions: async (inventoryId) => {
    const response = await api.get(`/api/medicine-inventory/${inventoryId}/transactions`);
    return response.data;
  },

  getInventoryDashboard: async (facilityId) => {
    const response = await api.get(`/api/medicine-inventory/facility/${facilityId}/dashboard`);
    return response.data;
  },
};

export default inventoryService;
