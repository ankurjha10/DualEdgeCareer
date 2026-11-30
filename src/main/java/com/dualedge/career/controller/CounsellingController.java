package com.dualedge.career.controller;

import com.dualedge.career.dto.request.AddCollegePreferenceRequest;
import com.dualedge.career.dto.request.AssignCounsellorRequest;
import com.dualedge.career.dto.request.CreateCollegeRequest;
import com.dualedge.career.dto.request.CreateCounsellingCaseRequest;
import com.dualedge.career.dto.request.CreateCounsellingServiceRequest;
import com.dualedge.career.dto.request.CreateCourseRequest;
import com.dualedge.career.dto.request.RecordAdmissionRequest;
import com.dualedge.career.dto.request.UpdateActiveStatusRequest;
import com.dualedge.career.dto.request.UpdateAdmissionStatusRequest;
import com.dualedge.career.dto.request.UpdateCounsellingStatusRequest;
import com.dualedge.career.dto.response.AdmissionResponse;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.CollegePreferenceResponse;
import com.dualedge.career.dto.response.CollegeResponse;
import com.dualedge.career.dto.response.CounsellingCaseResponse;
import com.dualedge.career.dto.response.CounsellingServiceResponse;
import com.dualedge.career.dto.response.CourseResponse;
import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.CollegePreference;
import com.dualedge.career.entity.CounsellingCase;
import com.dualedge.career.entity.CounsellingService;
import com.dualedge.career.entity.Course;
import com.dualedge.career.service.CounsellingAndAdmissionService;
import com.dualedge.career.service.CounsellingCatalogService;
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
@RequestMapping("/api/v1/counselling")
@RequiredArgsConstructor
public class CounsellingController {

    private final CounsellingCatalogService counsellingCatalogService;
    private final CounsellingAndAdmissionService counsellingAndAdmissionService;

    @PostMapping("/services")
    public ResponseEntity<ApiResponse<CounsellingServiceResponse>> createService(
            @Valid @RequestBody CreateCounsellingServiceRequest request
    ) {
        CounsellingService service = counsellingCatalogService.createService(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Counselling service created successfully", CounsellingServiceResponse.from(service)));
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<ApiResponse<CounsellingServiceResponse>> getServiceById(@PathVariable UUID id) {
        CounsellingService service = counsellingCatalogService.getServiceById(id);
        return ResponseEntity.ok(ApiResponse.ok(CounsellingServiceResponse.from(service)));
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<CounsellingServiceResponse>>> getActiveServices() {
        List<CounsellingServiceResponse> responses = counsellingCatalogService.getActiveServices()
                .stream()
                .map(CounsellingServiceResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PatchMapping("/services/{id}/status")
    public ResponseEntity<ApiResponse<CounsellingServiceResponse>> updateServiceStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateActiveStatusRequest request
    ) {
        CounsellingService service = counsellingCatalogService.updateActiveStatus(id, request.isActive());
        return ResponseEntity.ok(ApiResponse.ok("Service status updated", CounsellingServiceResponse.from(service)));
    }

    @PostMapping("/cases")
    public ResponseEntity<ApiResponse<CounsellingCaseResponse>> createCase(
            @Valid @RequestBody CreateCounsellingCaseRequest request
    ) {
        CounsellingCase cCase = counsellingAndAdmissionService.createCase(
                request.studentId(),
                request.counsellingServiceId(),
                request.studentRank(),
                request.studentPercentile(),
                request.notes()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Counselling case created successfully", CounsellingCaseResponse.from(cCase)));
    }

    @GetMapping("/cases/{id}")
    public ResponseEntity<ApiResponse<CounsellingCaseResponse>> getCaseById(@PathVariable UUID id) {
        CounsellingCase cCase = counsellingAndAdmissionService.getCaseById(id);
        return ResponseEntity.ok(ApiResponse.ok(CounsellingCaseResponse.from(cCase)));
    }

    @GetMapping("/cases/student/{studentId}")
    public ResponseEntity<ApiResponse<List<CounsellingCaseResponse>>> getCasesByStudent(
            @PathVariable UUID studentId
    ) {
        List<CounsellingCaseResponse> responses = counsellingAndAdmissionService.getCasesByStudent(studentId)
                .stream()
                .map(CounsellingCaseResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PatchMapping("/cases/{id}/assign-counsellor")
    public ResponseEntity<ApiResponse<CounsellingCaseResponse>> assignCounsellor(
            @PathVariable UUID id,
            @Valid @RequestBody AssignCounsellorRequest request
    ) {
        CounsellingCase cCase = counsellingAndAdmissionService.assignCounsellor(id, request.counsellorUserId());
        return ResponseEntity.ok(ApiResponse.ok("Counsellor assigned successfully", CounsellingCaseResponse.from(cCase)));
    }

    @PatchMapping("/cases/{id}/status")
    public ResponseEntity<ApiResponse<CounsellingCaseResponse>> updateCaseStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCounsellingStatusRequest request
    ) {
        CounsellingCase cCase = counsellingAndAdmissionService.updateCaseStatus(id, request.status(), request.notes());
        return ResponseEntity.ok(ApiResponse.ok("Case status updated", CounsellingCaseResponse.from(cCase)));
    }

    @PostMapping("/colleges")
    public ResponseEntity<ApiResponse<CollegeResponse>> createCollege(
            @Valid @RequestBody CreateCollegeRequest request
    ) {
        College college = counsellingAndAdmissionService.createCollege(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("College created successfully", CollegeResponse.from(college)));
    }

    @GetMapping("/colleges")
    public ResponseEntity<ApiResponse<List<CollegeResponse>>> getActiveColleges() {
        List<CollegeResponse> responses = counsellingAndAdmissionService.getActiveColleges()
                .stream()
                .map(CollegeResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/colleges/{collegeId}/courses")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @PathVariable UUID collegeId,
            @Valid @RequestBody CreateCourseRequest request
    ) {
        Course course = counsellingAndAdmissionService.createCourse(collegeId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Course added to college successfully", CourseResponse.from(course)));
    }

    @GetMapping("/colleges/{collegeId}/courses")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getActiveCoursesByCollege(@PathVariable UUID collegeId) {
        List<CourseResponse> responses = counsellingAndAdmissionService.getActiveCoursesByCollege(collegeId)
                .stream()
                .map(CourseResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/cases/{caseId}/preferences")
    public ResponseEntity<ApiResponse<CollegePreferenceResponse>> addPreference(
            @PathVariable UUID caseId,
            @Valid @RequestBody AddCollegePreferenceRequest request
    ) {
        CollegePreference preference = counsellingAndAdmissionService.addPreference(
                caseId,
                request.collegeId(),
                request.courseId(),
                request.preferenceOrder()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("College preference added", CollegePreferenceResponse.from(preference)));
    }

    @GetMapping("/cases/{caseId}/preferences")
    public ResponseEntity<ApiResponse<List<CollegePreferenceResponse>>> getPreferencesByCase(
            @PathVariable UUID caseId
    ) {
        List<CollegePreferenceResponse> responses = counsellingAndAdmissionService.getPreferencesByCase(caseId)
                .stream()
                .map(CollegePreferenceResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/admissions")
    public ResponseEntity<ApiResponse<AdmissionResponse>> recordAdmission(
            @Valid @RequestBody RecordAdmissionRequest request
    ) {
        Admission admission = counsellingAndAdmissionService.recordAdmission(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Admission recorded successfully", AdmissionResponse.from(admission)));
    }

    @PatchMapping("/admissions/{admissionId}/status")
    public ResponseEntity<ApiResponse<AdmissionResponse>> updateAdmissionStatus(
            @PathVariable UUID admissionId,
            @Valid @RequestBody UpdateAdmissionStatusRequest request
    ) {
        Admission admission = counsellingAndAdmissionService.updateAdmissionStatus(
                admissionId,
                request.status(),
                request.notes()
        );
        return ResponseEntity.ok(ApiResponse.ok("Admission status updated", AdmissionResponse.from(admission)));
    }

    @GetMapping("/cases/{caseId}/admissions")
    public ResponseEntity<ApiResponse<List<AdmissionResponse>>> getAdmissionsByCase(@PathVariable UUID caseId) {
        List<AdmissionResponse> responses = counsellingAndAdmissionService.getAdmissionsByCase(caseId)
                .stream()
                .map(AdmissionResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
