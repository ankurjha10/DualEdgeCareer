package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateMockTestRequest;
import com.dualedge.career.dto.request.MockTestQuestionInput;
import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.MockTestQuestion;

import java.util.List;
import java.util.UUID;

public interface MockTestService {

    MockTest createMockTest(CreateMockTestRequest request);

    MockTest getMockTestById(UUID mockTestId);

    List<MockTest> getMockTestsByExam(UUID examId);

    List<MockTestQuestion> addQuestionsToMockTest(UUID mockTestId, List<MockTestQuestionInput> questions);

    List<MockTestQuestion> getMockTestQuestions(UUID mockTestId);
}
