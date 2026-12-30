package com.healthcare.healthcare_system.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReferralRequest {

    @NotNull(message = "Visit ID is required")
    private Long visitId;

    @NotNull(message = "Destination facility ID is required")
    @JsonAlias({"referredToFacilityId", "destination_facility_id"})
    private Long destinationFacilityId;

    @NotBlank(message = "Referral reason is required")
    @Size(max = 2000)
    @JsonAlias({"reason", "referral_reason"})
    private String referralReason;

    @Size(max = 3000)
    @JsonAlias({"clinicalFindings", "clinical_summary", "clinical_findings"})
    private String clinicalSummary;

    public ReferralRequest() {
    }

    public Long getVisitId() {
        return visitId;
    }

    public void setVisitId(Long visitId) {
        this.visitId = visitId;
    }

    public Long getDestinationFacilityId() {
        return destinationFacilityId;
    }

    public void setDestinationFacilityId(
            Long destinationFacilityId) {

        this.destinationFacilityId =
                destinationFacilityId;
    }

    public String getReferralReason() {
        return referralReason;
    }

    public void setReferralReason(
            String referralReason) {

        this.referralReason = referralReason;
    }

    public String getClinicalSummary() {
        return clinicalSummary;
    }

    public void setClinicalSummary(
            String clinicalSummary) {

        this.clinicalSummary = clinicalSummary;
    }

    // Setters for direct aliases
    @JsonProperty("referredToFacilityId")
    public void setReferredToFacilityId(Long referredToFacilityId) {
        if (this.destinationFacilityId == null) {
            this.destinationFacilityId = referredToFacilityId;
        }
    }

    @JsonProperty("reason")
    public void setReason(String reason) {
        if (this.referralReason == null || this.referralReason.isBlank()) {
            this.referralReason = reason;
        }
    }

    @JsonProperty("clinicalFindings")
    public void setClinicalFindings(String clinicalFindings) {
        if (this.clinicalSummary == null || this.clinicalSummary.isBlank()) {
            this.clinicalSummary = clinicalFindings;
        }
    }
}