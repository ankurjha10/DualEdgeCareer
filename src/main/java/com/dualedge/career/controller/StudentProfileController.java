package com.dualedge.career.controller;

import com.dualedge.career.dto.request.AddAcademicRecordRequest;
import com.dualedge.career.dto.request.UpsertStudentProfileRequest;
import com.dualedge.career.dto.response.AcademicRecordResponse;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.StudentProfileResponse;
import com.dualedge.career.entity.AcademicRecord;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.service.StudentProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentProfileController {

    private final StudentProfileService studentProfileService;

    @PutMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> createOrUpdateProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody UpsertStudentProfileRequest request
    ) {
        StudentProfile profile = studentProfileService.createOrUpdateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.ok("Student profile saved successfully", StudentProfileResponse.from(profile)));
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfileById(@PathVariable UUID studentId) {
        StudentProfile profile = studentProfileService.getProfileById(studentId);
        return ResponseEntity.ok(ApiResponse.ok(StudentProfileResponse.from(profile)));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfileByUserId(@PathVariable UUID userId) {
        StudentProfile profile = studentProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(StudentProfileResponse.from(profile)));
    }

    @PostMapping("/{studentId}/academic-records")
    public ResponseEntity<ApiResponse<AcademicRecordResponse>> addAcademicRecord(
            @PathVariable UUID studentId,
            @Valid @RequestBody AddAcademicRecordRequest request
    ) {
        AcademicRecord record = studentProfileService.addAcademicRecord(studentId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Academic record added", AcademicRecordResponse.from(record)));
    }

    @GetMapping("/{studentId}/academic-records")
    public ResponseEntity<ApiResponse<List<AcademicRecordResponse>>> getAcademicRecords(@PathVariable UUID studentId) {
        List<AcademicRecordResponse> responses = studentProfileService.getAcademicRecords(studentId)
                .stream()
                .map(AcademicRecordResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @DeleteMapping("/{studentId}/academic-records/{recordId}")
    public ResponseEntity<ApiResponse<Void>> deleteAcademicRecord(
            @PathVariable UUID studentId,
            @PathVariable UUID recordId
    ) {
        studentProfileService.deleteAcademicRecord(studentId, recordId);
        return ResponseEntity.ok(ApiResponse.ok("Academic record deleted", null));
    }
}
