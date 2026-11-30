package com.dualedge.career.repository;

import com.dualedge.career.entity.CounsellingService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CounsellingServiceRepository extends JpaRepository<CounsellingService, UUID> {

    Optional<CounsellingService> findByServiceCode(String serviceCode);

    boolean existsByServiceCode(String serviceCode);

    List<CounsellingService> findByIsActiveTrue();
}
