package com.dualedge.career.dto.response;

import com.dualedge.career.entity.CollegePreference;

import java.util.UUID;

public record CollegePreferenceResponse(
        UUID id,
        UUID counsellingCaseId,
        UUID collegeId,
        UUID courseId,
        Integer preferenceOrder
) {

    public static CollegePreferenceResponse from(CollegePreference preference) {
        return new CollegePreferenceResponse(
                preference.getId(),
                preference.getCounsellingCase() != null ? preference.getCounsellingCase().getId() : null,
                preference.getCollege() != null ? preference.getCollege().getId() : null,
                preference.getCourse() != null ? preference.getCourse().getId() : null,
                preference.getPreferenceOrder()
        );
    }
}
