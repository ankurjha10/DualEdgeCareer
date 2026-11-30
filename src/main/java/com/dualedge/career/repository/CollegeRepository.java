package com.dualedge.career.repository;

import com.dualedge.career.entity.College;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CollegeRepository extends JpaRepository<College, UUID> {

    Optional<College> findByCollegeCode(String collegeCode);

    boolean existsByCollegeCode(String collegeCode);

    List<College> findByIsActiveTrue();

    List<College> findByStateIgnoreCaseAndCityIgnoreCaseAndIsActiveTrue(String state, String city);
}
