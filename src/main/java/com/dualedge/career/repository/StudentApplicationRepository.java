package com.dualedge.career.repository;

import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.entity.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentApplicationRepository extends JpaRepository<StudentApplication, UUID> {

    List<StudentApplication> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    List<StudentApplication> findByAssignedStaffIdOrderByCreatedAtDesc(UUID assignedStaffId);

    List<StudentApplication> findByStatus(ApplicationStatus status);

    Optional<StudentApplication> findByOrderId(UUID orderId);
}
