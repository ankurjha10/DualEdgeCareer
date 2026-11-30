package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.Gender;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpsertStudentProfileRequest(
        UUID constituencyId,
        UUID schoolId,
        String targetExam,
        LocalDate dateOfBirth,
        Gender gender,
        String category,
        String fatherName,
        String fatherPhone,
        String fatherOccupation,
        String motherName,
        String motherPhone,
        @Size(max = 150) String address,
        String city,
        String state,
        Integer pincode
) {
}
