package com.dualedge.career.dto.response;

import com.dualedge.career.entity.QuestionOption;

import java.util.UUID;

public record QuestionOptionResponse(
        UUID id,
        UUID questionId,
        String optionText,
        Integer optionOrder,
        Boolean isCorrect
) {

    public static QuestionOptionResponse fromAdminView(QuestionOption option) {
        return new QuestionOptionResponse(
                option.getId(),
                option.getQuestion() != null ? option.getQuestion().getId() : null,
                option.getOptionText(),
                option.getOptionOrder(),
                option.getIsCorrect()
        );
    }

    public static QuestionOptionResponse fromStudentView(QuestionOption option) {
        return new QuestionOptionResponse(
                option.getId(),
                option.getQuestion() != null ? option.getQuestion().getId() : null,
                option.getOptionText(),
                option.getOptionOrder(),
                null
        );
    }
}
