package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Subject;

import java.time.Instant;
import java.util.UUID;

public record SubjectResponse(
        UUID id,
        UUID examId,
        String name,
        String description,
        Boolean isActive,
        Instant createdAt
) {

    public static SubjectResponse from(Subject subject) {
        return new SubjectResponse(
                subject.getId(),
                subject.getExam() != null ? subject.getExam().getId() : null,
                subject.getName(),
                subject.getDescription(),
                subject.getIsActive(),
                subject.getCreatedAt()
        );
    }
}
