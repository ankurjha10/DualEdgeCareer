package com.dualedge.career.dto.response;

import com.dualedge.career.entity.MockTestQuestion;

import java.util.UUID;

public record MockTestQuestionResponse(
        UUID mockTestId,
        UUID questionId,
        Integer questionNumber,
        String sectionName
) {

    public static MockTestQuestionResponse from(MockTestQuestion mapping) {
        return new MockTestQuestionResponse(
                mapping.getMockTest() != null ? mapping.getMockTest().getId() : null,
                mapping.getQuestion() != null ? mapping.getQuestion().getId() : null,
                mapping.getQuestionNumber(),
                mapping.getSectionName()
        );
    }
}
