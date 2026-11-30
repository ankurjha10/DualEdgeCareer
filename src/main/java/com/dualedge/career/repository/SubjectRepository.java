package com.dualedge.career.repository;

import com.dualedge.career.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubjectRepository extends JpaRepository<Subject, UUID> {

    List<Subject> findByExamIdAndIsActiveTrue(UUID examId);
}
