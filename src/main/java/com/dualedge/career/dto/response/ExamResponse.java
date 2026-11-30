package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Exam;

import java.time.Instant;
import java.util.UUID;

public record ExamResponse(
        UUID id,
        String name,
        String code,
        String description,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {

    public static ExamResponse from(Exam exam) {
        return new ExamResponse(
                exam.getId(),
                exam.getName(),
                exam.getCode(),
                exam.getDescription(),
                exam.getIsActive(),
                exam.getCreatedAt(),
                exam.getUpdatedAt()
        );
    }
}
