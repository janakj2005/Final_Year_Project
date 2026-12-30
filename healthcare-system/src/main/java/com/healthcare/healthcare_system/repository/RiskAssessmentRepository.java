package com.healthcare.healthcare_system.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.RiskAssessment;

public interface RiskAssessmentRepository
        extends JpaRepository<RiskAssessment, Long> {

    Optional<RiskAssessment> findByVisitId(Long visitId);

    boolean existsByVisitId(Long visitId);
}