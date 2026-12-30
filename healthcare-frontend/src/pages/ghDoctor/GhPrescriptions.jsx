import { useEffect, useState } from "react";
import inventoryService from "../../services/inventoryService";
import prescriptionService from "../../services/prescriptionService";
import triageService from "../../services/triageService";
import { useAuth } from "../../context/AuthContext";

export function GhPrescriptions() {
  const { user } = useAuth();
  const [activeVisits, setActiveVisits] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [selectedVisitId, setSelectedVisitId] = useState("");
  const [prescriptions, setPrescriptions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const [form, setForm] = useState({
    medicineId: "",
    dosage: "1 tab",
    frequency: "1-0-1",
    duration: "5 days",
    instructions: "After meals",
  });

  useEffect(() => {
    const loadData = async () => {
      try {
        setLoading(true);
        const [visitsData, medsData] = await Promise.all([
          triageService.getAllVisits().catch(() => []),
          inventoryService.getActiveMedicines().catch(() => []),
        ]);
        setActiveVisits(visitsData || []);
        setMedicines(medsData || []);
        if (visitsData && visitsData.length > 0) {
          setSelectedVisitId(String(visitsData[0].id));
        }
      } catch (err) {
        setError("Failed to load clinical visits or medicines.");
      } finally {
        setLoading(false);
      }
    };
    loadData();
  }, []);

  useEffect(() => {
    if (!selectedVisitId) {
      setPrescriptions([]);
      return;
    }
    prescriptionService
      .getVisitPrescriptions(selectedVisitId)
      .then((data) => setPrescriptions(data || []))
      .catch(() => setPrescriptions([]));
  }, [selectedVisitId]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!selectedVisitId || !form.medicineId) {
      setError("Please select visit and medicine.");
      return;
    }

    const durationMatch = form.duration?.match(/\d+/);
    const durationDays = durationMatch ? parseInt(durationMatch[0], 10) : 5;
    const quantityPrescribed = durationDays * 2;

    try {
      setMessage("");
      setError("");
      await prescriptionService.createPrescription({
        visitId: Number(selectedVisitId),
        medicineId: Number(form.medicineId),
        dosage: form.dosage || "1 tab",
        frequency: form.frequency || "1-0-1",
        durationDays: durationDays,
        quantityPrescribed: quantityPrescribed,
        instructions: form.instructions || "After meals",
      });

      setMessage("✓ Prescription order issued successfully!");
      const updated = await prescriptionService.getVisitPrescriptions(selectedVisitId);
      setPrescriptions(updated || []);
      setForm({
        medicineId: "",
        dosage: "1 tab",
        frequency: "1-0-1",
        duration: "5 days",
        instructions: "After meals",
      });
    } catch (err) {
      setError(err.response?.data?.message || "Failed to create prescription order.");
    }
  };

  return (
    <div className="gh-prescriptions-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">📋 Hospital Prescriptions & Orders</h1>
          <p className="page-subtitle">
            Issue and inspect pharmaceutical orders for admitted/consulting patients
          </p>
        </div>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">➕ Prescribe Medication Order</h2>
        </div>
        <div className="card-body">
          <form onSubmit={handleSubmit}>
            <div className="form-grid">
              <div className="form-group">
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
                      {v.visitNumber} - {v.patientName} ({v.status})
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Select Hospital Medicine *</label>
                <select
                  className="form-select"
                  value={form.medicineId}
                  onChange={(e) => setForm({ ...form, medicineId: e.target.value })}
                  required
                >
                  <option value="">-- Choose Medicine from Catalog --</option>
                  {medicines.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.name} ({m.strength}) - {m.category}
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Dosage *</label>
                <input
                  className="form-input"
                  value={form.dosage}
                  onChange={(e) => setForm({ ...form, dosage: e.target.value })}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Frequency *</label>
                <input
                  className="form-input"
                  value={form.frequency}
                  onChange={(e) => setForm({ ...form, frequency: e.target.value })}
                  placeholder="e.g. 1-0-1, QDS"
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Duration *</label>
                <input
                  className="form-input"
                  value={form.duration}
                  onChange={(e) => setForm({ ...form, duration: e.target.value })}
                  placeholder="e.g. 7 days"
                  required
                />
              </div>

              <div className="form-group full-width">
                <label className="form-label">Special Administration Instructions</label>
                <input
                  className="form-input"
                  value={form.instructions}
                  onChange={(e) => setForm({ ...form, instructions: e.target.value })}
                  placeholder="e.g. Take with plenty of water. Monitor blood pressure."
                />
              </div>
            </div>

            <button type="submit" className="btn btn-primary btn-lg" style={{ marginTop: "12px" }}>
              ✓ Issue Prescription
            </button>
          </form>
        </div>
      </div>

      {/* Existing Prescriptions */}
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Active Prescriptions for Selected Visit ({prescriptions.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {prescriptions.length === 0 ? (
            <div className="table-empty">No prescriptions issued for this visit yet.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Medicine</th>
                    <th>Dosage</th>
                    <th>Frequency</th>
                    <th>Duration</th>
                    <th>Instructions</th>
                    <th>Prescribed By</th>
                  </tr>
                </thead>
                <tbody>
                  {prescriptions.map((p) => (
                    <tr key={p.id}>
                      <td><strong>{p.medicineName}</strong></td>
                      <td>{p.dosage}</td>
                      <td>{p.frequency}</td>
                      <td>{p.duration}</td>
                      <td>{p.instructions || "—"}</td>
                      <td>{p.doctorName || "GH Doctor"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default GhPrescriptions;
