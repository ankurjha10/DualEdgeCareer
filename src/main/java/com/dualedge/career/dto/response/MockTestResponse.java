package com.dualedge.career.dto.response;

import com.dualedge.career.entity.MockTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MockTestResponse(
        UUID id,
        UUID examId,
        String title,
        String description,
        Integer durationMinutes,
        Integer totalQuestions,
        Integer totalMarks,
        Boolean isPaid,
        BigDecimal price,
        Instant createdAt,
        Instant updatedAt
) {

    public static MockTestResponse from(MockTest mockTest) {
        return new MockTestResponse(
                mockTest.getId(),
                mockTest.getExam() != null ? mockTest.getExam().getId() : null,
                mockTest.getTitle(),
                mockTest.getDescription(),
                mockTest.getDurationMinutes(),
                mockTest.getTotalQuestions(),
                mockTest.getTotalMarks(),
                mockTest.getIsPaid(),
                mockTest.getPrice(),
                mockTest.getCreatedAt(),
                mockTest.getUpdatedAt()
        );
    }
}
