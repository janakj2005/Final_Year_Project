package com.healthcare.healthcare_system.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum BloodGroup {

    A_POSITIVE,
    A_NEGATIVE,

    B_POSITIVE,
    B_NEGATIVE,

    AB_POSITIVE,
    AB_NEGATIVE,

    O_POSITIVE,
    O_NEGATIVE,

    UNKNOWN;

    @JsonCreator
    public static BloodGroup fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return BloodGroup.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}