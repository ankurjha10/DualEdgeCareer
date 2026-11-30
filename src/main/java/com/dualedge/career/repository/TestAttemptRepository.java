package com.dualedge.career.repository;

import com.dualedge.career.entity.TestAttempt;
import com.dualedge.career.entity.enums.TestAttemptStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestAttemptRepository extends JpaRepository<TestAttempt, UUID> {

    List<TestAttempt> findByStudentIdOrderByStartedAtDesc(UUID studentId);

    List<TestAttempt> findByStudentIdAndMockTestIdOrderByAttemptNumberDesc(UUID studentId, UUID mockTestId);

    Optional<TestAttempt> findByStudentIdAndMockTestIdAndStatus(
            UUID studentId,
            UUID mockTestId,
            TestAttemptStatus status
    );
}
