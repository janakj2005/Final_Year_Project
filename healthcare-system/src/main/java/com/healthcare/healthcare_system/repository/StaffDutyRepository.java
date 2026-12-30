package com.healthcare.healthcare_system.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.DutyStatus;
import com.healthcare.healthcare_system.entity.StaffDuty;

public interface StaffDutyRepository
                extends JpaRepository<StaffDuty, Long> {

        List<StaffDuty> findByFacilityIdAndDutyDateOrderByShiftStartAsc(
                        Long facilityId,
                        LocalDate dutyDate);

        List<StaffDuty> findByStaffIdOrderByDutyDateDescShiftStartDesc(
                        Long staffId);

        List<StaffDuty> findByFacilityIdAndStatusOrderByDutyDateAscShiftStartAsc(
                        Long facilityId,
                        DutyStatus status);

        boolean existsByStaffIdAndDutyDateAndStatus(
                        Long staffId,
                        LocalDate dutyDate,
                        DutyStatus status);

        boolean existsByStaffIdAndDutyDateAndStatusNot(
                        Long staffId,
                        LocalDate dutyDate,
                        DutyStatus status);

        long countByFacilityIdAndDutyDateAndStatus(
                        Long facilityId,
                        LocalDate dutyDate,
                        DutyStatus status);

        long countByFacilityIdAndStatus(
                        Long facilityId,
                        DutyStatus status);
}