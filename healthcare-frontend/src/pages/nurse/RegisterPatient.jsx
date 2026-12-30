import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import patientService from "../../services/patientService";
import facilityService from "../../services/facilityService";
import { useAuth } from "../../context/AuthContext";

export function RegisterPatient() {
  const navigate = useNavigate();
  const { user } = useAuth();

  const [facilities, setFacilities] = useState([]);

  const initialForm = {
    fullName: "",
    dateOfBirth: "",
    gender: "",
    phone: "",
    emergencyContact: "",
    address: "",
    bloodGroup: "",
    medicalHistory: "",
    existingDiseases: "",
    allergies: "",
    diabetes: false,
    hypertension: false,
    asthma: false,
    heartDisease: false,
    facilityId: user?.facilityId ? String(user.facilityId) : "",
  };

  const [form, setForm] = useState(initialForm);
  const [createdPatient, setCreatedPatient] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const loadFacilities = async () => {
      try {
        const data = await facilityService.getAllFacilities();
        setFacilities(data || []);
        if (!form.facilityId && data.length > 0) {
          setForm((prev) => ({ ...prev, facilityId: String(data[0].id) }));
        }
      } catch (err) {
        console.warn("Could not load facilities list", err);
      }
    };
    loadFacilities();
  }, []);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");
    setError("");
    setLoading(true);

    try {
      // Sanitize payload: replace empty strings with null for optional fields
      const payload = {
        fullName: form.fullName.trim(),
        dateOfBirth: form.dateOfBirth,
        gender: form.gender,
        phone: form.phone?.trim() ? form.phone.trim() : null,
        emergencyContact: form.emergencyContact?.trim() ? form.emergencyContact.trim() : null,
        address: form.address?.trim() ? form.address.trim() : null,
        bloodGroup: form.bloodGroup && form.bloodGroup !== "" ? form.bloodGroup : null,
        medicalHistory: form.medicalHistory?.trim() ? form.medicalHistory.trim() : null,
        existingDiseases: form.existingDiseases?.trim() ? form.existingDiseases.trim() : null,
        allergies: form.allergies?.trim() ? form.allergies.trim() : null,
        diabetes: Boolean(form.diabetes),
        hypertension: Boolean(form.hypertension),
        asthma: Boolean(form.asthma),
        heartDisease: Boolean(form.heartDisease),
        facilityId: Number(form.facilityId),
      };

      const response = await patientService.registerPatient(payload);

      setCreatedPatient(response);
      setMessage(`Patient '${response.fullName}' registered successfully with Patient No: ${response.patientNumber}`);

      // Reset form back to initial format for new entries
      setForm({
        ...initialForm,
        facilityId: form.facilityId, // keep current facility selected
      });

      // Scroll smoothly to top to see confirmation card
      window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Failed to register patient. Please check required fields."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-patient-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Register New Patient</h1>
          <p className="page-subtitle">
            Enter patient demographics, chronic condition flags, and medical history
          </p>
        </div>
        <button className="btn btn-secondary" onClick={() => navigate("/nurse/patients")}>
          ← Back to Directory
        </button>
      </div>

      {/* Prominent Success Card for Registered Patient */}
      {createdPatient && (
        <div
          className="card"
          style={{
            marginBottom: "24px",
            border: "2px solid #10b981",
            background: "linear-gradient(135deg, #f0fdf4 0%, #ffffff 100%)",
            boxShadow: "0 4px 14px rgba(16, 185, 129, 0.15)",
          }}
        >
          <div className="card-body" style={{ padding: "20px 24px" }}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", flexWrap: "wrap", gap: "16px" }}>
              <div style={{ display: "flex", gap: "14px", alignItems: "center" }}>
                <div
                  style={{
                    width: "48px",
                    height: "48px",
                    borderRadius: "50%",
                    backgroundColor: "#10b981",
                    color: "#ffffff",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                    fontSize: "24px",
                    fontWeight: "bold",
                  }}
                >
                  ✓
                </div>
                <div>
                  <span style={{ fontSize: "12px", color: "#065f46", fontWeight: "700", textTransform: "uppercase", letterSpacing: "0.5px" }}>
                    Patient Registered Successfully
                  </span>
                  <h2 style={{ fontSize: "20px", fontWeight: "800", color: "var(--text-main)", marginTop: "2px" }}>
                    {createdPatient.fullName}
                  </h2>
                  <div style={{ display: "flex", gap: "10px", marginTop: "4px", flexWrap: "wrap", fontSize: "13px", color: "#374151" }}>
                    <span>Patient No: <strong>{createdPatient.patientNumber}</strong></span>
                    <span>•</span>
                    <span>Gender: <strong>{createdPatient.gender}</strong></span>
                    <span>•</span>
                    <span>DOB: <strong>{createdPatient.dateOfBirth}</strong></span>
                    {createdPatient.phone && (
                      <>
                        <span>•</span>
                        <span>Phone: <strong>{createdPatient.phone}</strong></span>
                      </>
                    )}
                    {createdPatient.bloodGroup && (
                      <>
                        <span>•</span>
                        <span>Blood: <strong>{createdPatient.bloodGroup.replace("_POSITIVE", "+").replace("_NEGATIVE", "-")}</strong></span>
                      </>
                    )}
                  </div>
                </div>
              </div>

              <div style={{ display: "flex", gap: "10px", alignItems: "center" }}>
                <button
                  className="btn btn-primary btn-lg"
                  onClick={() => navigate(`/nurse/triage?patientId=${createdPatient.id}`)}
                >
                  🩺 Start Triage for {createdPatient.fullName} →
                </button>
                <button
                  className="btn btn-outline"
                  onClick={() => navigate(`/nurse/patients/${createdPatient.id}`)}
                >
                  View Profile
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {error && <div className="alert-box alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">👤 Patient Registration Form</h2>
          {createdPatient && (
            <span style={{ fontSize: "13px", color: "var(--text-muted)" }}>
              Form has been reset. You can register another patient below.
            </span>
          )}
        </div>
        <div className="card-body">
          <form onSubmit={handleSubmit}>
            <h3 style={{ fontSize: "14px", fontWeight: "700", color: "var(--primary)", marginBottom: "14px", textTransform: "uppercase" }}>
              Personal Demographics
            </h3>

            <div className="form-grid">
              <div className="form-group">
                <label className="form-label">Full Name *</label>
                <input
                  className="form-input"
                  name="fullName"
                  placeholder="e.g. Ramesh Kumar"
                  value={form.fullName}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Date of Birth *</label>
                <input
                  className="form-input"
                  type="date"
                  name="dateOfBirth"
                  value={form.dateOfBirth}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Gender *</label>
                <select
                  className="form-select"
                  name="gender"
                  value={form.gender}
                  onChange={handleChange}
                  required
                >
                  <option value="">Select Gender</option>
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Phone Number (10 digits) <span style={{ color: "var(--text-muted)", fontSize: "11px", fontWeight: "normal" }}>(Optional)</span></label>
                <input
                  className="form-input"
                  name="phone"
                  placeholder="e.g. 9876543210"
                  value={form.phone}
                  onChange={handleChange}
                  maxLength="10"
                />
              </div>

              <div className="form-group">
                <label className="form-label">Emergency Contact <span style={{ color: "var(--text-muted)", fontSize: "11px", fontWeight: "normal" }}>(Optional)</span></label>
                <input
                  className="form-input"
                  name="emergencyContact"
                  placeholder="e.g. 9876501234"
                  value={form.emergencyContact}
                  onChange={handleChange}
                  maxLength="10"
                />
              </div>

              <div className="form-group">
                <label className="form-label">Blood Group <span style={{ color: "var(--text-muted)", fontSize: "11px", fontWeight: "normal" }}>(Optional)</span></label>
                <select
                  className="form-select"
                  name="bloodGroup"
                  value={form.bloodGroup}
                  onChange={handleChange}
                >
                  <option value="">-- Optional: Not Specified --</option>
                  <option value="A_POSITIVE">A+</option>
                  <option value="A_NEGATIVE">A-</option>
                  <option value="B_POSITIVE">B+</option>
                  <option value="B_NEGATIVE">B-</option>
                  <option value="AB_POSITIVE">AB+</option>
                  <option value="AB_NEGATIVE">AB-</option>
                  <option value="O_POSITIVE">O+</option>
                  <option value="O_NEGATIVE">O-</option>
                </select>
              </div>

              <div className="form-group full-width">
                <label className="form-label">Residential Address <span style={{ color: "var(--text-muted)", fontSize: "11px", fontWeight: "normal" }}>(Optional)</span></label>
                <input
                  className="form-input"
                  name="address"
                  placeholder="House No, Street, Village/Town, District"
                  value={form.address}
                  onChange={handleChange}
                />
              </div>

              <div className="form-group full-width">
                <label className="form-label">Registering Facility *</label>
                <select
                  className="form-select"
                  name="facilityId"
                  value={form.facilityId}
                  onChange={handleChange}
                  required
                >
                  <option value="">Select Healthcare Facility</option>
                  {facilities.map((f) => (
                    <option key={f.id} value={f.id}>
                      {f.name} ({f.type}) - {f.district || f.location}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <hr style={{ margin: "24px 0", borderColor: "var(--border-color)" }} />

            <h3 style={{ fontSize: "14px", fontWeight: "700", color: "var(--primary)", marginBottom: "14px", textTransform: "uppercase" }}>
              Chronic Conditions & Comorbidities (Risk Factors)
            </h3>

            <div className="form-checkbox-grid" style={{ marginBottom: "20px" }}>
              <label className="form-checkbox-label">
                <input
                  type="checkbox"
                  name="diabetes"
                  checked={form.diabetes}
                  onChange={handleChange}
                />
                <span>🩸 Diabetes Mellitus</span>
              </label>

              <label className="form-checkbox-label">
                <input
                  type="checkbox"
                  name="hypertension"
                  checked={form.hypertension}
                  onChange={handleChange}
                />
                <span>💓 Hypertension (High BP)</span>
              </label>

              <label className="form-checkbox-label">
                <input
                  type="checkbox"
                  name="asthma"
                  checked={form.asthma}
                  onChange={handleChange}
                />
                <span>🫁 Asthma / Respiratory</span>
              </label>

              <label className="form-checkbox-label">
                <input
                  type="checkbox"
                  name="heartDisease"
                  checked={form.heartDisease}
                  onChange={handleChange}
                />
                <span>🫀 Heart / Cardiovascular</span>
              </label>
            </div>

            <div className="form-grid">
              <div className="form-group full-width">
                <label className="form-label">Past Medical History <span style={{ color: "var(--text-muted)", fontSize: "11px", fontWeight: "normal" }}>(Optional)</span></label>
                <textarea
                  className="form-textarea"
                  name="medicalHistory"
                  rows="2"
                  placeholder="Previous hospitalizations, surgeries, major illnesses..."
                  value={form.medicalHistory}
                  onChange={handleChange}
                />
              </div>

              <div className="form-group">
                <label className="form-label">Existing Diagnosed Diseases <span style={{ color: "var(--text-muted)", fontSize: "11px", fontWeight: "normal" }}>(Optional)</span></label>
                <input
                  className="form-input"
                  name="existingDiseases"
                  placeholder="e.g. Thyroid, Arthritis"
                  value={form.existingDiseases}
                  onChange={handleChange}
                />
              </div>

              <div className="form-group">
                <label className="form-label">Known Drug/Food Allergies <span style={{ color: "var(--text-muted)", fontSize: "11px", fontWeight: "normal" }}>(Optional)</span></label>
                <input
                  className="form-input"
                  name="allergies"
                  placeholder="e.g. Penicillin, Sulfa drugs"
                  value={form.allergies}
                  onChange={handleChange}
                />
              </div>
            </div>

            <div style={{ marginTop: "24px", display: "flex", gap: "12px" }}>
              <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
                {loading ? "Registering Patient..." : "✓ Register Patient"}
              </button>
              <button
                type="button"
                className="btn btn-secondary btn-lg"
                onClick={() => navigate("/nurse/patients")}
              >
                Cancel
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

export default RegisterPatient;