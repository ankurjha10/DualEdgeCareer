package com.dualedge.career.controller;

import com.dualedge.career.dto.request.RecordAdmissionRequest;
import com.dualedge.career.dto.request.UpdateAdmissionStatusRequest;
import com.dualedge.career.dto.response.AdmissionResponse;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.enums.AdmissionStatus;
import com.dualedge.career.service.AdmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admissions")
@RequiredArgsConstructor
public class AdmissionController {

    private final AdmissionService admissionService;

    @PostMapping
    public ResponseEntity<ApiResponse<AdmissionResponse>> recordAdmission(
            @Valid @RequestBody RecordAdmissionRequest request
    ) {
        Admission admission = admissionService.recordAdmission(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Admission recorded successfully", AdmissionResponse.from(admission)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdmissionResponse>> getAdmissionById(@PathVariable UUID id) {
        Admission admission = admissionService.getAdmissionById(id);
        return ResponseEntity.ok(ApiResponse.ok(AdmissionResponse.from(admission)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AdmissionResponse>>> getAdmissions(
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) UUID collegeId,
            @RequestParam(required = false) UUID staffId,
            @RequestParam(required = false) AdmissionStatus status
    ) {
        List<Admission> admissions;
        if (studentId != null) {
            admissions = admissionService.getAdmissionsByStudent(studentId);
        } else if (collegeId != null) {
            admissions = admissionService.getAdmissionsByCollege(collegeId);
        } else if (staffId != null) {
            admissions = admissionService.getAdmissionsByStaff(staffId);
        } else if (status != null) {
            admissions = admissionService.getAdmissionsByStatus(status);
        } else {
            admissions = admissionService.getAllAdmissions();
        }

        List<AdmissionResponse> responses = admissions.stream()
                .map(AdmissionResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AdmissionResponse>> updateAdmissionStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAdmissionStatusRequest request
    ) {
        Admission admission = admissionService.updateAdmissionStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Admission status updated", AdmissionResponse.from(admission)));
    }

    @PutMapping("/{id}/assign-staff/{staffId}")
    public ResponseEntity<ApiResponse<AdmissionResponse>> assignStaff(
            @PathVariable UUID id,
            @PathVariable UUID staffId
    ) {
        Admission admission = admissionService.assignStaff(id, staffId);
        return ResponseEntity.ok(ApiResponse.ok("Staff assigned to admission successfully", AdmissionResponse.from(admission)));
    }
}
