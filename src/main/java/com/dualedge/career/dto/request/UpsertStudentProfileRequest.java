package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.Gender;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpsertStudentProfileRequest(
        LocalDate dateOfBirth,
        Gender gender,
        String category,
        String fatherName,
        String motherName,
        @Size(max = 150) String address,
        String city,
        String state,
        Integer pincode
) {
}
