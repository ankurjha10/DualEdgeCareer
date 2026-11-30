package com.dualedge.career.repository;

import com.dualedge.career.entity.CollegePreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CollegePreferenceRepository extends JpaRepository<CollegePreference, UUID> {

    List<CollegePreference> findByCounsellingCaseIdOrderByPreferenceOrderAsc(UUID counsellingCaseId);

    boolean existsByCounsellingCaseIdAndPreferenceOrder(UUID counsellingCaseId, Integer preferenceOrder);

    boolean existsByCounsellingCaseIdAndCollegeIdAndCourseId(
            UUID counsellingCaseId,
            UUID collegeId,
            UUID courseId
    );
}
