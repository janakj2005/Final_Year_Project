package com.healthcare.healthcare_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.GhAdminDashboardResponse;
import com.healthcare.healthcare_system.service.GhAdminDashboardService;
import com.healthcare.healthcare_system.dto.WaitingPatientResponse;
import java.util.List;
import com.healthcare.healthcare_system.dto.ActiveCriticalPatientResponse;
import com.healthcare.healthcare_system.dto.ConsultationPatientResponse;
import com.healthcare.healthcare_system.dto.DailyTreatmentTrendResponse;
import com.healthcare.healthcare_system.dto.DailyVisitTrendResponse;
import com.healthcare.healthcare_system.dto.DailyReferralTrendResponse;
import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;
import com.healthcare.healthcare_system.dto.RecentTreatmentResponse;

@RestController
@RequestMapping("/api/dashboard/gh-admin")
public class GhAdminDashboardController {

        private final GhAdminDashboardService dashboardService;

        public GhAdminDashboardController(
                        GhAdminDashboardService dashboardService) {

                this.dashboardService = dashboardService;
        }

        // =========================================================
        // GET DOCTOR PERFORMANCE SUMMARY
        // =========================================================

        @GetMapping("/facility/{facilityId}/doctor-performance")
        public ResponseEntity<List<DoctorPerformanceSummaryResponse>> getDoctorPerformanceSummary(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getDoctorPerformanceSummary(
                                                                facilityId));
        }

        // =========================================================
        // ACTIVE CRITICAL PATIENTS
        // =========================================================

        @GetMapping("/facility/{facilityId}/critical-patients")
        public ResponseEntity<List<ActiveCriticalPatientResponse>> getActiveCriticalPatients(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getActiveCriticalPatients(
                                                                facilityId));
        }

        // =========================================================
        // RECENT COMPLETED TREATMENTS
        // =========================================================

        @GetMapping("/facility/{facilityId}/recent-treatments")
        public ResponseEntity<List<RecentTreatmentResponse>> getRecentCompletedTreatments(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getRecentCompletedTreatments(
                                                                facilityId));
        }

        // =========================================================
        // PATIENTS CURRENTLY IN CONSULTATION
        // =========================================================

        @GetMapping("/facility/{facilityId}/in-consultation")
        public ResponseEntity<List<ConsultationPatientResponse>> getPatientsInConsultation(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getPatientsInConsultation(
                                                                facilityId));
        }

        // =========================================================
        // GET GH ADMIN DASHBOARD
        // =========================================================

        @GetMapping("/facility/{facilityId}")
        public ResponseEntity<GhAdminDashboardResponse> getDashboard(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService.getDashboard(
                                                facilityId));
        }
        // =========================================================
        // GET LAST 7 DAYS VISIT TREND
        // =========================================================

        @GetMapping("/facility/{facilityId}/visit-trend")
        public ResponseEntity<List<DailyVisitTrendResponse>> getSevenDayVisitTrend(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getSevenDayVisitTrend(
                                                                facilityId));
        }

        // =========================================================
        // GET LAST 7 DAYS COMPLETED TREATMENT TREND
        // =========================================================

        @GetMapping("/facility/{facilityId}/treatment-trend")
        public ResponseEntity<List<DailyTreatmentTrendResponse>> getSevenDayTreatmentTrend(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getSevenDayTreatmentTrend(
                                                                facilityId));
        }

        // =========================================================
        // GET LAST 7 DAYS INCOMING REFERRAL TREND
        // =========================================================

        @GetMapping("/facility/{facilityId}/referral-trend")
        public ResponseEntity<List<DailyReferralTrendResponse>> getSevenDayReferralTrend(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getSevenDayReferralTrend(
                                                                facilityId));
        }

        // =========================================================
        // WAITING PATIENTS
        // =========================================================

        @GetMapping("/facility/{facilityId}/waiting-patients")
        public ResponseEntity<List<WaitingPatientResponse>> getWaitingPatients(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                dashboardService
                                                .getWaitingPatients(
                                                                facilityId));
        }
}