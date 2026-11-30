package com.dualedge.career.repository;

import com.dualedge.career.entity.ApplicationService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationServiceRepository extends JpaRepository<ApplicationService, UUID> {

    Optional<ApplicationService> findByServiceCode(String serviceCode);

    boolean existsByServiceCode(String serviceCode);

    List<ApplicationService> findByIsActiveTrue();

    List<ApplicationService> findByExamIdAndIsActiveTrue(UUID examId);
}
