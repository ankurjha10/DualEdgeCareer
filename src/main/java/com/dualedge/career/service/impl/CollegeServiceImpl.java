package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateCollegeRequest;
import com.dualedge.career.dto.request.CreateCourseRequest;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.Course;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.CollegeRepository;
import com.dualedge.career.repository.CourseRepository;
import com.dualedge.career.service.CollegeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CollegeServiceImpl implements CollegeService {

    private final CollegeRepository collegeRepository;
    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public College createCollege(CreateCollegeRequest request) {
        if (request.collegeCode() != null && collegeRepository.existsByCollegeCode(request.collegeCode())) {
            throw new DuplicateResourceException("College code already exists: " + request.collegeCode());
        }

        College college = College.builder()
                .name(request.name())
                .shortName(request.shortName())
                .collegeCode(request.collegeCode())
                .collegeType(request.collegeType())
                .state(request.state())
                .city(request.city())
                .address(request.address())
                .websiteUrl(request.websiteUrl())
                .isActive(true)
                .build();

        return collegeRepository.save(college);
    }

    @Override
    public College getCollegeById(UUID collegeId) {
        return collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found: " + collegeId));
    }

    @Override
    public List<College> getActiveColleges() {
        return collegeRepository.findByIsActiveTrue();
    }

    @Override
    public List<College> getCollegesByLocation(String state, String city) {
        return collegeRepository.findByStateIgnoreCaseAndCityIgnoreCaseAndIsActiveTrue(state, city);
    }

    @Override
    @Transactional
    public Course createCourse(UUID collegeId, CreateCourseRequest request) {
        College college = getCollegeById(collegeId);

        Course course = Course.builder()
                .college(college)
                .courseName(request.courseName())
                .degreeName(request.degreeName())
                .durationYears(request.durationYears())
                .isActive(true)
                .build();

        return courseRepository.save(course);
    }

    @Override
    public Course getCourseById(UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
    }

    @Override
    public List<Course> getCoursesByCollege(UUID collegeId) {
        return courseRepository.findByCollegeIdAndIsActiveTrue(collegeId);
    }
}
