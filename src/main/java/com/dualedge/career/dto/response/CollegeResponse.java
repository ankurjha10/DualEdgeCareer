package com.dualedge.career.dto.response;

import com.dualedge.career.entity.College;
import com.dualedge.career.entity.enums.CollegeType;

import java.util.UUID;

public record CollegeResponse(
        UUID id,
        String name,
        String shortName,
        String collegeCode,
        CollegeType collegeType,
        String state,
        String city,
        String address,
        String websiteUrl,
        Boolean isActive
) {

    public static CollegeResponse from(College college) {
        return new CollegeResponse(
                college.getId(),
                college.getName(),
                college.getShortName(),
                college.getCollegeCode(),
                college.getCollegeType(),
                college.getState(),
                college.getCity(),
                college.getAddress(),
                college.getWebsiteUrl(),
                college.getIsActive()
        );
    }
}
