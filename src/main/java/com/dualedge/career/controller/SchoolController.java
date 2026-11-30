package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateSchoolRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.SchoolResponse;
import com.dualedge.career.entity.School;
import com.dualedge.career.service.SchoolService;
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
@RequestMapping("/api/v1/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;

    @PostMapping
    public ResponseEntity<ApiResponse<SchoolResponse>> createSchool(
            @Valid @RequestBody CreateSchoolRequest request
    ) {
        School school = schoolService.createSchool(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("School created successfully", SchoolResponse.from(school)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SchoolResponse>> getSchoolById(@PathVariable UUID id) {
        School school = schoolService.getSchoolById(id);
        return ResponseEntity.ok(ApiResponse.ok(SchoolResponse.from(school)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SchoolResponse>>> getSchools(
            @RequestParam(required = false) UUID constituencyId
    ) {
        List<School> schools = (constituencyId != null)
                ? schoolService.getSchoolsByConstituency(constituencyId)
                : schoolService.getActiveSchools();

        List<SchoolResponse> responses = schools.stream()
                .map(SchoolResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
