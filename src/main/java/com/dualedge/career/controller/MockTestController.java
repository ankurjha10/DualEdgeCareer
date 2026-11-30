package com.dualedge.career.controller;

import com.dualedge.career.dto.request.AddMockTestQuestionsRequest;
import com.dualedge.career.dto.request.CreateMockTestRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.MockTestQuestionResponse;
import com.dualedge.career.dto.response.MockTestResponse;
import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.MockTestQuestion;
import com.dualedge.career.service.MockTestService;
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
@RequestMapping("/api/v1/mock-tests")
@RequiredArgsConstructor
public class MockTestController {

    private final MockTestService mockTestService;

    @PostMapping
    public ResponseEntity<ApiResponse<MockTestResponse>> createMockTest(
            @Valid @RequestBody CreateMockTestRequest request
    ) {
        MockTest mockTest = mockTestService.createMockTest(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Mock test created successfully", MockTestResponse.from(mockTest)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MockTestResponse>> getMockTestById(@PathVariable UUID id) {
        MockTest mockTest = mockTestService.getMockTestById(id);
        return ResponseEntity.ok(ApiResponse.ok(MockTestResponse.from(mockTest)));
    }

    @GetMapping("/by-exam/{examId}")
    public ResponseEntity<ApiResponse<List<MockTestResponse>>> getMockTestsByExam(@PathVariable UUID examId) {
        List<MockTestResponse> responses = mockTestService.getMockTestsByExam(examId)
                .stream()
                .map(MockTestResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{id}/questions")
    public ResponseEntity<ApiResponse<List<MockTestQuestionResponse>>> addQuestions(
            @PathVariable UUID id,
            @Valid @RequestBody AddMockTestQuestionsRequest request
    ) {
        List<MockTestQuestion> questions = mockTestService.addQuestionsToMockTest(id, request.questions());
        List<MockTestQuestionResponse> responses = questions.stream()
                .map(MockTestQuestionResponse::from)
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Questions mapped to mock test successfully", responses));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<ApiResponse<List<MockTestQuestionResponse>>> getMockTestQuestions(@PathVariable UUID id) {
        List<MockTestQuestionResponse> responses = mockTestService.getMockTestQuestions(id)
                .stream()
                .map(MockTestQuestionResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
