package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record QuestionOptionInput(
        @NotBlank String optionText,
        @NotNull Integer optionOrder,
        @NotNull Boolean isCorrect
) {
}
