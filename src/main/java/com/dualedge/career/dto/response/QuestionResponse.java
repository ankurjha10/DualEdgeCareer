package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Question;
import com.dualedge.career.entity.enums.DifficultyLevel;
import com.dualedge.career.entity.enums.QuestionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record QuestionResponse(
        UUID id,
        UUID subjectId,
        String text,
        QuestionType questionType,
        DifficultyLevel difficultyLevel,
        BigDecimal marks,
        BigDecimal negativeMarks,
        String explanation,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {

    public static QuestionResponse from(Question question) {
        return new QuestionResponse(
                question.getId(),
                question.getSubject() != null ? question.getSubject().getId() : null,
                question.getText(),
                question.getQuestionType(),
                question.getDifficultyLevel(),
                question.getMarks(),
                question.getNegativeMarks(),
                question.getExplanation(),
                question.getIsActive(),
                question.getCreatedAt(),
                question.getUpdatedAt()
        );
    }
}
