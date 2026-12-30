package com.healthcare.healthcare_system.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.healthcare.healthcare_system.entity.Referral;
import com.healthcare.healthcare_system.entity.ReferralStatus;

public interface ReferralRepository
    extends JpaRepository<Referral, Long> {

  Optional<Referral> findByReferralNumber(
      String referralNumber);

  List<Referral> findByPatientIdOrderByReferredAtDesc(
      Long patientId);

  List<Referral> findByDestinationFacilityIdAndStatusOrderByReferredAtAsc(
      Long facilityId,
      ReferralStatus status);

  boolean existsByVisitIdAndStatus(
      Long visitId,
      ReferralStatus status);

  long countByDestinationFacilityIdAndStatus(
      Long facilityId,
      ReferralStatus status);

  long countByDestinationFacilityIdAndStatusIn(
      Long facilityId,
      List<ReferralStatus> statuses);

  // =========================================================
  // COUNT TODAY'S INCOMING REFERRALS
  // =========================================================

  @Query("""
      SELECT COUNT(r)
      FROM Referral r
      WHERE r.destinationFacility.id = :facilityId
        AND r.referredAt >= :startOfDay
        AND r.referredAt < :startOfNextDay
      """)
  long countTodayIncomingReferrals(
      Long facilityId,
      LocalDateTime startOfDay,
      LocalDateTime startOfNextDay);

  @Query("""
      SELECT COUNT(r)
      FROM Referral r
      WHERE r.destinationFacility.id = :facilityId
        AND r.referredAt >= :startTime
        AND r.referredAt < :endTime
      """)
  long countIncomingReferralsByFacilityAndDateRange(
      Long facilityId,
      LocalDateTime startTime,
      LocalDateTime endTime);

  // =========================================================
  // REFERRALS INVOLVING A FACILITY
  // =========================================================

  @Query("""
      SELECT r
      FROM Referral r
      WHERE r.sourceFacility.id = :facilityId
         OR r.destinationFacility.id = :facilityId
         OR (r.referringDoctor IS NOT NULL AND r.referringDoctor.id = :staffId)
         OR (r.sourceFacility.state IS NOT NULL AND LOWER(r.sourceFacility.state) = LOWER(:state))
      ORDER BY r.referredAt DESC
      """)
  List<Referral> findAccessibleReferralsForDoctor(
      Long facilityId,
      Long staffId,
      String state);

  @Query("""
      SELECT r
      FROM Referral r
      WHERE r.sourceFacility.id = :facilityId
         OR r.destinationFacility.id = :facilityId
      ORDER BY r.referredAt DESC
      """)
  List<Referral> findAccessibleReferralsByFacility(
      Long facilityId);

  // =========================================================
  // PATIENT REFERRALS - FACILITY LEVEL
  // =========================================================

  @Query("""
      SELECT r
      FROM Referral r
      WHERE r.patient.id = :patientId
        AND (
              r.sourceFacility.id = :facilityId
              OR r.destinationFacility.id = :facilityId
            )
      ORDER BY r.referredAt DESC
      """)
  List<Referral> findPatientReferralsByFacility(
      Long patientId,
      Long facilityId);

  // =========================================================
  // REFERRALS - DISTRICT LEVEL
  // =========================================================

  @Query("""
      SELECT r
      FROM Referral r
      WHERE LOWER(r.sourceFacility.district) = LOWER(:district)
         OR LOWER(r.destinationFacility.district) = LOWER(:district)
      ORDER BY r.referredAt DESC
      """)
  List<Referral> findAccessibleReferralsByDistrict(
      String district);

  // =========================================================
  // PATIENT REFERRALS - DISTRICT LEVEL
  // =========================================================

  @Query("""
      SELECT r
      FROM Referral r
      WHERE r.patient.id = :patientId
        AND (
              LOWER(r.sourceFacility.district) = LOWER(:district)
              OR LOWER(r.destinationFacility.district) = LOWER(:district)
            )
      ORDER BY r.referredAt DESC
      """)
  List<Referral> findPatientReferralsByDistrict(
      Long patientId,
      String district);
}