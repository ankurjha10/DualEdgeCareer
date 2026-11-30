package com.dualedge.career.repository;

import com.dualedge.career.entity.CounsellingCase;
import com.dualedge.career.entity.enums.CounsellingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CounsellingCaseRepository extends JpaRepository<CounsellingCase, UUID> {

    List<CounsellingCase> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    List<CounsellingCase> findByAssignedCounsellorIdOrderByCreatedAtDesc(UUID assignedCounsellorId);

    List<CounsellingCase> findByStatus(CounsellingStatus status);

    Optional<CounsellingCase> findByOrderId(UUID orderId);
}
