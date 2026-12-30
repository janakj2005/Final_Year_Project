package com.healthcare.healthcare_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.healthcare.healthcare_system.dto.RegionalHeadDashboardResponse;
import com.healthcare.healthcare_system.service.RegionalHeadDashboardService;
import com.healthcare.healthcare_system.dto.FacilityMonitoringResponse;
import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;

@RestController
@RequestMapping("/api/regional-head/dashboard")
public class RegionalHeadDashboardController {

    private final RegionalHeadDashboardService dashboardService;

    public RegionalHeadDashboardController(
            RegionalHeadDashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    // =========================================================
    // GET REGIONAL HEAD DASHBOARD
    // =========================================================

    @GetMapping
    public ResponseEntity<RegionalHeadDashboardResponse> getDashboard() {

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
    // FACILITY ALERTS
    // =========================================================

    @GetMapping("/alerts")
    public ResponseEntity<List<FacilityMonitoringResponse>> getFacilityAlerts() {

        return ResponseEntity.ok(
                dashboardService.getFacilityAlerts());
    }

    // =========================================================
    // SINGLE FACILITY DETAIL - REGIONAL HEAD
    // =========================================================

    @GetMapping("/facilities/{facilityId}")
    public ResponseEntity<FacilityMonitoringResponse> getFacilityDetail(
            @PathVariable Long facilityId) {

        return ResponseEntity.ok(
                dashboardService.getFacilityDetail(
                        facilityId));
    }

    // =========================================================
    // DOCTOR PERFORMANCE BY FACILITY - REGIONAL HEAD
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