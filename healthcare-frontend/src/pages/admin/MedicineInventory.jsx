import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import inventoryService from "../../services/inventoryService";
import StatCard from "../../components/common/StatCard";
import Modal from "../../components/common/Modal";

export function MedicineInventory() {
  const { user } = useAuth();
  const facilityId = user?.facilityId || 1;

  const [inventory, setInventory] = useState([]);
  const [lowStock, setLowStock] = useState([]);
  const [expiringSoon, setExpiringSoon] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  // Stock In Modal
  const [stockInModal, setStockInModal] = useState(false);
  const [stockInForm, setStockInForm] = useState({
    medicineId: "",
    batchNumber: "",
    quantity: "100",
    expiryDate: "",
    unitCost: "10.0",
    supplier: "TN Medical Supplies Corp",
    notes: "",
  });

  // Stock Out Modal
  const [stockOutModal, setStockOutModal] = useState(false);
  const [stockOutForm, setStockOutForm] = useState({
    inventoryId: "",
    quantity: "10",
    reason: "DISPENSED",
    referenceId: "",
    notes: "",
  });

  const loadInventory = async () => {
    try {
      setLoading(true);
      const [invData, lowData, expData, meds] = await Promise.all([
        inventoryService.getFacilityInventory(facilityId).catch(() => []),
        inventoryService.getLowStockMedicines(facilityId).catch(() => []),
        inventoryService.getExpiringSoonMedicines(facilityId, 60).catch(() => []),
        inventoryService.getActiveMedicines().catch(() => []),
      ]);
      setInventory(invData || []);
      setLowStock(lowData || []);
      setExpiringSoon(expData || []);
      setMedicines(meds || []);
      setError("");
    } catch (err) {
      setError("Failed to load medicine inventory data.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadInventory();
  }, [facilityId]);

  const handleStockIn = async (e) => {
    e.preventDefault();
    try {
      setMessage("");
      setError("");
      await inventoryService.stockIn({
        ...stockInForm,
        medicineId: Number(stockInForm.medicineId),
        facilityId: Number(facilityId),
        quantity: Number(stockInForm.quantity),
        unitCost: Number(stockInForm.unitCost),
      });
      setMessage("✓ Stock-In batch recorded successfully!");
      setStockInModal(false);
      setStockInForm({
        medicineId: "",
        batchNumber: "",
        quantity: "100",
        expiryDate: "",
        unitCost: "10.0",
        supplier: "TN Medical Supplies Corp",
        notes: "",
      });
      loadInventory();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to stock in medicines.");
    }
  };

  const handleStockOut = async (e) => {
    e.preventDefault();
    try {
      setMessage("");
      setError("");
      await inventoryService.stockOut({
        ...stockOutForm,
        inventoryId: Number(stockOutForm.inventoryId),
        quantity: Number(stockOutForm.quantity),
      });
      setMessage("✓ Stock-Out adjustment recorded successfully!");
      setStockOutModal(false);
      loadInventory();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to dispense medicine stock.");
    }
  };

  return (
    <div className="medicine-inventory-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">📦 Pharmacy Stock & Medicine Inventory</h1>
          <p className="page-subtitle">
            Track batches, stock levels, reorder thresholds, and expiration dates
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-primary" onClick={() => setStockInModal(true)}>
            📥 Stock In (Add Batch)
          </button>
          <button className="btn btn-secondary" onClick={() => setStockOutModal(true)}>
            📤 Stock Out (Adjust)
          </button>
        </div>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      {/* KPI Stats */}
      <div className="stats-grid">
        <StatCard
          title="Total Medicine Batches"
          value={inventory.length}
          icon="📦"
          variant="primary"
          subtitle="Active batches in pharmacy"
        />
        <StatCard
          title="Low Stock Alerts"
          value={lowStock.length}
          icon="⚠️"
          variant="warning"
          subtitle="Stock below minimum threshold"
        />
        <StatCard
          title="Expiring Soon (60 Days)"
          value={expiringSoon.length}
          icon="⏳"
          variant="critical"
          subtitle="Batches near expiry date"
        />
        <StatCard
          title="Catalog Medicines"
          value={medicines.length}
          icon="💊"
          variant="success"
          subtitle="Formulary definitions"
        />
      </div>

      {/* Low Stock Banner if any */}
      {lowStock.length > 0 && (
        <div className="alert-box alert-warning" style={{ marginBottom: "20px" }}>
          ⚠️ <strong>Critical Pharmacy Alert:</strong> {lowStock.length} medicine(s) have fallen below reorder levels. Please initiate immediate replenishment.
        </div>
      )}

      {/* Inventory Table */}
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Hospital Stock Inventory ({inventory.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : inventory.length === 0 ? (
            <div className="table-empty">No medicine inventory records found for this facility.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Medicine</th>
                    <th>Batch #</th>
                    <th>Available Quantity</th>
                    <th>Reorder Level</th>
                    <th>Expiry Date</th>
                    <th>Supplier</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {inventory.map((item) => {
                    const isLow = item.availableQuantity <= (item.reorderLevel || 20);
                    return (
                      <tr key={item.id} style={{ backgroundColor: isLow ? "#fffbeb" : undefined }}>
                        <td>
                          <strong>{item.medicineName}</strong>
                        </td>
                        <td>{item.batchNumber}</td>
                        <td>
                          <span style={{ fontSize: "15px", fontWeight: "800", color: isLow ? "var(--high-orange)" : "var(--text-main)" }}>
                            {item.availableQuantity} units
                          </span>
                        </td>
                        <td>{item.reorderLevel || 20}</td>
                        <td>{item.expiryDate || "—"}</td>
                        <td>{item.supplier || "State Supply"}</td>
                        <td>
                          {isLow ? (
                            <span className="status-badge status-amber">LOW STOCK</span>
                          ) : (
                            <span className="status-badge status-green">IN STOCK</span>
                          )}
                        </td>
                        <td>
                          <button
                            className="btn btn-sm btn-outline"
                            onClick={() => {
                              setStockOutForm((prev) => ({ ...prev, inventoryId: String(item.id) }));
                              setStockOutModal(true);
                            }}
                          >
                            Dispense
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Stock In Modal */}
      <Modal
        isOpen={stockInModal}
        onClose={() => setStockInModal(false)}
        title="📥 Stock In Medicine Batch"
      >
        <form onSubmit={handleStockIn}>
          <div className="form-grid">
            <div className="form-group full-width">
              <label className="form-label">Medicine *</label>
              <select
                className="form-select"
                value={stockInForm.medicineId}
                onChange={(e) => setStockInForm({ ...stockInForm, medicineId: e.target.value })}
                required
              >
                <option value="">-- Select Medicine --</option>
                {medicines.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.name} ({m.strength}) - {m.category}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Batch Number *</label>
              <input
                className="form-input"
                placeholder="e.g. BATCH-2026-08"
                value={stockInForm.batchNumber}
                onChange={(e) => setStockInForm({ ...stockInForm, batchNumber: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Quantity (Units) *</label>
              <input
                className="form-input"
                type="number"
                value={stockInForm.quantity}
                onChange={(e) => setStockInForm({ ...stockInForm, quantity: e.target.value })}
                min="1"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Expiry Date *</label>
              <input
                className="form-input"
                type="date"
                value={stockInForm.expiryDate}
                onChange={(e) => setStockInForm({ ...stockInForm, expiryDate: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Unit Cost (₹)</label>
              <input
                className="form-input"
                type="number"
                step="0.01"
                value={stockInForm.unitCost}
                onChange={(e) => setStockInForm({ ...stockInForm, unitCost: e.target.value })}
              />
            </div>

            <div className="form-group full-width">
              <label className="form-label">Supplier / Distributor</label>
              <input
                className="form-input"
                value={stockInForm.supplier}
                onChange={(e) => setStockInForm({ ...stockInForm, supplier: e.target.value })}
              />
            </div>
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end", marginTop: "20px" }}>
            <button type="button" className="btn btn-secondary" onClick={() => setStockInModal(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              ✓ Record Stock In
            </button>
          </div>
        </form>
      </Modal>

      {/* Stock Out Modal */}
      <Modal
        isOpen={stockOutModal}
        onClose={() => setStockOutModal(false)}
        title="📤 Stock Out / Dispense Medicine"
      >
        <form onSubmit={handleStockOut}>
          <div className="form-grid">
            <div className="form-group full-width">
              <label className="form-label">Select Inventory Batch *</label>
              <select
                className="form-select"
                value={stockOutForm.inventoryId}
                onChange={(e) => setStockOutForm({ ...stockOutForm, inventoryId: e.target.value })}
                required
              >
                <option value="">-- Choose Batch --</option>
                {inventory.map((inv) => (
                  <option key={inv.id} value={inv.id}>
                    {inv.medicineName} (Batch: {inv.batchNumber}) - Available: {inv.availableQuantity}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Quantity to Dispense *</label>
              <input
                className="form-input"
                type="number"
                value={stockOutForm.quantity}
                onChange={(e) => setStockOutForm({ ...stockOutForm, quantity: e.target.value })}
                min="1"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Reason *</label>
              <select
                className="form-select"
                value={stockOutForm.reason}
                onChange={(e) => setStockOutForm({ ...stockOutForm, reason: e.target.value })}
                required
              >
                <option value="DISPENSED">Patient Dispensation</option>
                <option value="EXPIRED">Expired Stock Disposal</option>
                <option value="DAMAGED">Damaged / Broken</option>
                <option value="TRANSFER">Inter-Facility Transfer</option>
              </select>
            </div>
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end", marginTop: "20px" }}>
            <button type="button" className="btn btn-secondary" onClick={() => setStockOutModal(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              ✓ Record Stock Out
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default MedicineInventory;
