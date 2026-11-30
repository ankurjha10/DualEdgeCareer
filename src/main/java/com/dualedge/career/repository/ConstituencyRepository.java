package com.dualedge.career.repository;

import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.enums.ConstituencyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConstituencyRepository extends JpaRepository<Constituency, UUID> {

    Optional<Constituency> findByCode(String code);

    boolean existsByCode(String code);

    List<Constituency> findByIsActiveTrue();

    List<Constituency> findByConstituencyTypeAndIsActiveTrue(ConstituencyType constituencyType);
}
