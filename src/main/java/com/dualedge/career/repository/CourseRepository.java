package com.dualedge.career.repository;

import com.dualedge.career.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {

    List<Course> findByCollegeIdAndIsActiveTrue(UUID collegeId);
}
