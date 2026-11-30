package com.dualedge.career.repository;

import com.dualedge.career.entity.MockTestQuestion;
import com.dualedge.career.entity.embeddable.MockTestQuestionId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MockTestQuestionRepository extends JpaRepository<MockTestQuestion, MockTestQuestionId> {

    List<MockTestQuestion> findByMockTestIdOrderByQuestionNumberAsc(UUID mockTestId);

    boolean existsByMockTestIdAndQuestionNumber(UUID mockTestId, Integer questionNumber);
}
