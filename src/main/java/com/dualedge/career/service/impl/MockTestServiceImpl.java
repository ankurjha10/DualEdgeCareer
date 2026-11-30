package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateMockTestRequest;
import com.dualedge.career.dto.request.MockTestQuestionInput;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.MockTestQuestion;
import com.dualedge.career.entity.Question;
import com.dualedge.career.entity.embeddable.MockTestQuestionId;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ExamRepository;
import com.dualedge.career.repository.MockTestQuestionRepository;
import com.dualedge.career.repository.MockTestRepository;
import com.dualedge.career.repository.QuestionRepository;
import com.dualedge.career.service.MockTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MockTestServiceImpl implements MockTestService {

    private final MockTestRepository mockTestRepository;
    private final MockTestQuestionRepository mockTestQuestionRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    @Override
    @Transactional
    public MockTest createMockTest(CreateMockTestRequest request) {
        Exam exam = examRepository.findById(request.examId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + request.examId()));
        MockTest mockTest = MockTest.builder()
                .exam(exam)
                .title(request.title())
                .description(request.description())
                .durationMinutes(request.durationMinutes())
                .totalQuestions(request.totalQuestions())
                .totalMarks(request.totalMarks())
                .isPaid(request.isPaid())
                .price(request.price())
                .build();
        return mockTestRepository.save(mockTest);
    }

    @Override
    public MockTest getMockTestById(UUID mockTestId) {
        return mockTestRepository.findById(mockTestId)
                .orElseThrow(() -> new ResourceNotFoundException("MockTest not found: " + mockTestId));
    }

    @Override
    public List<MockTest> getMockTestsByExam(UUID examId) {
        return mockTestRepository.findByExamId(examId);
    }

    @Override
    @Transactional
    public List<MockTestQuestion> addQuestionsToMockTest(
            UUID mockTestId,
            List<MockTestQuestionInput> questions
    ) {
        MockTest mockTest = getMockTestById(mockTestId);
        List<MockTestQuestion> mappings = new ArrayList<>();

        for (MockTestQuestionInput input : questions) {
            if (mockTestQuestionRepository.existsByMockTestIdAndQuestionNumber(
                    mockTestId,
                    input.questionNumber()
            )) {
                throw new DuplicateResourceException(
                        "Question number " + input.questionNumber() + " already assigned in mock test"
                );
            }
            Question question = questionRepository.findById(input.questionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + input.questionId()));

            MockTestQuestion mapping = MockTestQuestion.builder()
                    .id(new MockTestQuestionId(mockTestId, question.getId()))
                    .mockTest(mockTest)
                    .question(question)
                    .questionNumber(input.questionNumber())
                    .sectionName(input.sectionName())
                    .build();

            mappings.add(mapping);
        }

        return mockTestQuestionRepository.saveAll(mappings);
    }

    @Override
    public List<MockTestQuestion> getMockTestQuestions(UUID mockTestId) {
        return mockTestQuestionRepository.findByMockTestIdOrderByQuestionNumberAsc(mockTestId);
    }
}
