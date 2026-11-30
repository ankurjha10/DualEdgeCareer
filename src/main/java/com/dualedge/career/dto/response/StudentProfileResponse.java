package com.dualedge.career.dto.response;

import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.enums.Gender;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StudentProfileResponse(
        UUID id,
        UUID userId,
        String fullName,
        String email,
        LocalDate dateOfBirth,
        Gender gender,
        String category,
        String fatherName,
        String motherName,
        String address,
        String city,
        String state,
        Integer pincode,
        Instant createdAt,
        Instant updatedAt
) {

    public static StudentProfileResponse from(StudentProfile profile) {
        return new StudentProfileResponse(
                profile.getId(),
                profile.getUser() != null ? profile.getUser().getId() : null,
                profile.getUser() != null ? profile.getUser().getFullName() : null,
                profile.getUser() != null ? profile.getUser().getEmail() : null,
                profile.getDateOfBirth(),
                profile.getGender(),
                profile.getCategory(),
                profile.getFatherName(),
                profile.getMotherName(),
                profile.getAddress(),
                profile.getCity(),
                profile.getState(),
                profile.getPincode(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
