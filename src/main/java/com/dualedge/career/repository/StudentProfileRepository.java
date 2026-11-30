package com.dualedge.career.repository;

import com.dualedge.career.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {

    Optional<StudentProfile> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    List<StudentProfile> findByConstituencyId(UUID constituencyId);

    List<StudentProfile> findBySchoolId(UUID schoolId);
}
