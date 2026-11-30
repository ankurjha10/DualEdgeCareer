package com.dualedge.career.dto.response;

import com.dualedge.career.entity.TestAttempt;
import com.dualedge.career.entity.enums.TestAttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TestAttemptResponse(
        UUID id,
        UUID studentId,
        UUID mockTestId,
        Integer attemptNumber,
        Instant startedAt,
        Instant expiresAt,
        Instant submittedAt,
        TestAttemptStatus status,
        BigDecimal score,
        Integer correctAnswers,
        Integer wrongAnswers,
        Integer unansweredQuestions
) {

    public static TestAttemptResponse from(TestAttempt attempt) {
        return new TestAttemptResponse(
                attempt.getId(),
                attempt.getStudent() != null ? attempt.getStudent().getId() : null,
                attempt.getMockTest() != null ? attempt.getMockTest().getId() : null,
                attempt.getAttemptNumber(),
                attempt.getStartedAt(),
                attempt.getExpiresAt(),
                attempt.getSubmittedAt(),
                attempt.getStatus(),
                attempt.getScore(),
                attempt.getCorrectAnswers(),
                attempt.getWrongAnswers(),
                attempt.getUnansweredQuestions()
        );
    }
}
