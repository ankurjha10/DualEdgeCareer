package com.dualedge.career.service;

import com.dualedge.career.dto.request.SaveAnswerRequest;
import com.dualedge.career.entity.TestAttempt;
import com.dualedge.career.entity.TestAttemptAnswer;

import java.util.List;
import java.util.UUID;

public interface TestAttemptService {

    TestAttempt startAttempt(UUID studentId, UUID mockTestId);

    TestAttemptAnswer saveAnswer(UUID attemptId, UUID studentId, SaveAnswerRequest request);

    TestAttempt submitAttempt(UUID attemptId, UUID studentId, boolean autoSubmitted);

    TestAttempt getAttemptById(UUID attemptId);

    List<TestAttempt> getAttemptsByStudent(UUID studentId);

    List<TestAttemptAnswer> getAttemptAnswers(UUID attemptId);
}
