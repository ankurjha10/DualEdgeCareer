package com.dualedge.career.service;

import com.dualedge.career.dto.MockTestQuestionInput;
import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.MockTestQuestion;

import java.util.List;
import java.util.UUID;

public interface MockTestService {

    MockTest createMockTest(UUID examId, MockTest mockTest);

    MockTest getMockTestById(UUID mockTestId);

    List<MockTest> getMockTestsByExam(UUID examId);

    List<MockTestQuestion> addQuestionsToMockTest(UUID mockTestId, List<MockTestQuestionInput> questions);

    List<MockTestQuestion> getMockTestQuestions(UUID mockTestId);
}
