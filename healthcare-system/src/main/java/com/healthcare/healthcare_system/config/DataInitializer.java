package com.healthcare.healthcare_system.config;

import java.time.LocalDate;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.FacilityStatus;
import com.healthcare.healthcare_system.entity.FacilityType;
import com.healthcare.healthcare_system.entity.Medicine;
import com.healthcare.healthcare_system.entity.MedicineInventory;
import com.healthcare.healthcare_system.entity.Role;
import com.healthcare.healthcare_system.entity.Specialization;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.entity.StaffStatus;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.MedicineInventoryRepository;
import com.healthcare.healthcare_system.repository.MedicineRepository;
import com.healthcare.healthcare_system.repository.StaffRepository;
import com.healthcare.healthcare_system.repository.UserRepository;

@Configuration
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final FacilityRepository facilityRepository;
    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineInventoryRepository inventoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            FacilityRepository facilityRepository,
            StaffRepository staffRepository,
            UserRepository userRepository,
            MedicineRepository medicineRepository,
            MedicineInventoryRepository inventoryRepository,
            PasswordEncoder passwordEncoder) {

        this.facilityRepository = facilityRepository;
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
        this.medicineRepository = medicineRepository;
        this.inventoryRepository = inventoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking and initializing default Healthcare Network data...");

        // 1. Initialize Facilities
        Facility phcFacility = getOrCreateFacility("PHC-001", "Primary Health Centre (PHC Central)", FacilityType.PHC, "Chennai", "Tamil Nadu", true);
        Facility ghFacility = getOrCreateFacility("GH-001", "Chennai Government Hospital (GH)", FacilityType.GOVERNMENT_HOSPITAL, "Chennai", "Tamil Nadu", true);
        Facility velloreGh = getOrCreateFacility("GH-002", "Vellore District General Hospital", FacilityType.GOVERNMENT_HOSPITAL, "Vellore", "Tamil Nadu", true);
        Facility regionalOffice = getOrCreateFacility("REG-001", "Madurai Regional Healthcare Office", FacilityType.REGIONAL_HEALTH_OFFICE, "Madurai", "Tamil Nadu", false);
        Facility stateAuthority = getOrCreateFacility("STA-001", "Tamil Nadu State Health Secretariat", FacilityType.STATE_HEALTH_AUTHORITY, "Chennai", "Tamil Nadu", false);

        // 2. Initialize Staff & Demo Users
        createStaffAndUser("EMP-NURSE-01", "Nurse Priya", "priya@health.gov.in", "9876543210", "Triage & Nursing", Specialization.NONE, phcFacility, "Priya", "Nurse@123", Role.PHC_NURSE);
        createStaffAndUser("EMP-DOC-01", "Dr. Arun Kumar", "arun@health.gov.in", "9876543211", "General Medicine", Specialization.GENERAL_MEDICINE, phcFacility, "arun", "Doctor@123", Role.PHC_DOCTOR);
        createStaffAndUser("EMP-GHDOC-01", "Dr. Vellore Specialist", "velloredoc@health.gov.in", "9876543212", "Emergency & Critical Care", Specialization.CARDIOLOGY, ghFacility, "velloredoctor", "Test@1234", Role.GH_DOCTOR);
        createStaffAndUser("EMP-GHADM-01", "Admin Rajesh", "rajesh@health.gov.in", "9876543213", "Hospital Administration", Specialization.NONE, ghFacility, "rajeshhead", "Rajesh@123", Role.GH_ADMIN);
        createStaffAndUser("EMP-REG-01", "Regional Director Sundar", "regional@health.gov.in", "9876543214", "Regional Directorate", Specialization.NONE, regionalOffice, "regionalhead", "Regional@123", Role.REGIONAL_HEAD);
        createStaffAndUser("EMP-STA-01", "State Health Commissioner Meena", "statehead@health.gov.in", "9876543215", "State Health Secretariat", Specialization.NONE, stateAuthority, "statehead", "StateHead@123", Role.STATE_HEAD);

        // 3. Initialize Medicines & Stock
        Medicine pcm = getOrCreateMedicine("MED-PCM-500", "Paracetamol 500mg", "Paracetamol", "Cipla Ltd", "Analgesic / Antipyretic", "Tablet", "500mg");
        Medicine amox = getOrCreateMedicine("MED-AMX-500", "Amoxicillin 500mg", "Amoxicillin", "Sun Pharma", "Antibiotic", "Capsule", "500mg");
        Medicine cet = getOrCreateMedicine("MED-CET-10", "Cetirizine 10mg", "Cetirizine Hydrochloride", "Dr. Reddy's", "Antihistamine", "Tablet", "10mg");
        Medicine met = getOrCreateMedicine("MED-MET-500", "Metformin 500mg", "Metformin HCl", "Torrent Pharma", "Antidiabetic", "Tablet", "500mg");
        Medicine salb = getOrCreateMedicine("MED-SAL-100", "Salbutamol Inhaler 100mcg", "Salbutamol", "Cipla Ltd", "Bronchodilator", "Inhaler", "100mcg");
        Medicine ns = getOrCreateMedicine("MED-NS-500", "Normal Saline 500ml", "0.9% Sodium Chloride", "Baxter", "IV Fluid", "Infusion", "500ml");

        // 4. Initialize Inventory Batches for PHC and GH
        createInventoryBatchIfMissing(phcFacility, pcm, "PCM-PHC-2026A", 350, 20);
        createInventoryBatchIfMissing(phcFacility, amox, "AMX-PHC-2026A", 200, 15);
        createInventoryBatchIfMissing(phcFacility, cet, "CET-PHC-2026A", 400, 25);
        createInventoryBatchIfMissing(phcFacility, met, "MET-PHC-2026A", 300, 20);
        createInventoryBatchIfMissing(phcFacility, salb, "SAL-PHC-2026A", 100, 10);
        createInventoryBatchIfMissing(phcFacility, ns, "NS-PHC-2026A", 150, 10);

        createInventoryBatchIfMissing(ghFacility, pcm, "PCM-GH-2026A", 1000, 50);
        createInventoryBatchIfMissing(ghFacility, amox, "AMX-GH-2026A", 800, 40);
        createInventoryBatchIfMissing(ghFacility, ns, "NS-GH-2026A", 500, 30);

        log.info("Healthcare Network default data initialization verified successfully.");
    }

    private Facility getOrCreateFacility(String code, String name, FacilityType type, String district, String state, boolean emergency) {
        Optional<Facility> existing = facilityRepository.findByFacilityCode(code);
        if (existing.isPresent()) {
            return existing.get();
        }
        Facility facility = new Facility();
        facility.setFacilityCode(code);
        facility.setFacilityName(name);
        facility.setFacilityType(type);
        facility.setDistrict(district);
        facility.setState(state);
        facility.setAddress(district + ", " + state);
        facility.setEmergencyCapability(emergency);
        facility.setStatus(FacilityStatus.ACTIVE);
        facility.setPhone("044-24567890");
        return facilityRepository.save(facility);
    }

    private void createStaffAndUser(String empCode, String name, String email, String phone, String dept, Specialization spec, Facility facility, String username, String plainPassword, Role role) {
        Staff staff = staffRepository.findByEmployeeCode(empCode).orElseGet(() -> {
            Staff newStaff = new Staff();
            newStaff.setEmployeeCode(empCode);
            newStaff.setFullName(name);
            newStaff.setEmail(email);
            newStaff.setPhone(phone);
            newStaff.setDepartment(dept);
            newStaff.setSpecialization(spec);
            newStaff.setStatus(StaffStatus.ACTIVE);
            newStaff.setFacility(facility);
            return staffRepository.save(newStaff);
        });

        // Check if user account already exists (case-insensitive)
        Optional<User> existingUser = userRepository.findByUsernameIgnoreCase(username);
        if (existingUser.isEmpty()) {
            // Also check by staffId
            if (userRepository.findByStaffId(staff.getId()).isEmpty()) {
                User user = new User();
                user.setUsername(username);
                user.setPassword(passwordEncoder.encode(plainPassword));
                user.setRole(role);
                user.setEnabled(true);
                user.setStaff(staff);
                userRepository.save(user);
                log.info("Created default user account: {} ({})", username, role);
            }
        } else {
            // Ensure password hash matches expected default password
            User user = existingUser.get();
            user.setPassword(passwordEncoder.encode(plainPassword));
            user.setEnabled(true);
            user.setRole(role);
            user.setStaff(staff);
            userRepository.save(user);
        }
    }

    private Medicine getOrCreateMedicine(String code, String name, String generic, String manufacturer, String category, String dosageForm, String strength) {
        Optional<Medicine> existing = medicineRepository.findByMedicineCode(code);
        if (existing.isPresent()) {
            return existing.get();
        }
        Medicine medicine = new Medicine();
        medicine.setMedicineCode(code);
        medicine.setMedicineName(name);
        medicine.setGenericName(generic);
        medicine.setManufacturer(manufacturer);
        medicine.setCategory(category);
        medicine.setDosageForm(dosageForm);
        medicine.setStrength(strength);
        medicine.setActive(true);
        return medicineRepository.save(medicine);
    }

    private void createInventoryBatchIfMissing(Facility facility, Medicine medicine, String batchNumber, int quantity, int minStock) {
        boolean exists = inventoryRepository.existsByFacilityIdAndMedicineIdAndBatchNumber(facility.getId(), medicine.getId(), batchNumber);
        if (!exists) {
            MedicineInventory inv = new MedicineInventory();
            inv.setFacility(facility);
            inv.setMedicine(medicine);
            inv.setBatchNumber(batchNumber);
            inv.setQuantity(quantity);
            inv.setMinimumStockLevel(minStock);
            inv.setManufacturingDate(LocalDate.now().minusMonths(2));
            inv.setExpiryDate(LocalDate.now().plusYears(3));
            inventoryRepository.save(inv);
        }
    }
}
