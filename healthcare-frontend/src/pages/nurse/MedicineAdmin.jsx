import { useState, useEffect } from "react";
import medicineAdminService from "../../services/medicineAdminService";
import prescriptionService from "../../services/prescriptionService";
import inventoryService from "../../services/inventoryService";
import triageService from "../../services/triageService";
import { useAuth } from "../../context/AuthContext";
import StatusBadge from "../../components/common/StatusBadge";

export function MedicineAdmin() {
  const { user } = useAuth();
  const userFacilityId = user?.facilityId ? Number(user.facilityId) : null;

  const [activeVisits, setActiveVisits] = useState([]);
  const [selectedVisitId, setSelectedVisitId] = useState("");
  const [selectedVisit, setSelectedVisit] = useState(null);

  const [prescriptions, setPrescriptions] = useState([]);
  const [selectedRxId, setSelectedRxId] = useState("");
  const [selectedRx, setSelectedRx] = useState(null);

  const [inventoryList, setInventoryList] = useState([]);
  const [selectedInventoryId, setSelectedInventoryId] = useState("");
  const [selectedInventory, setSelectedInventory] = useState(null);

  const [history, setHistory] = useState([]);
  const [quantity, setQuantity] = useState("1");
  const [dosage, setDosage] = useState("500mg");
  const [instructions, setInstructions] = useState("Administered as prescribed");

  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  // 1. Load initial visits (filtered by user facility) and facility inventory
  useEffect(() => {
    const loadInitialData = async () => {
      try {
        setLoading(true);
        const [visitsData, invData] = await Promise.all([
          triageService.getAllVisits().catch(() => []),
          userFacilityId
            ? inventoryService.getFacilityInventory(userFacilityId).catch(() => [])
            : inventoryService.getActiveMedicines().catch(() => []),
        ]);

        // Filter visits to only show visits belonging to the nurse's facility
        const facilityVisits = (visitsData || []).filter((v) => {
          if (!userFacilityId) return true;
          return Number(v.facilityId) === userFacilityId;
        });

        // If no facility visits matched, fallback to all visits so nurse can still select
        setActiveVisits(facilityVisits.length > 0 ? facilityVisits : visitsData || []);
        setInventoryList(invData || []);
      } catch (err) {
        setError("Failed to load clinical visits or pharmacy inventory.");
      } finally {
        setLoading(false);
      }
    };
    loadInitialData();
  }, [userFacilityId]);

  // 2. When selected visit changes
  useEffect(() => {
    if (!selectedVisitId) {
      setSelectedVisit(null);
      setPrescriptions([]);
      setSelectedRxId("");
      setSelectedRx(null);
      setHistory([]);
      return;
    }

    const visit = activeVisits.find((v) => String(v.id) === String(selectedVisitId));
    setSelectedVisit(visit || null);
    setSelectedRxId("");
    setSelectedRx(null);
    setMessage("");
    setError("");

    // Load prescriptions for this visit
    prescriptionService
      .getVisitPrescriptions(selectedVisitId)
      .then((rxList) => {
        setPrescriptions(rxList || []);
        if (rxList && rxList.length > 0) {
          handleSelectPrescription(rxList[0], rxList);
        }
      })
      .catch(() => setPrescriptions([]));

    // Load administration history for this visit
    medicineAdminService
      .getVisitMedicineHistory(selectedVisitId)
      .then((res) => setHistory(res || []))
      .catch(() => setHistory([]));
  }, [selectedVisitId, activeVisits]);

  // 3. When prescription is chosen
  const handleSelectPrescription = (rx, allRxList = prescriptions) => {
    setSelectedRxId(String(rx.id));
    setSelectedRx(rx);
    setDosage(rx.dosage || "500mg");
    setInstructions(rx.instructions || "As prescribed by doctor");
    setQuantity("1");

    // Match inventory batch in facility for this medicine
    const matchingBatches = inventoryList.filter(
      (inv) =>
        inv.medicineId === rx.medicineId ||
        inv.medicineName?.toLowerCase() === rx.medicineName?.toLowerCase()
    );

    if (matchingBatches.length > 0) {
      setSelectedInventoryId(String(matchingBatches[0].id));
      setSelectedInventory(matchingBatches[0]);
    } else if (inventoryList.length > 0) {
      setSelectedInventoryId(String(inventoryList[0].id));
      setSelectedInventory(inventoryList[0]);
    }
  };

  const handleRxChange = (e) => {
    const rxId = e.target.value;
    if (rxId === "DIRECT_ADMIN") {
      setSelectedRxId("");
      setSelectedRx(null);
      return;
    }
    const rx = prescriptions.find((p) => String(p.id) === String(rxId));
    if (rx) {
      handleSelectPrescription(rx);
    } else {
      setSelectedRxId("");
      setSelectedRx(null);
    }
  };

  // 4. When inventory batch changes
  const handleInventoryChange = (e) => {
    const invId = e.target.value;
    setSelectedInventoryId(invId);
    const found = inventoryList.find((i) => String(i.id) === String(invId));
    setSelectedInventory(found || null);
  };

  // 5. Submit Medicine Administration
  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");
    setError("");

    if (!selectedVisitId) {
      setError("Please select a patient visit.");
      return;
    }

    if (!selectedInventoryId) {
      setError("Please select a pharmacy inventory batch.");
      return;
    }

    const qtyNum = parseInt(quantity, 10);
    if (!qtyNum || qtyNum < 1) {
      setError("Quantity must be at least 1 unit.");
      return;
    }

    if (selectedInventory && selectedInventory.availableQuantity < qtyNum) {
      setError(
        `Insufficient stock for batch #${selectedInventory.batchNumber}. Available: ${selectedInventory.availableQuantity}, Requested: ${qtyNum}`
      );
      return;
    }

    try {
      setSubmitting(true);
      const payload = {
        visitId: Number(selectedVisitId),
        inventoryId: Number(selectedInventoryId),
        quantity: qtyNum,
        dosage: dosage || "Standard dose",
        instructions: instructions || "Administered as directed",
        prescriptionItemId: selectedRxId ? Number(selectedRxId) : null,
      };

      const res = await medicineAdminService.administerMedicine(payload);

      setMessage(
        `✓ Medicine successfully administered to ${selectedVisit?.patientName || "Patient"}! (Batch: #${res.batchNumber || selectedInventoryId}, Quantity: ${qtyNum})`
      );

      // Refresh administration history
      const updatedHistory = await medicineAdminService.getVisitMedicineHistory(selectedVisitId);
      setHistory(updatedHistory || []);

      // Refresh facility inventory
      if (userFacilityId) {
        const updatedInv = await inventoryService.getFacilityInventory(userFacilityId);
        setInventoryList(updatedInv || []);
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Failed to record medicine administration."
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="medicine-admin-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">💊 Medicine Administration</h1>
          <p className="page-subtitle">
            Administer prescribed medications or direct clinical doses, verify batch stock, and record patient administration logs
          </p>
        </div>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">📝 Record Patient Dose Administration</h2>
        </div>
        <div className="card-body">
          <form onSubmit={handleSubmit}>
            <div className="form-grid">
              {/* 1. Visit Selector */}
              <div className="form-group full-width">
                <label className="form-label">Select Patient Visit *</label>
                <select
                  className="form-select"
                  value={selectedVisitId}
                  onChange={(e) => setSelectedVisitId(e.target.value)}
                  required
                >
                  <option value="">-- Choose Patient Visit --</option>
                  {activeVisits.map((v) => (
                    <option key={v.id} value={v.id}>
                      {v.visitNumber} — {v.patientName} ({v.status}) — {v.symptoms || "No symptoms recorded"}
                    </option>
                  ))}
                </select>
              </div>

              {/* 2. Doctor Prescription Selector */}
              {selectedVisit && (
                <>
                  <div className="form-group full-width">
                    <label className="form-label">Doctor Prescription / Order</label>
                    <select
                      className="form-select"
                      value={selectedRxId}
                      onChange={handleRxChange}
                    >
                      {prescriptions.length > 0 ? (
                        <>
                          <option value="">-- Direct Nursing Administration (General / Emergency) --</option>
                          {prescriptions.map((p) => (
                            <option key={p.id} value={p.id}>
                              📋 Rx #{p.id}: {p.medicineName} ({p.dosage}) — Freq: {p.frequency}, Dur: {p.durationDays ? `${p.durationDays}d` : p.duration || "5d"} (Qty: {p.quantityPrescribed || "Standard"})
                            </option>
                          ))}
                        </>
                      ) : (
                        <option value="">Direct Nursing Administration (No formal doctor prescriptions on record)</option>
                      )}
                    </select>
                  </div>

                  {/* 3. Pharmacy Stock Batch Selector */}
                  <div className="form-group">
                    <label className="form-label">Pharmacy Inventory Batch *</label>
                    <select
                      className="form-select"
                      value={selectedInventoryId}
                      onChange={handleInventoryChange}
                      required
                    >
                      <option value="">-- Select Available Batch --</option>
                      {inventoryList.map((inv) => (
                        <option key={inv.id} value={inv.id}>
                          {inv.medicineName} (Batch: {inv.batchNumber}) — Available: {inv.availableQuantity || inv.quantity} units, Exp: {inv.expiryDate || "N/A"}
                        </option>
                      ))}
                    </select>
                  </div>

                  {/* 4. Quantity */}
                  <div className="form-group">
                    <label className="form-label">Quantity to Administer *</label>
                    <input
                      className="form-input"
                      type="number"
                      min="1"
                      value={quantity}
                      onChange={(e) => setQuantity(e.target.value)}
                      placeholder="e.g. 1"
                      required
                    />
                  </div>

                  {/* 5. Dosage */}
                  <div className="form-group">
                    <label className="form-label">Administered Dosage</label>
                    <input
                      className="form-input"
                      value={dosage}
                      onChange={(e) => setDosage(e.target.value)}
                      placeholder="e.g. 500mg, 1 tablet, 5ml"
                    />
                  </div>

                  {/* 6. Instructions */}
                  <div className="form-group">
                    <label className="form-label">Nursing Instructions / Remarks</label>
                    <input
                      className="form-input"
                      value={instructions}
                      onChange={(e) => setInstructions(e.target.value)}
                      placeholder="e.g. Given orally after breakfast"
                    />
                  </div>
                </>
              )}
            </div>

            {selectedVisit && (
              <div style={{ marginTop: "20px" }}>
                <button
                  type="submit"
                  className="btn btn-primary btn-lg"
                  disabled={submitting || !selectedInventoryId}
                >
                  {submitting ? "Recording Administration..." : "✓ Confirm & Administer Medicine"}
                </button>
              </div>
            )}
          </form>
        </div>
      </div>

      {/* Administration History for Selected Visit */}
      {selectedVisitId && (
        <div className="card">
          <div className="card-header">
            <div>
              <h2 className="card-title">
                📋 Administration Log for Visit #{selectedVisit?.visitNumber || selectedVisitId} ({history.length})
              </h2>
              <p className="card-subtitle">
                Patient: <strong>{selectedVisit?.patientName}</strong> • Facility: {selectedVisit?.facilityName || "PHC"}
              </p>
            </div>
          </div>
          <div className="card-body" style={{ padding: "0" }}>
            {history.length === 0 ? (
              <div className="table-empty">
                No medications have been administered for this visit yet.
              </div>
            ) : (
              <div className="data-table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Medicine</th>
                      <th>Batch Number</th>
                      <th>Quantity</th>
                      <th>Dosage</th>
                      <th>Administered At</th>
                      <th>Instructions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {history.map((h) => (
                      <tr key={h.administrationId || h.id}>
                        <td>
                          <strong>{h.medicineName || "Prescribed Medicine"}</strong>
                          {h.strength && (
                            <span style={{ fontSize: "11px", color: "var(--text-muted)", marginLeft: "6px" }}>
                              ({h.strength})
                            </span>
                          )}
                        </td>
                        <td>
                          <span className="status-badge status-purple">
                            {h.batchNumber || "BATCH-01"}
                          </span>
                        </td>
                        <td>
                          <strong style={{ color: "var(--primary)" }}>{h.quantity} unit(s)</strong>
                        </td>
                        <td>{h.dosage || "—"}</td>
                        <td style={{ fontSize: "12px", color: "var(--text-muted)" }}>
                          {h.administeredAt ? new Date(h.administeredAt).toLocaleString() : "Just now"}
                        </td>
                        <td style={{ maxWidth: "250px" }}>{h.instructions || "—"}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export default MedicineAdmin;
