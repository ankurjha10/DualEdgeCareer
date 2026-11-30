package com.dualedge.career.repository;

import com.dualedge.career.entity.StaffConstituency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StaffConstituencyRepository extends JpaRepository<StaffConstituency, UUID> {

    List<StaffConstituency> findByStaffId(UUID staffId);

    List<StaffConstituency> findByConstituencyId(UUID constituencyId);

    Optional<StaffConstituency> findByStaffIdAndConstituencyId(UUID staffId, UUID constituencyId);

    boolean existsByStaffIdAndConstituencyId(UUID staffId, UUID constituencyId);
}
