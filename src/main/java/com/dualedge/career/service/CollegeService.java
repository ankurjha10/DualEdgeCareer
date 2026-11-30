package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateCollegeRequest;
import com.dualedge.career.dto.request.CreateCourseRequest;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.Course;

import java.util.List;
import java.util.UUID;

public interface CollegeService {

    College createCollege(CreateCollegeRequest request);

    College getCollegeById(UUID collegeId);

    List<College> getActiveColleges();

    List<College> getCollegesByLocation(String state, String city);

    Course createCourse(UUID collegeId, CreateCourseRequest request);

    Course getCourseById(UUID courseId);

    List<Course> getCoursesByCollege(UUID collegeId);
}
