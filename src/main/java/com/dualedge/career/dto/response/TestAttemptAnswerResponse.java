package com.dualedge.career.dto.response;

import com.dualedge.career.entity.QuestionOption;
import com.dualedge.career.entity.TestAttemptAnswer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record TestAttemptAnswerResponse(
        UUID id,
        UUID testAttemptId,
        UUID questionId,
        UUID selectedOptionId,
        Set<UUID> selectedOptionIds,
        Boolean isCorrect,
        BigDecimal marksObtained,
        Boolean isMarkedForReview,
        Integer timeSpentSeconds,
        Instant answeredAt
) {

    public static TestAttemptAnswerResponse from(TestAttemptAnswer answer) {
        Set<UUID> optionIds = answer.getSelectedOptions() == null
                ? Set.of()
                : answer.getSelectedOptions().stream()
                .map(QuestionOption::getId)
                .collect(Collectors.toSet());

        return new TestAttemptAnswerResponse(
                answer.getId(),
                answer.getTestAttempt() != null ? answer.getTestAttempt().getId() : null,
                answer.getQuestion() != null ? answer.getQuestion().getId() : null,
                answer.getSelectedOption() != null ? answer.getSelectedOption().getId() : null,
                optionIds,
                answer.getIsCorrect(),
                answer.getMarksObtained(),
                answer.getIsMarkedForReview(),
                answer.getTimeSpentSeconds(),
                answer.getAnsweredAt()
        );
    }
}
