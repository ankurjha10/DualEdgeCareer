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
        UUID constituencyId,
        String constituencyName,
        UUID schoolId,
        String schoolName,
        String targetExam,
        LocalDate dateOfBirth,
        Gender gender,
        String category,
        String fatherName,
        String fatherPhone,
        String fatherOccupation,
        String motherName,
        String motherPhone,
        String address,
        String city,
        String state,
        Integer pincode,
        Instant createdAt,
        Instant updatedAt
) {

    public static StudentProfileResponse from(StudentProfile p) {
        return new StudentProfileResponse(
                p.getId(),
                p.getUser() != null ? p.getUser().getId() : null,
                p.getUser() != null ? p.getUser().getFullName() : null,
                p.getUser() != null ? p.getUser().getEmail() : null,
                p.getConstituency() != null ? p.getConstituency().getId() : null,
                p.getConstituency() != null ? p.getConstituency().getName() : null,
                p.getSchool() != null ? p.getSchool().getId() : null,
                p.getSchool() != null ? p.getSchool().getName() : null,
                p.getTargetExam(),
                p.getDateOfBirth(),
                p.getGender(),
                p.getCategory(),
                p.getFatherName(),
                p.getFatherPhone(),
                p.getFatherOccupation(),
                p.getMotherName(),
                p.getMotherPhone(),
                p.getAddress(),
                p.getCity(),
                p.getState(),
                p.getPincode(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
