package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.CollegeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCollegeRequest(
        @NotBlank String name,
        String shortName,
        String collegeCode,
        @NotNull CollegeType collegeType,
        @NotBlank String state,
        @NotBlank String city,
        String address,
        String websiteUrl
) {
}
