import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import api from "../../services/api";
import doctorService from "../../services/doctorService";
import triageService from "../../services/triageService";
import referralService from "../../services/referralService";
import prescriptionService from "../../services/prescriptionService";
import inventoryService from "../../services/inventoryService";
import facilityService from "../../services/facilityService";
import { useAuth } from "../../context/AuthContext";
import RiskBadge from "../../components/common/RiskBadge";
import StatusBadge from "../../components/common/StatusBadge";
import Modal from "../../components/common/Modal";

export function DoctorConsultation() {
  const { visitId } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [visit, setVisit] = useState(null);
  const [activeReferral, setActiveReferral] = useState(null);
  const [prescriptions, setPrescriptions] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [facilities, setFacilities] = useState([]);

  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  // Diagnosis Form State
  const [diagnosis, setDiagnosis] = useState("");
  const [doctorNotes, setDoctorNotes] = useState("");
  const [treatmentPlan, setTreatmentPlan] = useState("");
  const [prescriptionNotes, setPrescriptionNotes] = useState("");

  // Prescription Item Builder State
  const [rxForm, setRxForm] = useState({
    medicineId: "",
    dosage: "500mg",
    frequency: "1-0-1",
    duration: "5 days",
    instructions: "After meals",
  });

  // Referral Modal State
  const [referralModalOpen, setReferralModalOpen] = useState(false);
  const [referralForm, setReferralForm] = useState({
    referredToFacilityId: "",
    priority: "HIGH",
    reason: "",
    clinicalFindings: "",
    specialInstructions: "",
  });

  const loadVisitDetails = async () => {
    try {
      setLoading(true);
      setError("");

      const [visitData, rxData, medList, facList, allRefs] = await Promise.all([
        triageService.getVisitById(visitId),
        prescriptionService.getVisitPrescriptions(visitId).catch(() => []),
        inventoryService.getActiveMedicines().catch(() => []),
        facilityService.getAllFacilities().catch(() => []),
        referralService.getAllReferrals().catch(() => []),
      ]);

      setVisit(visitData);
      setPrescriptions(rxData || []);
      setMedicines(medList || []);
      setFacilities(facList || []);

      const matchRef = (allRefs || []).find((r) => Number(r.visitId) === Number(visitId));
      setActiveReferral(matchRef || null);

      // Pre-fill diagnosis if already recorded
      if (visitData) {
        if (visitData.finalDiagnosis) setDiagnosis(visitData.finalDiagnosis);
        if (visitData.doctorNotes) setDoctorNotes(visitData.doctorNotes);
        if (visitData.treatmentPlan) setTreatmentPlan(visitData.treatmentPlan);
        if (visitData.prescription) setPrescriptionNotes(visitData.prescription);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Unable to load patient visit.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadVisitDetails();
  }, [visitId]);

  // Step 1: Accept Patient
  const handleAcceptPatient = async () => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      if (user?.staffId) {
        const res = await doctorService.assignDoctor(visitId, user.staffId);
        setVisit(res);
      }
      const started = await doctorService.startConsultation(visitId);
      setVisit(started);
      setMessage("✓ Consultation started. Please record clinical examination & diagnosis.");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to accept and start consultation.");
    } finally {
      setActionLoading(false);
    }
  };

  // Step 2: Start Consultation
  const handleStartConsultation = async () => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      
      // Auto-assign doctor if needed
      if (!visit?.doctorId && user?.staffId) {
        try {
          await doctorService.assignDoctor(visitId, user.staffId);
        } catch (e) {
          // continue
        }
      }

      const res = await doctorService.startConsultation(visitId);
      setVisit(res);
      setMessage("✓ Consultation started. Please record clinical examination & diagnosis.");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to start consultation.");
    } finally {
      setActionLoading(false);
    }
  };

  // Step 3: Record Diagnosis
  const handleSubmitDiagnosis = async (e) => {
    if (e) e.preventDefault();
    if (!diagnosis.trim()) {
      setError("Final diagnosis is required.");
      return;
    }

    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      const res = await doctorService.diagnosePatient(visitId, {
        finalDiagnosis: diagnosis,
        doctorNotes,
        treatmentPlan,
        prescription: prescriptionNotes,
      });
      setVisit(res);
      setMessage("✓ Diagnosis and clinical recommendations recorded successfully!");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to record diagnosis.");
    } finally {
      setActionLoading(false);
    }
  };

  // Add Prescription Item
  const handleAddPrescriptionItem = async (e) => {
    e.preventDefault();
    if (!rxForm.medicineId) {
      setError("Please select a medicine.");
      return;
    }

    // Parse duration days and calculate prescribed quantity
    const durationMatch = rxForm.duration?.match(/\d+/);
    const durationDays = durationMatch ? parseInt(durationMatch[0], 10) : 5;
    const quantityPrescribed = durationDays * 2; // e.g. twice daily x durationDays

    try {
      setActionLoading(true);
      await prescriptionService.createPrescription({
        visitId: Number(visitId),
        medicineId: Number(rxForm.medicineId),
        dosage: rxForm.dosage || "500mg",
        frequency: rxForm.frequency || "1-0-1",
        durationDays: durationDays,
        quantityPrescribed: quantityPrescribed,
        instructions: rxForm.instructions || "As directed by physician",
      });

      const updatedRx = await prescriptionService.getVisitPrescriptions(visitId);
      setPrescriptions(updatedRx || []);
      setMessage("✓ Prescription item added.");
      setRxForm({
        medicineId: "",
        dosage: "500mg",
        frequency: "1-0-1",
        duration: "5 days",
        instructions: "After meals",
      });
    } catch (err) {
      setError(err.response?.data?.message || "Failed to add prescription item.");
    } finally {
      setActionLoading(false);
    }
  };

  // Create GH Referral
  const handleCreateReferral = async (e) => {
    e.preventDefault();
    if (!referralForm.referredToFacilityId || !referralForm.reason) {
      setError("Please select receiving hospital and provide reason.");
      return;
    }

    try {
      setActionLoading(true);
      
      // If still in consultation, automatically record diagnosis first
      if (visit.status === "IN_CONSULTATION") {
        try {
          const diagRes = await doctorService.diagnosePatient(visitId, {
            finalDiagnosis: diagnosis || referralForm.reason,
            doctorNotes: doctorNotes || "Referred to GH: " + referralForm.reason,
            treatmentPlan: treatmentPlan || "Emergency GH Referral",
            prescription: prescriptionNotes || "See referral note",
          });
          setVisit(diagRes);
        } catch (diagErr) {
          // continue with referral
        }
      }

      await referralService.createReferral({
        visitId: Number(visitId),
        destinationFacilityId: Number(referralForm.referredToFacilityId),
        referredToFacilityId: Number(referralForm.referredToFacilityId),
        referralReason: referralForm.reason,
        reason: referralForm.reason,
        clinicalSummary: referralForm.clinicalFindings || diagnosis || "Patient referred for specialist evaluation and higher-tier management.",
        clinicalFindings: referralForm.clinicalFindings || diagnosis,
        specialInstructions: referralForm.specialInstructions,
        priority: referralForm.priority || "HIGH",
      });

      setReferralModalOpen(false);
      setMessage("✓ Referral to General Hospital created successfully! Ambulance/transport pipeline activated.");
      loadVisitDetails();
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.detail || "Failed to create referral.");
    } finally {
      setActionLoading(false);
    }
  };

  // Step 4: Complete Treatment
  const handleCompleteTreatment = async () => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      const res = await doctorService.completeTreatment(visitId);
      setVisit(res);
      setMessage("✓ Treatment completed successfully! Doctor performance reward points credited.");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to complete treatment.");
    } finally {
      setActionLoading(false);
    }
  };

  // Step 5: Close Visit
  const handleCloseVisit = async () => {
    try {
      setActionLoading(true);
      setMessage("");
      setError("");
      const res = await doctorService.closeVisit(visitId);
      setVisit(res);
      setMessage("✓ Patient visit has been officially closed.");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to close visit.");
    } finally {
      setActionLoading(false);
    }
  };

  if (loading) {
    return (
      <div style={{ display: "flex", justifyContent: "center", padding: "60px" }}>
        <div className="spinner"></div>
      </div>
    );
  }

  if (!visit) {
    return (
      <div>
        <div className="alert-box alert-error">{error || "Patient visit not found."}</div>
        <button className="btn btn-secondary" onClick={() => navigate("/phc-doctor")}>
          ← Back to Queue
        </button>
      </div>
    );
  }

  const ghFacilities = facilities.filter((f) => {
    const typeStr = String(f.type || f.facilityType || "").toUpperCase();
    const nameStr = String(f.name || f.facilityName || "").toUpperCase();
    return typeStr.includes("GH") || typeStr.includes("HOSPITAL") || typeStr.includes("GOVERNMENT") || nameStr.includes("GH") || nameStr.includes("HOSPITAL") || nameStr.includes("GOVERNMENT");
  });

  return (
    <div className="doctor-consultation-page">
      <div className="page-header">
        <div>
          <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
            <h1 className="page-title">Patient Clinical Consultation</h1>
            <StatusBadge status={visit.status} />
          </div>
          <p className="page-subtitle">
            Visit #{visit.visitNumber} • Patient: <strong>{visit.patientName}</strong> ({visit.patientNumber})
          </p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={() => navigate("/phc-doctor")}>
            ← Back to Queue
          </button>
        </div>
      </div>

      {message && <div className="alert-box alert-success">{message}</div>}
      {error && <div className="alert-box alert-error">{error}</div>}

      {/* Live Dispatched Referral Tracker Banner */}
      {activeReferral && (
        <div className="card" style={{ marginBottom: "24px", border: "2px solid #6366f1", background: "linear-gradient(135deg, #f5f3ff 0%, #ede9fe 100%)" }}>
          <div className="card-header" style={{ borderBottom: "1px solid #ddd6fe", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <div>
              <h2 className="card-title" style={{ color: "#4338ca", display: "flex", alignItems: "center", gap: "8px" }}>
                <span>🚑</span> Emergency Referral Dispatched (Live PHC → GH Pipeline)
              </h2>
              <p className="card-subtitle" style={{ color: "#6366f1" }}>
                Referral #{activeReferral.referralNumber} • Destination: <strong>{activeReferral.referredToFacilityName || "Chennai Government Hospital"}</strong>
              </p>
            </div>
            <div style={{ display: "flex", gap: "8px", alignItems: "center" }}>
              <RiskBadge riskLevel={activeReferral.priority} />
              <StatusBadge status={activeReferral.status} />
            </div>
          </div>
          <div className="card-body">
            {/* Real-time 4-Stage Flow Tracker */}
            <div style={{ display: "flex", gap: "10px", alignItems: "center", flexWrap: "wrap", marginBottom: "16px", padding: "12px", background: "#ffffff", borderRadius: "8px" }}>
              <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                <span style={{ fontSize: "12px", padding: "4px 8px", borderRadius: "6px", background: "#dcfce7", color: "#166534", fontWeight: "700" }}>
                  1. PHC Dispatched ✓
                </span>
                <span style={{ color: "#94a3b8" }}>➔</span>
              </div>
              <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                <span style={{ fontSize: "12px", padding: "4px 8px", borderRadius: "6px", background: ["ACCEPTED", "IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "#dcfce7" : "#fef3c7", color: ["ACCEPTED", "IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "#166534" : "#92400e", fontWeight: "700" }}>
                  {["ACCEPTED", "IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "2. GH Accepted ✓" : "2. Awaiting GH Acceptance ⏳"}
                </span>
                <span style={{ color: "#94a3b8" }}>➔</span>
              </div>
              <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                <span style={{ fontSize: "12px", padding: "4px 8px", borderRadius: "6px", background: ["IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "#dbeafe" : "#f1f5f9", color: ["IN_TRANSIT", "ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "#1e40af" : "#94a3b8", fontWeight: "700" }}>
                  {activeReferral.status === "IN_TRANSIT" ? "3. Ambulance In Transit 🚑 (Live)" : ["ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "3. Transit Completed ✓" : "3. Ambulance Transit"}
                </span>
                <span style={{ color: "#94a3b8" }}>➔</span>
              </div>
              <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                <span style={{ fontSize: "12px", padding: "4px 8px", borderRadius: "6px", background: ["ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "#f3e8ff" : "#f1f5f9", color: ["ARRIVED", "COMPLETED"].includes(activeReferral.status) ? "#6b21a8" : "#94a3b8", fontWeight: "700" }}>
                  {activeReferral.status === "ARRIVED" ? "4. Patient Arrived at GH 🏥" : activeReferral.status === "COMPLETED" ? "4. Care Completed at GH ✓" : "4. GH Emergency Admission"}
                </span>
              </div>
            </div>

            <div style={{ fontSize: "13px", color: "#334155", display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(200px, 1fr))", gap: "10px" }}>
              <div><strong>Referral Reason:</strong> {activeReferral.reason || "Emergency Specialist Care"}</div>
              <div><strong>Receiving Facility:</strong> {activeReferral.referredToFacilityName || "General Hospital"}</div>
              {activeReferral.receivingDoctorName && (
                <div><strong>Assigned GH Doctor:</strong> Dr. {activeReferral.receivingDoctorName}</div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Patient & Vitals Summary Card */}
      <div className="card" style={{ marginBottom: "24px" }}>
        <div className="card-header">
          <h2 className="card-title">🩺 Patient Vitals & Triage Data</h2>
          <RiskBadge riskLevel={visit.predictedRiskLevel} confidence={visit.riskConfidence} />
        </div>
        <div className="card-body">
          <div className="vitals-summary-grid">
            <div className="vital-tile">
              <span className="vital-label">Blood Pressure</span>
              <div className="vital-value">
                {visit.systolicBp && visit.diastolicBp ? `${visit.systolicBp}/${visit.diastolicBp}` : "N/A"}
              </div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">SpO2 Oxygen</span>
              <div className="vital-value" style={{ color: visit.oxygenSaturation < 95 ? "var(--critical-red)" : "inherit" }}>
                {visit.oxygenSaturation ? `${visit.oxygenSaturation}%` : "N/A"}
              </div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Heart Rate</span>
              <div className="vital-value">{visit.heartRate ? `${visit.heartRate} bpm` : "N/A"}</div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Temperature</span>
              <div className="vital-value">{visit.temperature ? `${visit.temperature}°C` : "N/A"}</div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Respiratory</span>
              <div className="vital-value">{visit.respiratoryRate ? `${visit.respiratoryRate}/min` : "N/A"}</div>
            </div>
            <div className="vital-tile">
              <span className="vital-label">Weight / Height</span>
              <div className="vital-value" style={{ fontSize: "14px" }}>
                {visit.weight ? `${visit.weight}kg` : "—"} / {visit.height ? `${visit.height}cm` : "—"}
              </div>
            </div>
          </div>

          <div style={{ marginTop: "16px", padding: "14px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--border-color)" }}>
            <strong style={{ fontSize: "13px", color: "#334155" }}>Chief Complaints / Symptoms:</strong>
            <p style={{ marginTop: "4px", fontSize: "14px", color: "var(--text-main)" }}>
              {visit.symptoms || "No symptoms recorded"}
            </p>
          </div>

          {/* ML Predictions summary */}
          {(visit.prediction1 || visit.prediction2) && (
            <div style={{ marginTop: "16px", padding: "14px", background: "#f0fdf4", borderRadius: "8px", border: "1px solid var(--low-border)" }}>
              <strong style={{ fontSize: "13px", color: "#065f46" }}>🧠 Top ML Diagnostic Predictions:</strong>
              <div style={{ display: "flex", gap: "16px", marginTop: "8px", flexWrap: "wrap" }}>
                {visit.prediction1 && (
                  <span style={{ fontSize: "13px", fontWeight: "600" }}>
                    1. {visit.prediction1} {visit.prediction1Probability != null && `(${(visit.prediction1Probability * 100).toFixed(1)}%)`}
                  </span>
                )}
                {visit.prediction2 && (
                  <span style={{ fontSize: "13px", color: "var(--text-muted)" }}>
                    2. {visit.prediction2} {visit.prediction2Probability != null && `(${(visit.prediction2Probability * 100).toFixed(1)}%)`}
                  </span>
                )}
                {visit.prediction3 && (
                  <span style={{ fontSize: "13px", color: "var(--text-muted)" }}>
                    3. {visit.prediction3} {visit.prediction3Probability != null && `(${(visit.prediction3Probability * 100).toFixed(1)}%)`}
                  </span>
                )}
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Clinical Workflow Actions by State */}
      {/* 1. TRIAGE_COMPLETED State -> Accept */}
      {visit.status === "TRIAGE_COMPLETED" && (
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Step 1: Accept Patient into Doctor Queue</h2>
          </div>
          <div className="card-body" style={{ textAlign: "center", padding: "32px" }}>
            <p style={{ color: "var(--text-muted)", marginBottom: "20px", fontSize: "15px" }}>
              Patient triage is completed. Click below to accept and assign this patient to your consultation queue.
            </p>
            <button
              className="btn btn-primary btn-lg"
              onClick={handleAcceptPatient}
              disabled={actionLoading}
            >
              {actionLoading ? "Accepting..." : "✓ Accept Patient for Consultation"}
            </button>
          </div>
        </div>
      )}

      {/* 2. WAITING_FOR_DOCTOR State -> Start Consultation */}
      {visit.status === "WAITING_FOR_DOCTOR" && (
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Step 2: Initiate Clinical Consultation</h2>
          </div>
          <div className="card-body" style={{ textAlign: "center", padding: "32px" }}>
            <p style={{ color: "var(--text-muted)", marginBottom: "20px", fontSize: "15px" }}>
              Patient is waiting in your queue. Click below to start the examination timer.
            </p>
            <button
              className="btn btn-success btn-lg"
              onClick={handleStartConsultation}
              disabled={actionLoading}
            >
              {actionLoading ? "Starting..." : "▶ Start Consultation Now"}
            </button>
          </div>
        </div>
      )}

      {/* 3. IN_CONSULTATION State -> Diagnosis & Prescription */}
      {visit.status === "IN_CONSULTATION" && (
        <>
          <div className="card">
            <div className="card-header">
              <h2 className="card-title">Step 3: Clinical Examination & Diagnosis</h2>
            </div>
            <div className="card-body">
              <form onSubmit={handleSubmitDiagnosis}>
                <div className="form-group full-width" style={{ marginBottom: "16px" }}>
                  <label className="form-label">Final Clinical Diagnosis *</label>
                  <input
                    className="form-input"
                    placeholder="e.g. Acute Viral Bronchitis / Severe Myocardial Ischemia"
                    value={diagnosis}
                    onChange={(e) => setDiagnosis(e.target.value)}
                    required
                  />
                </div>

                <div className="form-grid">
                  <div className="form-group">
                    <label className="form-label">Doctor Clinical Notes</label>
                    <textarea
                      className="form-textarea"
                      rows="3"
                      placeholder="Chest auscultation findings, abdominal palpation, etc."
                      value={doctorNotes}
                      onChange={(e) => setDoctorNotes(e.target.value)}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Treatment Plan</label>
                    <textarea
                      className="form-textarea"
                      rows="3"
                      placeholder="Hydration, bed rest, follow-up in 3 days, avoid strenuous activity..."
                      value={treatmentPlan}
                      onChange={(e) => setTreatmentPlan(e.target.value)}
                    />
                  </div>
                </div>

                <div className="form-group full-width" style={{ marginBottom: "20px" }}>
                  <label className="form-label">Prescription Summary Notes</label>
                  <input
                    className="form-input"
                    placeholder="e.g. Tab Paracetamol 500mg TDS x 3 days, Tab Azithromycin 500mg OD x 5 days"
                    value={prescriptionNotes}
                    onChange={(e) => setPrescriptionNotes(e.target.value)}
                  />
                </div>

                <div style={{ display: "flex", gap: "12px", flexWrap: "wrap" }}>
                  <button type="submit" className="btn btn-primary btn-lg" disabled={actionLoading}>
                    {actionLoading ? "Saving..." : "✓ Submit Diagnosis"}
                  </button>

                  <button
                    type="button"
                    className="btn btn-danger btn-lg"
                    onClick={() => setReferralModalOpen(true)}
                  >
                    🚑 Refer Patient to General Hospital (GH)
                  </button>
                </div>
              </form>
            </div>
          </div>

          {/* Prescription Items Builder */}
          <div className="card">
            <div className="card-header">
              <h2 className="card-title">💊 Add Prescription Items (Pharmacy Order)</h2>
            </div>
            <div className="card-body">
              <form onSubmit={handleAddPrescriptionItem} style={{ marginBottom: "20px" }}>
                <div className="form-grid">
                  <div className="form-group">
                    <label className="form-label">Medicine</label>
                    <select
                      className="form-select"
                      value={rxForm.medicineId}
                      onChange={(e) => setRxForm({ ...rxForm, medicineId: e.target.value })}
                      required
                    >
                      <option value="">-- Choose Medicine --</option>
                      {medicines.map((m) => (
                        <option key={m.id} value={m.id}>
                          {m.name} ({m.strength}) - {m.category}
                        </option>
                      ))}
                    </select>
                  </div>

                  <div className="form-group">
                    <label className="form-label">Dosage</label>
                    <input
                      className="form-input"
                      value={rxForm.dosage}
                      onChange={(e) => setRxForm({ ...rxForm, dosage: e.target.value })}
                      placeholder="e.g. 500mg"
                      required
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Frequency</label>
                    <input
                      className="form-input"
                      value={rxForm.frequency}
                      onChange={(e) => setRxForm({ ...rxForm, frequency: e.target.value })}
                      placeholder="e.g. 1-0-1, TDS"
                      required
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Duration</label>
                    <input
                      className="form-input"
                      value={rxForm.duration}
                      onChange={(e) => setRxForm({ ...rxForm, duration: e.target.value })}
                      placeholder="e.g. 5 days"
                      required
                    />
                  </div>

                  <div className="form-group full-width">
                    <label className="form-label">Special Instructions</label>
                    <input
                      className="form-input"
                      value={rxForm.instructions}
                      onChange={(e) => setRxForm({ ...rxForm, instructions: e.target.value })}
                      placeholder="e.g. Take after food with warm water"
                    />
                  </div>
                </div>

                <button type="submit" className="btn btn-primary" style={{ marginTop: "10px" }} disabled={actionLoading}>
                  ➕ Add Prescription Item to Pharmacy Order
                </button>
              </form>

              {prescriptions.length > 0 ? (
                <div>
                  <h3 style={{ fontSize: "14px", fontWeight: "600", marginBottom: "10px", color: "#1e293b" }}>
                    📋 Prescribed Medications ({prescriptions.length})
                  </h3>
                  <div className="data-table-container">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>Medicine</th>
                          <th>Dosage</th>
                          <th>Frequency</th>
                          <th>Duration</th>
                          <th>Instructions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {prescriptions.map((item) => (
                          <tr key={item.id}>
                            <td><strong>{item.medicineName}</strong></td>
                            <td>{item.dosage}</td>
                            <td>{item.frequency}</td>
                            <td>{item.duration}</td>
                            <td>{item.instructions || "—"}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              ) : (
                <div style={{ padding: "12px", background: "#f8fafc", borderRadius: "6px", color: "#64748b", fontSize: "13px" }}>
                  ℹ️ No medicine items added to the digital pharmacy order yet. Choose a medicine above and click "Add Prescription Item".
                </div>
              )}
            </div>
          </div>
        </>
      )}

      {/* 4. DIAGNOSED State -> Complete Treatment or Refer */}
      {visit.status === "DIAGNOSED" && (
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Step 4: Diagnosis Complete — Ready for Treatment Completion</h2>
          </div>
          <div className="card-body">
            <div style={{ padding: "16px", background: "#f8fafc", borderRadius: "8px", marginBottom: "20px" }}>
              <p><strong>Diagnosis:</strong> {visit.finalDiagnosis}</p>
              <p style={{ marginTop: "4px" }}><strong>Treatment Plan:</strong> {visit.treatmentPlan || "Standard follow-up"}</p>
              <p style={{ marginTop: "4px" }}><strong>Prescription:</strong> {visit.prescription || "None"}</p>
            </div>

            <div style={{ display: "flex", gap: "12px", flexWrap: "wrap" }}>
              <button
                className="btn btn-success btn-lg"
                onClick={handleCompleteTreatment}
                disabled={actionLoading}
              >
                {actionLoading ? "Completing..." : "✓ Complete Treatment"}
              </button>

              <button
                className="btn btn-danger btn-lg"
                onClick={() => setReferralModalOpen(true)}
              >
                🚑 Refer to General Hospital (GH)
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 5. TREATMENT_COMPLETED State -> Close Visit */}
      {visit.status === "TREATMENT_COMPLETED" && (
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Step 5: Treatment Completed — Close Visit</h2>
          </div>
          <div className="card-body" style={{ textAlign: "center", padding: "32px" }}>
            <p style={{ color: "var(--text-muted)", marginBottom: "20px", fontSize: "15px" }}>
              The patient has completed medical consultation and treatment. Click below to close the visit record.
            </p>
            <button
              className="btn btn-primary btn-lg"
              onClick={handleCloseVisit}
              disabled={actionLoading}
            >
              {actionLoading ? "Closing..." : "🔒 Close Patient Visit"}
            </button>
          </div>
        </div>
      )}

      {/* 6. CLOSED State */}
      {visit.status === "CLOSED" && (
        <div className="card">
          <div className="card-body" style={{ textAlign: "center", padding: "32px" }}>
            <div style={{ fontSize: "36px", marginBottom: "10px" }}>✅</div>
            <h2 style={{ fontSize: "18px", fontWeight: "700" }}>Visit Closed Successfully</h2>
            <p style={{ color: "var(--text-muted)", marginTop: "6px" }}>
              All doctor actions, diagnoses, and treatments for this visit are completed and archived.
            </p>
          </div>
        </div>
      )}

      {/* Referral Modal */}
      <Modal
        isOpen={referralModalOpen}
        onClose={() => setReferralModalOpen(false)}
        title="🚑 Create Emergency PHC → GH Referral"
      >
        <form onSubmit={handleCreateReferral}>
          <div className="form-group" style={{ marginBottom: "14px" }}>
            <label className="form-label">Receiving General Hospital (GH) *</label>
            <select
              className="form-select"
              value={referralForm.referredToFacilityId}
              onChange={(e) => setReferralForm({ ...referralForm, referredToFacilityId: e.target.value })}
              required
            >
              <option value="">-- Choose General Hospital --</option>
              {(ghFacilities.length > 0 ? ghFacilities : facilities).map((f) => (
                <option key={f.id} value={f.id}>
                  {f.facilityName || f.name || "General Hospital"} ({f.facilityType || f.type || "GH"}) - {f.district || f.location || f.state || "Tamil Nadu"}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group" style={{ marginBottom: "14px" }}>
            <label className="form-label">Referral Priority *</label>
            <select
              className="form-select"
              value={referralForm.priority}
              onChange={(e) => setReferralForm({ ...referralForm, priority: e.target.value })}
              required
            >
              <option value="CRITICAL">Critical (Immediate Ambulance/Life-Support)</option>
              <option value="HIGH">High Priority (Urgent Advanced Care)</option>
              <option value="MODERATE">Moderate (Specialist Consult Needed)</option>
              <option value="LOW">Low (Routine Transfer)</option>
            </select>
          </div>

          <div className="form-group" style={{ marginBottom: "14px" }}>
            <label className="form-label">Referral Reason *</label>
            <input
              className="form-input"
              placeholder="e.g. Suspected acute coronary syndrome needing catheterization"
              value={referralForm.reason}
              onChange={(e) => setReferralForm({ ...referralForm, reason: e.target.value })}
              required
            />
          </div>

          <div className="form-group" style={{ marginBottom: "14px" }}>
            <label className="form-label">Clinical Findings & Vitals Summary</label>
            <textarea
              className="form-textarea"
              rows="3"
              placeholder="Summary of current vitals, ECG findings, or medications given..."
              value={referralForm.clinicalFindings || diagnosis}
              onChange={(e) => setReferralForm({ ...referralForm, clinicalFindings: e.target.value })}
            />
          </div>

          <div className="form-group" style={{ marginBottom: "20px" }}>
            <label className="form-label">Special Transport / Medical Instructions</label>
            <input
              className="form-input"
              placeholder="e.g. Oxygen support 4L/min during transit"
              value={referralForm.specialInstructions}
              onChange={(e) => setReferralForm({ ...referralForm, specialInstructions: e.target.value })}
            />
          </div>

          <div style={{ display: "flex", gap: "12px", justifyContent: "flex-end" }}>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setReferralModalOpen(false)}
            >
              Cancel
            </button>
            <button type="submit" className="btn btn-danger" disabled={actionLoading}>
              {actionLoading ? "Dispatching Referral..." : "🚑 Dispatch Referral to GH"}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default DoctorConsultation;