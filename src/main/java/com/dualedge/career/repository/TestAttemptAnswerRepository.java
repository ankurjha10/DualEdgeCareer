package com.dualedge.career.repository;

import com.dualedge.career.entity.TestAttemptAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestAttemptAnswerRepository extends JpaRepository<TestAttemptAnswer, UUID> {

    List<TestAttemptAnswer> findByTestAttemptId(UUID testAttemptId);

    Optional<TestAttemptAnswer> findByTestAttemptIdAndQuestionId(UUID testAttemptId, UUID questionId);
}
