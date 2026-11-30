package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Course;

import java.math.BigDecimal;
import java.util.UUID;

public record CourseResponse(
        UUID id,
        UUID collegeId,
        String courseName,
        String degreeName,
        BigDecimal durationYears,
        Boolean isActive
) {

    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCollege() != null ? course.getCollege().getId() : null,
                course.getCourseName(),
                course.getDegreeName(),
                course.getDurationYears(),
                course.getIsActive()
        );
    }
}
