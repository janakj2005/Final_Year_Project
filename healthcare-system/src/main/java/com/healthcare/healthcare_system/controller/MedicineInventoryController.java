package com.healthcare.healthcare_system.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.healthcare.healthcare_system.dto.MedicineStockOutRequest;
import com.healthcare.healthcare_system.dto.MedicineInventoryResponse;
import com.healthcare.healthcare_system.dto.MedicineStockInRequest;
import com.healthcare.healthcare_system.service.MedicineInventoryService;
import java.util.List;
import jakarta.validation.Valid;
import com.healthcare.healthcare_system.dto.MedicineInventoryTransactionResponse;
import com.healthcare.healthcare_system.dto.MedicineInventoryDashboardResponse;

@RestController
@RequestMapping("/api/medicine-inventory")
public class MedicineInventoryController {

        private final MedicineInventoryService inventoryService;

        public MedicineInventoryController(
                        MedicineInventoryService inventoryService) {

                this.inventoryService = inventoryService;
        }

        // =========================================================
        // STOCK IN
        // =========================================================

        @PostMapping("/stock-in")
        public ResponseEntity<MedicineInventoryResponse> stockIn(
                        @Valid @RequestBody MedicineStockInRequest request) {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(
                                                inventoryService.stockIn(request));
        }

        // =========================================================
        // GET FACILITY INVENTORY
        // =========================================================

        @GetMapping("/facility/{facilityId}")
        public ResponseEntity<List<MedicineInventoryResponse>> getFacilityInventory(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                inventoryService
                                                .getFacilityInventory(facilityId));
        }

        // =========================================================
        // STOCK OUT
        // =========================================================

        @PostMapping("/stock-out")
        public ResponseEntity<MedicineInventoryResponse> stockOut(
                        @Valid @RequestBody MedicineStockOutRequest request) {

                return ResponseEntity.ok(
                                inventoryService.stockOut(request));
        }

        // =========================================================
        // LOW STOCK MEDICINES
        // =========================================================

        @GetMapping("/facility/{facilityId}/low-stock")
        public ResponseEntity<List<MedicineInventoryResponse>> getLowStockMedicines(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                inventoryService
                                                .getLowStockMedicines(facilityId));
        }

        // =========================================================
        // MEDICINES EXPIRING SOON
        // =========================================================

        @GetMapping("/facility/{facilityId}/expiring-soon")
        public ResponseEntity<List<MedicineInventoryResponse>> getExpiringSoonMedicines(
                        @PathVariable Long facilityId,
                        @RequestParam(defaultValue = "30") Integer days) {

                return ResponseEntity.ok(
                                inventoryService
                                                .getExpiringSoonMedicines(
                                                                facilityId,
                                                                days));
        }

        // =========================================================
        // EXPIRED MEDICINES
        // =========================================================

        @GetMapping("/facility/{facilityId}/expired")
        public ResponseEntity<List<MedicineInventoryResponse>> getExpiredMedicines(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                inventoryService
                                                .getExpiredMedicines(facilityId));
        }

        // =========================================================
        // FACILITY TRANSACTION HISTORY
        // =========================================================

        @GetMapping("/facility/{facilityId}/transactions")
        public ResponseEntity<List<MedicineInventoryTransactionResponse>> getFacilityTransactionHistory(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                inventoryService
                                                .getFacilityTransactionHistory(
                                                                facilityId));
        }

        // =========================================================
        // INVENTORY BATCH TRANSACTION HISTORY
        // =========================================================

        @GetMapping("/{inventoryId}/transactions")
        public ResponseEntity<List<MedicineInventoryTransactionResponse>> getInventoryTransactionHistory(
                        @PathVariable Long inventoryId) {

                return ResponseEntity.ok(
                                inventoryService
                                                .getInventoryTransactionHistory(
                                                                inventoryId));
        }

        // =========================================================
        // MEDICINE INVENTORY DASHBOARD
        // =========================================================

        @GetMapping("/facility/{facilityId}/dashboard")
        public ResponseEntity<MedicineInventoryDashboardResponse> getInventoryDashboard(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                inventoryService
                                                .getInventoryDashboard(facilityId));
        }
}