package com.healthcare.healthcare_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.healthcare.healthcare_system.dto.DistrictMonitoringResponse;
import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;
import com.healthcare.healthcare_system.dto.StateHeadDashboardResponse;
import com.healthcare.healthcare_system.service.StateHeadDashboardService;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

import com.healthcare.healthcare_system.dto.FacilityMonitoringResponse;

@RestController
@RequestMapping("/api/state-head/dashboard")
public class StateHeadDashboardController {

    private final StateHeadDashboardService dashboardService;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public StateHeadDashboardController(
            StateHeadDashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    // =========================================================
    // GET STATE HEAD DASHBOARD
    // =========================================================

    @GetMapping
    public ResponseEntity<StateHeadDashboardResponse> getDashboard() {

        return ResponseEntity.ok(
                dashboardService.getDashboard());
    }

    // =========================================================
    // FACILITY-WISE MONITORING
    // =========================================================

    @GetMapping("/facilities")
    public ResponseEntity<List<FacilityMonitoringResponse>> getFacilityMonitoring() {

        return ResponseEntity.ok(
                dashboardService.getFacilityMonitoring());
    }

    // =========================================================
    // FACILITY ALERTS - STATE HEAD
    // =========================================================

    @GetMapping("/alerts")
    public ResponseEntity<List<FacilityMonitoringResponse>> getFacilityAlerts() {

        return ResponseEntity.ok(
                dashboardService.getFacilityAlerts());
    }

    // =========================================================
    // DISTRICT-WISE MONITORING - STATE HEAD
    // =========================================================

    @GetMapping("/districts")
    public ResponseEntity<List<DistrictMonitoringResponse>> getDistrictMonitoring() {

        return ResponseEntity.ok(
                dashboardService.getDistrictMonitoring());
    }

    // =========================================================
    // DISTRICT FACILITY DRILL-DOWN - STATE HEAD
    // =========================================================

    @GetMapping("/districts/{district}/facilities")
    public ResponseEntity<List<FacilityMonitoringResponse>> getFacilitiesByDistrict(
            @PathVariable String district) {

        return ResponseEntity.ok(
                dashboardService.getFacilitiesByDistrict(
                        district));
    }

    // =========================================================
    // SINGLE FACILITY DETAIL - STATE HEAD
    // =========================================================

    @GetMapping("/facilities/{facilityId}")
    public ResponseEntity<FacilityMonitoringResponse> getFacilityDetail(
            @PathVariable Long facilityId) {

        return ResponseEntity.ok(
                dashboardService.getFacilityDetail(
                        facilityId));
    }

    // =========================================================
    // DOCTOR PERFORMANCE BY FACILITY - STATE HEAD
    // =========================================================

    @GetMapping("/facilities/{facilityId}/doctors/performance")
    public ResponseEntity<List<DoctorPerformanceSummaryResponse>> getDoctorPerformanceByFacility(
            @PathVariable Long facilityId) {

        return ResponseEntity.ok(
                dashboardService
                        .getDoctorPerformanceByFacility(
                                facilityId));
    }
}