import { useEffect, useState } from "react";
import inventoryService from "../../services/inventoryService";
import Modal from "../../components/common/Modal";

export function MedicineCatalog() {
  const [medicines, setMedicines] = useState([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState({
    code: "",
    name: "",
    genericName: "",
    category: "ANALGESIC",
    type: "TABLET",
    strength: "500mg",
    manufacturer: "Tamil Nadu Medical Services",
    description: "",
  });

  const loadMedicines = async () => {
    try {
      setLoading(true);
      const data = await inventoryService.getActiveMedicines();
      setMedicines(data || []);
      setError("");
    } catch (err) {
      setError("Failed to load medicine catalog.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadMedicines();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      setMessage("");
      setError("");
      await inventoryService.createMedicine(form);
      setMessage(`✓ Medicine '${form.name}' added to master formulary catalog.`);
      setModalOpen(false);
      setForm({
        code: "",
        name: "",
        genericName: "",
        category: "ANALGESIC",
        type: "TABLET",
        strength: "500mg",
        manufacturer: "Tamil Nadu Medical Services",
        description: "",
      });
      loadMedicines();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to create medicine.");
    }
  };

  const filtered = medicines.filter((m) => {
    const term = `${m.name || ""} ${m.genericName || ""} ${m.code || ""} ${m.category || ""}`.toLowerCase();
    return term.includes(search.toLowerCase());
  });

  return (
    <div className="medicine-catalog-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">💊 Master Medicines Formulary Catalog</h1>
          <p className="page-subtitle">
            Central repository of approved pharmaceuticals, generics, and dosages
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-primary" onClick={() => setModalOpen(true)}>
            ➕ Register New Medicine
          </button>
        </div>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card" style={{ marginBottom: "20px" }}>
        <div className="card-body" style={{ padding: "16px 20px" }}>
          <input
            className="form-input"
            type="text"
            placeholder="Search catalog by brand name, generic name, or code..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Approved Medicines ({filtered.length})</h2>
        </div>
        <div className="card-body" style={{ padding: "0" }}>
          {loading ? (
            <div style={{ display: "flex", justifyContent: "center", padding: "40px" }}>
              <div className="spinner"></div>
            </div>
          ) : filtered.length === 0 ? (
            <div className="table-empty">No medicines found in catalog.</div>
          ) : (
            <div className="data-table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Code</th>
                    <th>Brand Name</th>
                    <th>Generic Name</th>
                    <th>Category</th>
                    <th>Type</th>
                    <th>Strength</th>
                    <th>Manufacturer</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map((m) => (
                    <tr key={m.id}>
                      <td style={{ fontWeight: "700" }}>{m.code || `MED-${m.id}`}</td>
                      <td>
                        <strong>{m.name}</strong>
                      </td>
                      <td>{m.genericName || "—"}</td>
                      <td>
                        <span className="status-badge status-purple">{m.category}</span>
                      </td>
                      <td>
                        <span className="status-badge status-blue">{m.type}</span>
                      </td>
                      <td>{m.strength}</td>
                      <td>{m.manufacturer || "TN Health Mission"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Register Medicine Modal */}
      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title="➕ Register New Medicine in Catalog"
      >
        <form onSubmit={handleCreate}>
          <div className="form-grid">
            <div className="form-group">
              <label className="form-label">Medicine Code *</label>
              <input
                className="form-input"
                placeholder="e.g. MED-PCM-500"
                value={form.code}
                onChange={(e) => setForm({ ...form, code: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Brand Name *</label>
              <input
                className="form-input"
                placeholder="e.g. Paracetamol"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Generic Name</label>
              <input
                className="form-input"
                placeholder="e.g. Acetaminophen"
                value={form.genericName}
                onChange={(e) => setForm({ ...form, genericName: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Therapeutic Category</label>
              <select
                className="form-select"
                value={form.category}
                onChange={(e) => setForm({ ...form, category: e.target.value })}
              >
                <option value="ANALGESIC">Analgesic / Antipyretic</option>
                <option value="ANTIBIOTIC">Antibiotic</option>
                <option value="ANTIHYPERTENSIVE">Antihypertensive</option>
                <option value="ANTIDIABETIC">Antidiabetic</option>
                <option value="ANTIHISTAMINE">Antihistamine</option>
                <option value="BRONCHODILATOR">Bronchodilator</option>
                <option value="CARDIOVASCULAR">Cardiovascular</option>
                <option value="VITAMINS_MINERALS">Vitamins & Supplements</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Formulation Type</label>
              <select
                className="form-select"
                value={form.type}
                onChange={(e) => setForm({ ...form, type: e.target.value })}
              >
                <option value="TABLET">Tablet</option>
                <option value="CAPSULE">Capsule</option>
                <option value="SYRUP">Syrup</option>
                <option value="INJECTION">Injection</option>
                <option value="OINTMENT">Ointment / Cream</option>
                <option value="INHALER">Inhaler</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Dosage Strength *</label>
              <input
                className="form-input"
                placeholder="e.g. 500mg, 10mg/ml"
                value={form.strength}
                onChange={(e) => setForm({ ...form, strength: e.target.value })}
                required
              />
            </div>

            <div className="form-group full-width">
              <label className="form-label">Manufacturer</label>
              <input
                className="form-input"
                placeholder="e.g. Tamil Nadu Medical Services Corporation"
                value={form.manufacturer}
                onChange={(e) => setForm({ ...form, manufacturer: e.target.value })}
              />
            </div>
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end", marginTop: "20px" }}>
            <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              ✓ Save Medicine
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default MedicineCatalog;
