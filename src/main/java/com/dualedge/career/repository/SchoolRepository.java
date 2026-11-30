package com.dualedge.career.repository;

import com.dualedge.career.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SchoolRepository extends JpaRepository<School, UUID> {

    List<School> findByConstituencyIdAndIsActiveTrue(UUID constituencyId);

    List<School> findByIsActiveTrue();

    Optional<School> findByCode(String code);

    boolean existsByCode(String code);
}
