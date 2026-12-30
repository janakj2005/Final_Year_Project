import { useEffect, useState } from "react";
import { useSearchParams, useNavigate, Link } from "react-router-dom";
import api from "../../services/api";
import patientService from "../../services/patientService";
import RiskBadge from "../../components/common/RiskBadge";

export function NewTriage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const patientIdParam = searchParams.get("patientId");

  const [allPatients, setAllPatients] = useState([]);
  const [selectedPatientId, setSelectedPatientId] = useState(patientIdParam || "");
  const [patient, setPatient] = useState(null);
  const [loadingPatient, setLoadingPatient] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const [error, setError] = useState("");
  const [result, setResult] = useState(null);

  const [form, setForm] = useState({
    symptoms: "",
    temperature: "37.0",
    systolicBp: "120",
    diastolicBp: "80",
    heartRate: "75",
    respiratoryRate: "16",
    oxygenSaturation: "98",
    weight: "",
    height: "",
    fever: false,
    cough: false,
    headache: false,
    fatigue: false,
    breathlessness: false,
    chestPain: false,
    vomiting: false,
    diarrhea: false,
    dizziness: false,
    soreThroat: false,
    bodyPain: false,
    notes: "",
  });

  // Load all patients for selector dropdown
  useEffect(() => {
    const loadPatientsList = async () => {
      try {
        const data = await patientService.getAllPatients();
        setAllPatients(data || []);
      } catch (err) {
        console.warn("Failed to load patients list", err);
      }
    };
    loadPatientsList();
  }, []);

  // Fetch patient details when selectedPatientId changes
  useEffect(() => {
    if (!selectedPatientId) {
      setPatient(null);
      return;
    }

    const loadPatient = async () => {
      try {
        setLoadingPatient(true);
        const data = await patientService.getPatientById(selectedPatientId);
        setPatient(data);
        setError("");
      } catch (err) {
        setError("Failed to load selected patient.");
        setPatient(null);
      } finally {
        setLoadingPatient(false);
      }
    };

    loadPatient();
  }, [selectedPatientId]);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!patient) {
      setError("Please select a patient to triage.");
      return;
    }

    setError("");
    setResult(null);
    setSubmitting(true);

    try {
      const payload = {
        patientId: Number(patient.id),
        facilityId: Number(patient.facilityId || patient.facility?.id || 1),
        symptoms: form.symptoms,
        temperature: Number(form.temperature),
        systolicBp: Number(form.systolicBp),
        diastolicBp: Number(form.diastolicBp),
        heartRate: Number(form.heartRate),
        respiratoryRate: Number(form.respiratoryRate),
        oxygenSaturation: Number(form.oxygenSaturation),
        weight: form.weight ? Number(form.weight) : null,
        height: form.height ? Number(form.height) : null,
        fever: form.fever ? 1 : 0,
        cough: form.cough ? 1 : 0,
        headache: form.headache ? 1 : 0,
        fatigue: form.fatigue ? 1 : 0,
        breathlessness: form.breathlessness ? 1 : 0,
        chestPain: form.chestPain ? 1 : 0,
        vomiting: form.vomiting ? 1 : 0,
        diarrhea: form.diarrhea ? 1 : 0,
        dizziness: form.dizziness ? 1 : 0,
        soreThroat: form.soreThroat ? 1 : 0,
        bodyPain: form.bodyPain ? 1 : 0,
        notes: form.notes,
      };

      const response = await api.post("/api/triage", payload);
      setResult(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Failed to create triage visit. Please check input parameters."
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="new-triage-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Patient Triage & ML Risk Assessment</h1>
          <p className="page-subtitle">
            Capture vital signs and symptom profile to generate automated ML severity predictions
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={() => navigate("/nurse/patients")}>
            ← Back to Patients
          </button>
        </div>
      </div>

      {error && <div className="alert-box alert-error">{error}</div>}

      {/* ML Prediction Result Banner */}
      {result && (
        <div className="ml-assessment-banner">
          <div className="ml-banner-header">
            <div>
              <span style={{ fontSize: "12px", letterSpacing: "1px", textTransform: "uppercase", color: "#818cf8", fontWeight: "700" }}>
                🧠 Machine Learning Triage Assessment
              </span>
              <h2 style={{ fontSize: "22px", color: "#fff", marginTop: "4px" }}>
                Visit #{result.visitNumber} Registered Successfully
              </h2>
            </div>
            <div style={{ textAlign: "right" }}>
              <RiskBadge riskLevel={result.predictedRiskLevel} confidence={result.riskConfidence} />
            </div>
          </div>

          <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "12px", margin: "16px 0", color: "#c7d2fe", fontSize: "13px" }}>
            <div>Patient: <strong style={{ color: "#fff" }}>{result.patientName}</strong></div>
            <div>Facility: <strong style={{ color: "#fff" }}>{result.facilityName}</strong></div>
            <div>Status: <strong style={{ color: "#fff" }}>{result.status}</strong></div>
            <div>ML Confidence: <strong style={{ color: "#fff" }}>{result.riskConfidence != null ? `${(result.riskConfidence * 100).toFixed(1)}%` : "N/A"}</strong></div>
          </div>

          <h3 style={{ fontSize: "14px", color: "#93c5fd", marginTop: "12px", textTransform: "uppercase", letterSpacing: "0.5px" }}>
            Top Predicted Conditions
          </h3>
          <div className="ml-predictions-grid">
            {result.prediction1 && (
              <div className="prediction-card">
                <span className="prediction-title">1. {result.prediction1}</span>
                <div className="prediction-prob-bar-bg">
                  <div
                    className="prediction-prob-bar-fill"
                    style={{ width: `${Math.min(100, (result.prediction1Probability || 0) * 100)}%` }}
                  ></div>
                </div>
                <span style={{ fontSize: "11px", color: "#cbd5e1" }}>
                  {result.prediction1Probability != null ? `${(result.prediction1Probability * 100).toFixed(1)}% probability` : ""}
                </span>
              </div>
            )}

            {result.prediction2 && (
              <div className="prediction-card">
                <span className="prediction-title">2. {result.prediction2}</span>
                <div className="prediction-prob-bar-bg">
                  <div
                    className="prediction-prob-bar-fill"
                    style={{ width: `${Math.min(100, (result.prediction2Probability || 0) * 100)}%` }}
                  ></div>
                </div>
                <span style={{ fontSize: "11px", color: "#cbd5e1" }}>
                  {result.prediction2Probability != null ? `${(result.prediction2Probability * 100).toFixed(1)}% probability` : ""}
                </span>
              </div>
            )}

            {result.prediction3 && (
              <div className="prediction-card">
                <span className="prediction-title">3. {result.prediction3}</span>
                <div className="prediction-prob-bar-bg">
                  <div
                    className="prediction-prob-bar-fill"
                    style={{ width: `${Math.min(100, (result.prediction3Probability || 0) * 100)}%` }}
                  ></div>
                </div>
                <span style={{ fontSize: "11px", color: "#cbd5e1" }}>
                  {result.prediction3Probability != null ? `${(result.prediction3Probability * 100).toFixed(1)}% probability` : ""}
                </span>
              </div>
            )}
          </div>

          <div style={{ marginTop: "20px", display: "flex", gap: "12px" }}>
            <button
              className="btn btn-primary"
              onClick={() => navigate("/nurse/priority-queue")}
            >
              View Priority Patient Queue →
            </button>
            <button
              className="btn btn-secondary"
              onClick={() => {
                setResult(null);
                setForm({
                  symptoms: "",
                  temperature: "37.0",
                  systolicBp: "120",
                  diastolicBp: "80",
                  heartRate: "75",
                  respiratoryRate: "16",
                  oxygenSaturation: "98",
                  weight: "",
                  height: "",
                  fever: false,
                  cough: false,
                  headache: false,
                  fatigue: false,
                  breathlessness: false,
                  chestPain: false,
                  vomiting: false,
                  diarrhea: false,
                  dizziness: false,
                  soreThroat: false,
                  bodyPain: false,
                  notes: "",
                });
              }}
            >
              Triage Another Patient
            </button>
          </div>
        </div>
      )}

      {/* Patient Selection Card */}
      <div className="card" style={{ marginBottom: "20px" }}>
        <div className="card-header">
          <h2 className="card-title">1. Select Patient for Triage</h2>
        </div>
        <div className="card-body">
          <div className="form-group">
            <label className="form-label">Select Registered Patient</label>
            <select
              className="form-select"
              value={selectedPatientId}
              onChange={(e) => setSelectedPatientId(e.target.value)}
            >
              <option value="">-- Choose Patient --</option>
              {allPatients.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.fullName} (No: {p.patientNumber}) - {p.gender}, DOB: {p.dateOfBirth}
                </option>
              ))}
            </select>
          </div>

          {loadingPatient && <p style={{ marginTop: "10px" }}>Loading patient...</p>}

          {patient && (
            <div style={{ marginTop: "16px", padding: "14px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--border-color)" }}>
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                <div>
                  <h3 style={{ fontSize: "16px", fontWeight: "700" }}>{patient.fullName}</h3>
                  <p style={{ fontSize: "13px", color: "var(--text-muted)" }}>
                    Patient No: <strong>{patient.patientNumber}</strong> • Gender: {patient.gender} • DOB: {patient.dateOfBirth} • Phone: {patient.phone || "N/A"}
                  </p>
                </div>
                <Link to={`/nurse/patients/${patient.id}`} className="btn btn-sm btn-outline">
                  View Full Profile
                </Link>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Triage Form */}
      {patient && !result && (
        <form onSubmit={handleSubmit}>
          <div className="card">
            <div className="card-header">
              <h2 className="card-title">2. Vital Signs & Measurements</h2>
            </div>
            <div className="card-body">
              <div className="form-grid">
                <div className="form-group">
                  <label className="form-label">Body Temperature (°C) *</label>
                  <input
                    className="form-input"
                    type="number"
                    step="0.1"
                    name="temperature"
                    value={form.temperature}
                    onChange={handleChange}
                    min="30"
                    max="45"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Systolic BP (mmHg) *</label>
                  <input
                    className="form-input"
                    type="number"
                    name="systolicBp"
                    value={form.systolicBp}
                    onChange={handleChange}
                    min="50"
                    max="250"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Diastolic BP (mmHg) *</label>
                  <input
                    className="form-input"
                    type="number"
                    name="diastolicBp"
                    value={form.diastolicBp}
                    onChange={handleChange}
                    min="30"
                    max="150"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Heart Rate (bpm) *</label>
                  <input
                    className="form-input"
                    type="number"
                    name="heartRate"
                    value={form.heartRate}
                    onChange={handleChange}
                    min="30"
                    max="220"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Respiratory Rate (breaths/min) *</label>
                  <input
                    className="form-input"
                    type="number"
                    name="respiratoryRate"
                    value={form.respiratoryRate}
                    onChange={handleChange}
                    min="8"
                    max="60"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Oxygen Saturation SpO2 (%) *</label>
                  <input
                    className="form-input"
                    type="number"
                    step="0.1"
                    name="oxygenSaturation"
                    value={form.oxygenSaturation}
                    onChange={handleChange}
                    min="50"
                    max="100"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Weight (kg)</label>
                  <input
                    className="form-input"
                    type="number"
                    step="0.1"
                    name="weight"
                    placeholder="e.g. 68.5"
                    value={form.weight}
                    onChange={handleChange}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Height (cm)</label>
                  <input
                    className="form-input"
                    type="number"
                    step="0.1"
                    name="height"
                    placeholder="e.g. 172"
                    value={form.height}
                    onChange={handleChange}
                  />
                </div>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h2 className="card-title">3. Symptoms & Clinical Features (for ML Risk Classifier)</h2>
            </div>
            <div className="card-body">
              <div className="form-group full-width" style={{ marginBottom: "16px" }}>
                <label className="form-label">Primary Symptoms Description *</label>
                <textarea
                  className="form-textarea"
                  name="symptoms"
                  rows="3"
                  placeholder="Describe chief complaints, onset, duration, and severity..."
                  value={form.symptoms}
                  onChange={handleChange}
                  required
                />
              </div>

              <label className="form-label" style={{ marginBottom: "10px", display: "block" }}>
                Check All Active Symptoms (ML Features):
              </label>
              <div className="form-checkbox-grid">
                <label className="form-checkbox-label">
                  <input type="checkbox" name="fever" checked={form.fever} onChange={handleChange} />
                  <span>🌡️ Fever</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="cough" checked={form.cough} onChange={handleChange} />
                  <span>🗣️ Cough</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="headache" checked={form.headache} onChange={handleChange} />
                  <span>🤕 Headache</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="fatigue" checked={form.fatigue} onChange={handleChange} />
                  <span>🥱 Fatigue</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="breathlessness" checked={form.breathlessness} onChange={handleChange} />
                  <span>🫁 Breathlessness</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="chestPain" checked={form.chestPain} onChange={handleChange} />
                  <span>💔 Chest Pain</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="vomiting" checked={form.vomiting} onChange={handleChange} />
                  <span>🤢 Vomiting</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="diarrhea" checked={form.diarrhea} onChange={handleChange} />
                  <span>🚽 Diarrhea</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="dizziness" checked={form.dizziness} onChange={handleChange} />
                  <span>😵 Dizziness</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="soreThroat" checked={form.soreThroat} onChange={handleChange} />
                  <span>🧣 Sore Throat</span>
                </label>
                <label className="form-checkbox-label">
                  <input type="checkbox" name="bodyPain" checked={form.bodyPain} onChange={handleChange} />
                  <span>🦴 Body Pain</span>
                </label>
              </div>

              <div className="form-group full-width" style={{ marginTop: "16px" }}>
                <label className="form-label">Nurse Observation / Clinical Notes</label>
                <textarea
                  className="form-textarea"
                  name="notes"
                  rows="2"
                  placeholder="Additional observations or nursing notes..."
                  value={form.notes}
                  onChange={handleChange}
                />
              </div>

              <div style={{ marginTop: "24px" }}>
                <button type="submit" className="btn btn-primary btn-lg" disabled={submitting}>
                  {submitting ? "Analyzing & Submitting Triage..." : "⚡ Run ML Triage & Queue Patient"}
                </button>
              </div>
            </div>
          </div>
        </form>
      )}
    </div>
  );
}

export default NewTriage;