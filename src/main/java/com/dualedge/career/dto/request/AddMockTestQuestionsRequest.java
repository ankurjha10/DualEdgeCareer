package com.dualedge.career.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AddMockTestQuestionsRequest(
        @NotEmpty List<@Valid MockTestQuestionInput> questions
) {
}
