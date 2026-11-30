package com.dualedge.career.repository;

import com.dualedge.career.entity.Question;
import com.dualedge.career.entity.enums.DifficultyLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface QuestionRepository extends JpaRepository<Question, UUID> {

    List<Question> findBySubjectIdAndIsActiveTrue(UUID subjectId);

    List<Question> findBySubjectIdAndDifficultyLevelAndIsActiveTrue(
            UUID subjectId,
            DifficultyLevel difficultyLevel
    );
}
