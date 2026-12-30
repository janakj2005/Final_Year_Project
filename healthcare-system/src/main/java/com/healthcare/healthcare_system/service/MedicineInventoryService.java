package com.healthcare.healthcare_system.service;

import java.time.LocalDate;
import java.util.List;
import com.healthcare.healthcare_system.dto.MedicineInventoryDashboardResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.healthcare.healthcare_system.dto.MedicineStockOutRequest;
import com.healthcare.healthcare_system.dto.MedicineInventoryResponse;
import com.healthcare.healthcare_system.dto.MedicineStockInRequest;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.Medicine;
import com.healthcare.healthcare_system.entity.MedicineInventory;
import com.healthcare.healthcare_system.exception.DuplicateResourceException;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.MedicineInventoryRepository;
import com.healthcare.healthcare_system.repository.MedicineRepository;
import com.healthcare.healthcare_system.repository.MedicineInventoryTransactionRepository;
import com.healthcare.healthcare_system.entity.MedicineInventoryTransaction;
import com.healthcare.healthcare_system.entity.InventoryTransactionType;
import com.healthcare.healthcare_system.dto.MedicineInventoryTransactionResponse;

@Service
public class MedicineInventoryService {

        private final MedicineInventoryRepository inventoryRepository;
        private final MedicineRepository medicineRepository;
        private final FacilityRepository facilityRepository;
        private final MedicineInventoryTransactionRepository transactionRepository;
        private final FacilityAccessService facilityAccessService;

        public MedicineInventoryService(
                        MedicineInventoryRepository inventoryRepository,
                        MedicineRepository medicineRepository,
                        FacilityRepository facilityRepository,
                        MedicineInventoryTransactionRepository transactionRepository,
                        FacilityAccessService facilityAccessService) {

                this.inventoryRepository = inventoryRepository;
                this.medicineRepository = medicineRepository;
                this.facilityRepository = facilityRepository;
                this.transactionRepository = transactionRepository;
                this.facilityAccessService = facilityAccessService;
        }

        // =========================================================
        // STOCK IN
        // =========================================================

        @Transactional
        public MedicineInventoryResponse stockIn(
                        MedicineStockInRequest request) {

                facilityAccessService.validateFacilityAccess(
                                request.getFacilityId());

                Facility facility = facilityRepository
                                .findById(request.getFacilityId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + request.getFacilityId()));

                Medicine medicine = medicineRepository
                                .findById(request.getMedicineId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Medicine not found with id: "
                                                                + request.getMedicineId()));

                String batchNumber = request.getBatchNumber().trim();

                // -----------------------------------------------------
                // DUPLICATE BATCH CHECK
                // -----------------------------------------------------

                if (inventoryRepository
                                .existsByFacilityIdAndMedicineIdAndBatchNumber(
                                                facility.getId(),
                                                medicine.getId(),
                                                batchNumber)) {

                        throw new DuplicateResourceException(
                                        "Medicine batch already exists at this facility: "
                                                        + batchNumber);
                }

                // -----------------------------------------------------
                // DATE VALIDATION
                // -----------------------------------------------------

                if (request.getExpiryDate()
                                .isBefore(LocalDate.now())) {

                        throw new IllegalArgumentException(
                                        "Cannot add an already expired medicine batch");
                }

                if (request.getManufacturingDate() != null
                                && request.getManufacturingDate()
                                                .isAfter(request.getExpiryDate())) {

                        throw new IllegalArgumentException(
                                        "Manufacturing date cannot be after expiry date");
                }

                // -----------------------------------------------------
                // CREATE INVENTORY
                // -----------------------------------------------------

                MedicineInventory inventory = new MedicineInventory();

                inventory.setFacility(facility);
                inventory.setMedicine(medicine);

                inventory.setBatchNumber(batchNumber);

                inventory.setManufacturingDate(
                                request.getManufacturingDate());

                inventory.setExpiryDate(
                                request.getExpiryDate());

                inventory.setQuantity(
                                request.getQuantity());

                inventory.setMinimumStockLevel(
                                request.getMinimumStockLevel());

                MedicineInventory saved = inventoryRepository.save(inventory);

                // =====================================================
                // RECORD STOCK-IN TRANSACTION
                // =====================================================

                MedicineInventoryTransaction transaction = new MedicineInventoryTransaction();

                transaction.setInventory(saved);

                transaction.setTransactionType(
                                InventoryTransactionType.STOCK_IN);

                transaction.setQuantity(
                                request.getQuantity());

                transaction.setQuantityBefore(0);

                transaction.setQuantityAfter(
                                saved.getQuantity());

                transaction.setRemarks(
                                "Initial stock added for batch "
                                                + saved.getBatchNumber());

                transactionRepository.save(transaction);

                return mapToResponse(saved);
        }

        // =========================================================
        // MAP ENTITY -> RESPONSE
        // =========================================================

        private MedicineInventoryResponse mapToResponse(
                        MedicineInventory inventory) {

                MedicineInventoryResponse response = new MedicineInventoryResponse();

                response.setInventoryId(
                                inventory.getId());

                response.setFacilityId(
                                inventory.getFacility().getId());

                response.setFacilityName(
                                inventory.getFacility().getFacilityName());

                response.setMedicineId(
                                inventory.getMedicine().getId());

                response.setMedicineCode(
                                inventory.getMedicine().getMedicineCode());

                response.setMedicineName(
                                inventory.getMedicine().getMedicineName());

                response.setStrength(
                                inventory.getMedicine().getStrength());

                response.setDosageForm(
                                inventory.getMedicine().getDosageForm());

                response.setBatchNumber(
                                inventory.getBatchNumber());

                response.setManufacturingDate(
                                inventory.getManufacturingDate());

                response.setExpiryDate(
                                inventory.getExpiryDate());

                response.setQuantity(
                                inventory.getQuantity());

                response.setMinimumStockLevel(
                                inventory.getMinimumStockLevel());

                response.setLowStock(
                                inventory.getQuantity() <= inventory.getMinimumStockLevel());

                response.setExpired(
                                inventory.getExpiryDate()
                                                .isBefore(LocalDate.now()));

                response.setCreatedAt(
                                inventory.getCreatedAt());

                response.setUpdatedAt(
                                inventory.getUpdatedAt());

                return response;
        }

        // =========================================================
        // GET FACILITY INVENTORY
        // =========================================================

        public List<MedicineInventoryResponse> getFacilityInventory(Long facilityId) {

                facilityAccessService.validateFacilityAccess(facilityId);

                // Validate facility
                facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                return inventoryRepository
                                .findByFacilityIdOrderByExpiryDateAsc(
                                                facilityId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }
        // =========================================================
        // STOCK OUT
        // =========================================================

        @Transactional
        public MedicineInventoryResponse stockOut(
                        MedicineStockOutRequest request) {

                MedicineInventory inventory = inventoryRepository
                                .findById(request.getInventoryId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Inventory not found with id: "
                                                                + request.getInventoryId()));

                // -----------------------------------------------------
                // FACILITY ACCESS CHECK
                // -----------------------------------------------------

                facilityAccessService.validateFacilityAccess(
                                inventory.getFacility().getId());

                // -----------------------------------------------------
                // EXPIRED MEDICINE CHECK
                // -----------------------------------------------------

                if (inventory.getExpiryDate()
                                .isBefore(LocalDate.now())) {

                        throw new IllegalStateException(
                                        "Cannot dispense medicine from an expired batch");
                }

                // -----------------------------------------------------
                // STOCK AVAILABILITY CHECK
                // -----------------------------------------------------

                if (inventory.getQuantity() < request.getQuantity()) {

                        throw new IllegalStateException(
                                        "Insufficient medicine stock. Available: "
                                                        + inventory.getQuantity()
                                                        + ", requested: "
                                                        + request.getQuantity());
                }

                // Save quantity before stock-out
                int quantityBefore = inventory.getQuantity();

                int remainingQuantity = quantityBefore
                                - request.getQuantity();

                inventory.setQuantity(
                                remainingQuantity);

                MedicineInventory saved = inventoryRepository.save(inventory);

                // =====================================================
                // RECORD STOCK-OUT TRANSACTION
                // =====================================================

                MedicineInventoryTransaction transaction = new MedicineInventoryTransaction();

                transaction.setInventory(saved);

                transaction.setTransactionType(
                                InventoryTransactionType.STOCK_OUT);

                transaction.setQuantity(
                                request.getQuantity());

                transaction.setQuantityBefore(
                                quantityBefore);

                transaction.setQuantityAfter(
                                remainingQuantity);

                transaction.setRemarks(
                                "Medicine stock issued from batch "
                                                + saved.getBatchNumber());

                transactionRepository.save(transaction);

                return mapToResponse(saved);
        }

        // =========================================================
        // LOW STOCK MEDICINES
        // =========================================================

        public List<MedicineInventoryResponse> getLowStockMedicines(Long facilityId) {

                facilityAccessService.validateFacilityAccess(facilityId);

                // Validate facility
                facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                return inventoryRepository
                                .findLowStockByFacilityId(facilityId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // MEDICINES EXPIRING SOON
        // =========================================================

        public List<MedicineInventoryResponse> getExpiringSoonMedicines(
                        Long facilityId,
                        Integer days) {

                facilityAccessService.validateFacilityAccess(facilityId);

                // Validate facility
                facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                if (days == null || days <= 0) {
                        throw new IllegalArgumentException(
                                        "Days must be greater than 0");
                }

                LocalDate today = LocalDate.now();

                LocalDate endDate = today.plusDays(days);

                return inventoryRepository
                                .findByFacilityIdAndExpiryDateBetweenOrderByExpiryDateAsc(
                                                facilityId,
                                                today,
                                                endDate)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // EXPIRED MEDICINES
        // =========================================================

        public List<MedicineInventoryResponse> getExpiredMedicines(Long facilityId) {

                facilityAccessService.validateFacilityAccess(facilityId);

                // Validate facility
                facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                return inventoryRepository
                                .findByFacilityIdAndExpiryDateBeforeOrderByExpiryDateAsc(
                                                facilityId,
                                                LocalDate.now())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // FACILITY TRANSACTION HISTORY
        // =========================================================

        public List<MedicineInventoryTransactionResponse> getFacilityTransactionHistory(Long facilityId) {

                facilityAccessService.validateFacilityAccess(facilityId);

                // Validate facility
                facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                return transactionRepository
                                .findByInventoryFacilityIdOrderByCreatedAtDesc(
                                                facilityId)
                                .stream()
                                .map(this::mapTransactionToResponse)
                                .toList();
        }

        // =========================================================
        // INVENTORY BATCH TRANSACTION HISTORY
        // =========================================================

        public List<MedicineInventoryTransactionResponse> getInventoryTransactionHistory(Long inventoryId) {

                MedicineInventory inventory = inventoryRepository
                                .findById(inventoryId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Inventory not found with id: "
                                                                + inventoryId));

                // -----------------------------------------------------
                // FACILITY ACCESS CHECK
                // -----------------------------------------------------

                facilityAccessService.validateFacilityAccess(
                                inventory.getFacility().getId());

                return transactionRepository
                                .findByInventoryIdOrderByCreatedAtDesc(
                                                inventoryId)
                                .stream()
                                .map(this::mapTransactionToResponse)
                                .toList();
        }

        // =========================================================
        // MAP TRANSACTION -> RESPONSE
        // =========================================================

        private MedicineInventoryTransactionResponse mapTransactionToResponse(
                        MedicineInventoryTransaction transaction) {

                MedicineInventory inventory = transaction.getInventory();

                MedicineInventoryTransactionResponse response = new MedicineInventoryTransactionResponse();

                response.setTransactionId(
                                transaction.getId());

                response.setInventoryId(
                                inventory.getId());

                response.setFacilityId(
                                inventory.getFacility().getId());

                response.setFacilityName(
                                inventory.getFacility().getFacilityName());

                response.setMedicineId(
                                inventory.getMedicine().getId());

                response.setMedicineCode(
                                inventory.getMedicine().getMedicineCode());

                response.setMedicineName(
                                inventory.getMedicine().getMedicineName());

                response.setBatchNumber(
                                inventory.getBatchNumber());

                response.setTransactionType(
                                transaction.getTransactionType());

                response.setQuantity(
                                transaction.getQuantity());

                response.setQuantityBefore(
                                transaction.getQuantityBefore());

                response.setQuantityAfter(
                                transaction.getQuantityAfter());

                response.setRemarks(
                                transaction.getRemarks());

                response.setCreatedAt(
                                transaction.getCreatedAt());

                return response;
        }

        // =========================================================
        // MEDICINE INVENTORY DASHBOARD
        // =========================================================

        public MedicineInventoryDashboardResponse getInventoryDashboard(Long facilityId) {

                facilityAccessService.validateFacilityAccess(facilityId);

                Facility facility = facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                List<MedicineInventory> inventories = inventoryRepository
                                .findByFacilityIdOrderByExpiryDateAsc(
                                                facilityId);

                LocalDate today = LocalDate.now();

                LocalDate expiryAlertDate = today.plusDays(30);

                long totalBatches = inventories.size();

                long totalMedicineTypes = inventories.stream()
                                .map(inventory -> inventory.getMedicine().getId())
                                .distinct()
                                .count();

                long lowStockBatches = inventories.stream()
                                .filter(inventory -> inventory.getQuantity() <= inventory
                                                .getMinimumStockLevel())
                                .count();

                long expiredBatches = inventories.stream()
                                .filter(inventory -> inventory.getExpiryDate()
                                                .isBefore(today))
                                .count();

                long expiringSoonBatches = inventories.stream()
                                .filter(inventory -> !inventory.getExpiryDate()
                                                .isBefore(today))
                                .filter(inventory -> !inventory.getExpiryDate()
                                                .isAfter(expiryAlertDate))
                                .count();

                long totalStockQuantity = inventories.stream()
                                .mapToLong(inventory -> inventory.getQuantity())
                                .sum();

                MedicineInventoryDashboardResponse response = new MedicineInventoryDashboardResponse();

                response.setFacilityId(
                                facility.getId());

                response.setFacilityName(
                                facility.getFacilityName());

                response.setTotalBatches(
                                totalBatches);

                response.setTotalMedicineTypes(
                                totalMedicineTypes);

                response.setLowStockBatches(
                                lowStockBatches);

                response.setExpiredBatches(
                                expiredBatches);

                response.setExpiringSoonBatches(
                                expiringSoonBatches);

                response.setTotalStockQuantity(
                                totalStockQuantity);

                return response;
        }

        // =========================================================
        // GET LOGGED-IN STAFF FACILITY ID
        // =========================================================

        // private Long getLoggedInFacilityId() {

        // String username = SecurityContextHolder
        // .getContext()
        // .getAuthentication()
        // .getName();

        // User currentUser = userRepository
        // .findByUsername(username)
        // .orElseThrow(() -> new ResourceNotFoundException(
        // "Logged-in user not found"));

        // if (currentUser.getStaff() == null
        // || currentUser.getStaff().getFacility() == null) {

        // throw new IllegalStateException(
        // "Logged-in user is not linked "
        // + "to a valid facility");
        // }

        // return currentUser
        // .getStaff()
        // .getFacility()
        // .getId();
        // }

        // // =========================================================
        // // GET LOGGED-IN USER ROLE
        // // =========================================================

        // private Role getLoggedInRole() {

        // String username = SecurityContextHolder
        // .getContext()
        // .getAuthentication()
        // .getName();

        // User currentUser = userRepository
        // .findByUsername(username)
        // .orElseThrow(() -> new ResourceNotFoundException(
        // "Logged-in user not found"));

        // return currentUser.getRole();
        // }

        // =========================================================
        // VALIDATE FACILITY ACCESS
        // =========================================================

}