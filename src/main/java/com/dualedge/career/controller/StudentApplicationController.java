package com.dualedge.career.controller;

import com.dualedge.career.dto.request.AssignStaffRequest;
import com.dualedge.career.dto.request.AttachDocumentRequest;
import com.dualedge.career.dto.request.CreateStudentApplicationRequest;
import com.dualedge.career.dto.request.UpdateApplicationStatusRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.ApplicationDocumentResponse;
import com.dualedge.career.dto.response.StudentApplicationResponse;
import com.dualedge.career.entity.ApplicationDocument;
import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.service.StudentApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class StudentApplicationController {

    private final StudentApplicationService studentApplicationService;

    @PostMapping
    public ResponseEntity<ApiResponse<StudentApplicationResponse>> createApplication(
            @Valid @RequestBody CreateStudentApplicationRequest request
    ) {
        StudentApplication application = studentApplicationService.createApplication(
                request.studentId(),
                request.applicationServiceId(),
                request.examSession()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application created successfully", StudentApplicationResponse.from(application)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentApplicationResponse>> getApplicationById(@PathVariable UUID id) {
        StudentApplication application = studentApplicationService.getApplicationById(id);
        return ResponseEntity.ok(ApiResponse.ok(StudentApplicationResponse.from(application)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<StudentApplicationResponse>>> getApplicationsByStudent(
            @PathVariable UUID studentId
    ) {
        List<StudentApplicationResponse> responses = studentApplicationService.getApplicationsByStudent(studentId)
                .stream()
                .map(StudentApplicationResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<ApiResponse<List<StudentApplicationResponse>>> getApplicationsByStaff(
            @PathVariable UUID staffId
    ) {
        List<StudentApplicationResponse> responses = studentApplicationService.getApplicationsByStaff(staffId)
                .stream()
                .map(StudentApplicationResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PatchMapping("/{id}/assign-staff")
    public ResponseEntity<ApiResponse<StudentApplicationResponse>> assignStaff(
            @PathVariable UUID id,
            @Valid @RequestBody AssignStaffRequest request
    ) {
        StudentApplication application = studentApplicationService.assignStaff(id, request.staffUserId());
        return ResponseEntity.ok(ApiResponse.ok("Staff assigned successfully", StudentApplicationResponse.from(application)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<StudentApplicationResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateApplicationStatusRequest request
    ) {
        StudentApplication application = studentApplicationService.updateStatus(
                id,
                request.status(),
                request.applicationNumber(),
                request.remarks()
        );
        return ResponseEntity.ok(ApiResponse.ok("Application status updated", StudentApplicationResponse.from(application)));
    }

    @PostMapping("/{id}/documents")
    public ResponseEntity<ApiResponse<ApplicationDocumentResponse>> attachDocument(
            @PathVariable UUID id,
            @Valid @RequestBody AttachDocumentRequest request
    ) {
        ApplicationDocument link = studentApplicationService.attachDocument(id, request.documentId(), request.isRequired());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Document attached to application", ApplicationDocumentResponse.from(link)));
    }

    @GetMapping("/{id}/documents")
    public ResponseEntity<ApiResponse<List<ApplicationDocumentResponse>>> getApplicationDocuments(
            @PathVariable UUID id
    ) {
        List<ApplicationDocumentResponse> responses = studentApplicationService.getApplicationDocuments(id)
                .stream()
                .map(ApplicationDocumentResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
