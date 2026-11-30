package com.dualedge.career.repository;

import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.enums.AdmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AdmissionRepository extends JpaRepository<Admission, UUID> {

    List<Admission> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    List<Admission> findByCollegeIdOrderByCreatedAtDesc(UUID collegeId);

    List<Admission> findByAssignedStaffId(UUID assignedStaffId);

    List<Admission> findByStatus(AdmissionStatus status);
}
