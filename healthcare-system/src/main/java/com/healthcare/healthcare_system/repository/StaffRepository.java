package com.healthcare.healthcare_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.Specialization;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.entity.StaffStatus;
import java.util.List;

public interface StaffRepository extends JpaRepository<Staff, Long> {

        boolean existsByEmployeeCode(String employeeCode);

        java.util.Optional<Staff> findByEmployeeCode(String employeeCode);

        boolean existsByEmail(String email);

        long countByFacilityIdAndSpecializationNot(
                        Long facilityId,
                        Specialization specialization);

        long countByFacilityId(Long facilityId);

        long countByFacilityIdAndStatus(
                        Long facilityId,
                        StaffStatus status);

        List<Staff> findByFacilityIdAndStatus(
                        Long facilityId,
                        StaffStatus status);

}