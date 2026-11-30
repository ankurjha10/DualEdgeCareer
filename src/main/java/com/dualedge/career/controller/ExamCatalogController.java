package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateExamRequest;
import com.dualedge.career.dto.request.CreateSubjectRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.ExamResponse;
import com.dualedge.career.dto.response.SubjectResponse;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.entity.Subject;
import com.dualedge.career.service.ExamCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exams")
@RequiredArgsConstructor
public class ExamCatalogController {

    private final ExamCatalogService examCatalogService;

    @PostMapping
    public ResponseEntity<ApiResponse<ExamResponse>> createExam(@Valid @RequestBody CreateExamRequest request) {
        Exam exam = examCatalogService.createExam(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Exam created successfully", ExamResponse.from(exam)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamResponse>> getExamById(@PathVariable UUID id) {
        Exam exam = examCatalogService.getExamById(id);
        return ResponseEntity.ok(ApiResponse.ok(ExamResponse.from(exam)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamResponse>>> getActiveExams() {
        List<ExamResponse> responses = examCatalogService.getActiveExams()
                .stream()
                .map(ExamResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{examId}/subjects")
    public ResponseEntity<ApiResponse<SubjectResponse>> createSubject(
            @PathVariable UUID examId,
            @Valid @RequestBody CreateSubjectRequest request
    ) {
        Subject subject = examCatalogService.createSubject(examId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Subject created successfully", SubjectResponse.from(subject)));
    }

    @GetMapping("/{examId}/subjects")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getActiveSubjectsByExam(@PathVariable UUID examId) {
        List<SubjectResponse> responses = examCatalogService.getActiveSubjectsByExam(examId)
                .stream()
                .map(SubjectResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
