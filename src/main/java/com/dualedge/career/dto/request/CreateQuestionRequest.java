package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.DifficultyLevel;
import com.dualedge.career.entity.enums.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateQuestionRequest(
        @NotNull UUID subjectId,
        @NotBlank String text,
        @NotNull QuestionType questionType,
        @NotNull DifficultyLevel difficultyLevel,
        @NotNull BigDecimal marks,
        BigDecimal negativeMarks,
        String explanation,
        @NotEmpty @Valid List<QuestionOptionInput> options
) {
}
