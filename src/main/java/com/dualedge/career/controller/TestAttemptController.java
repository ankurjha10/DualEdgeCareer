package com.dualedge.career.controller;

import com.dualedge.career.dto.request.SaveAnswerRequest;
import com.dualedge.career.dto.request.StartTestAttemptRequest;
import com.dualedge.career.dto.request.SubmitTestAttemptRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.TestAttemptAnswerResponse;
import com.dualedge.career.dto.response.TestAttemptResponse;
import com.dualedge.career.entity.TestAttempt;
import com.dualedge.career.entity.TestAttemptAnswer;
import com.dualedge.career.service.TestAttemptService;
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
@RequestMapping("/api/v1/test-attempts")
@RequiredArgsConstructor
public class TestAttemptController {

    private final TestAttemptService testAttemptService;

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<TestAttemptResponse>> startAttempt(
            @Valid @RequestBody StartTestAttemptRequest request
    ) {
        TestAttempt attempt = testAttemptService.startAttempt(request.studentId(), request.mockTestId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Test attempt started", TestAttemptResponse.from(attempt)));
    }

    @PutMapping("/{attemptId}/answers")
    public ResponseEntity<ApiResponse<TestAttemptAnswerResponse>> saveAnswer(
            @PathVariable UUID attemptId,
            @RequestParam UUID studentId,
            @Valid @RequestBody SaveAnswerRequest request
    ) {
        TestAttemptAnswer answer = testAttemptService.saveAnswer(attemptId, studentId, request);
        return ResponseEntity.ok(ApiResponse.ok("Answer recorded", TestAttemptAnswerResponse.from(answer)));
    }

    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<ApiResponse<TestAttemptResponse>> submitAttempt(
            @PathVariable UUID attemptId,
            @Valid @RequestBody SubmitTestAttemptRequest request
    ) {
        TestAttempt attempt = testAttemptService.submitAttempt(attemptId, request.studentId(), request.autoSubmitted());
        return ResponseEntity.ok(ApiResponse.ok("Test submitted and evaluated", TestAttemptResponse.from(attempt)));
    }

    @GetMapping("/{attemptId}")
    public ResponseEntity<ApiResponse<TestAttemptResponse>> getAttemptById(@PathVariable UUID attemptId) {
        TestAttempt attempt = testAttemptService.getAttemptById(attemptId);
        return ResponseEntity.ok(ApiResponse.ok(TestAttemptResponse.from(attempt)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<TestAttemptResponse>>> getAttemptsByStudent(@PathVariable UUID studentId) {
        List<TestAttemptResponse> responses = testAttemptService.getAttemptsByStudent(studentId)
                .stream()
                .map(TestAttemptResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @GetMapping("/{attemptId}/answers")
    public ResponseEntity<ApiResponse<List<TestAttemptAnswerResponse>>> getAttemptAnswers(@PathVariable UUID attemptId) {
        List<TestAttemptAnswerResponse> responses = testAttemptService.getAttemptAnswers(attemptId)
                .stream()
                .map(TestAttemptAnswerResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
