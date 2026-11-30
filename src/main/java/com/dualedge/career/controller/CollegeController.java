package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateCollegeRequest;
import com.dualedge.career.dto.request.CreateCourseRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.CollegeResponse;
import com.dualedge.career.dto.response.CourseResponse;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.Course;
import com.dualedge.career.service.CollegeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/colleges")
@RequiredArgsConstructor
public class CollegeController {

    private final CollegeService collegeService;

    @PostMapping
    public ResponseEntity<ApiResponse<CollegeResponse>> createCollege(
            @Valid @RequestBody CreateCollegeRequest request
    ) {
        College college = collegeService.createCollege(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("College created successfully", CollegeResponse.from(college)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CollegeResponse>> getCollegeById(@PathVariable UUID id) {
        College college = collegeService.getCollegeById(id);
        return ResponseEntity.ok(ApiResponse.ok(CollegeResponse.from(college)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CollegeResponse>>> getActiveColleges(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city
    ) {
        List<College> colleges = (state != null && city != null)
                ? collegeService.getCollegesByLocation(state, city)
                : collegeService.getActiveColleges();

        List<CollegeResponse> responses = colleges.stream()
                .map(CollegeResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{id}/courses")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @PathVariable UUID id,
            @Valid @RequestBody CreateCourseRequest request
    ) {
        Course course = collegeService.createCourse(id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Course created successfully", CourseResponse.from(course)));
    }

    @GetMapping("/{id}/courses")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesByCollege(@PathVariable UUID id) {
        List<CourseResponse> responses = collegeService.getCoursesByCollege(id)
                .stream()
                .map(CourseResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable UUID courseId) {
        Course course = collegeService.getCourseById(courseId);
        return ResponseEntity.ok(ApiResponse.ok(CourseResponse.from(course)));
    }
}
