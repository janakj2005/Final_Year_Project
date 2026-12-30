package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.DoctorPerformanceResponse;
import com.healthcare.healthcare_system.service.DoctorPerformanceService;

import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;

@RestController
@RequestMapping("/api/doctor-performance")
public class DoctorPerformanceController {

        private final DoctorPerformanceService doctorPerformanceService;

        public DoctorPerformanceController(
                        DoctorPerformanceService doctorPerformanceService) {

                this.doctorPerformanceService = doctorPerformanceService;
        }

        // =========================================================
        // GET DOCTOR LEADERBOARD
        // =========================================================

        @GetMapping("/leaderboard")
        public ResponseEntity<List<DoctorPerformanceSummaryResponse>> getDoctorLeaderboard() {

                return ResponseEntity.ok(
                                doctorPerformanceService
                                                .getDoctorLeaderboard());
        }

        // =========================================================
        // GET FACILITY-WISE DOCTOR LEADERBOARD
        // =========================================================

        @GetMapping("/leaderboard/facility/{facilityId}")
        public ResponseEntity<List<DoctorPerformanceSummaryResponse>> getDoctorLeaderboardByFacility(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                doctorPerformanceService
                                                .getDoctorLeaderboardByFacility(
                                                                facilityId));
        }

        // =========================================================
        // GET DOCTOR PERFORMANCE SUMMARY
        // =========================================================

        @GetMapping("/doctor/{doctorId}/summary")
        public ResponseEntity<DoctorPerformanceSummaryResponse> getDoctorPerformanceSummary(
                        @PathVariable Long doctorId) {

                return ResponseEntity.ok(
                                doctorPerformanceService
                                                .getDoctorPerformanceSummary(
                                                                doctorId));
        }

        // =========================================================
        // GET DOCTOR PERFORMANCE HISTORY
        // =========================================================

        @GetMapping("/doctor/{doctorId}")
        public ResponseEntity<List<DoctorPerformanceResponse>> getDoctorPerformance(
                        @PathVariable Long doctorId) {

                return ResponseEntity.ok(
                                doctorPerformanceService
                                                .getDoctorPerformance(doctorId));
        }
}