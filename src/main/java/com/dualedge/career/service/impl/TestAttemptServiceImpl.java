package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.SaveAnswerRequest;
import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.MockTestQuestion;
import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.Question;
import com.dualedge.career.entity.QuestionOption;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.TestAttempt;
import com.dualedge.career.entity.TestAttemptAnswer;
import com.dualedge.career.entity.enums.NotificationType;
import com.dualedge.career.entity.enums.QuestionType;
import com.dualedge.career.entity.enums.TestAttemptStatus;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.exception.UnauthorizedActionException;
import com.dualedge.career.repository.MockTestQuestionRepository;
import com.dualedge.career.repository.MockTestRepository;
import com.dualedge.career.repository.ProductRepository;
import com.dualedge.career.repository.QuestionOptionRepository;
import com.dualedge.career.repository.QuestionRepository;
import com.dualedge.career.repository.StudentProfileRepository;
import com.dualedge.career.repository.TestAttemptAnswerRepository;
import com.dualedge.career.repository.TestAttemptRepository;
import com.dualedge.career.service.NotificationService;
import com.dualedge.career.service.ProductService;
import com.dualedge.career.service.TestAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TestAttemptServiceImpl implements TestAttemptService {

    private final TestAttemptRepository testAttemptRepository;
    private final TestAttemptAnswerRepository testAttemptAnswerRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final MockTestRepository mockTestRepository;
    private final MockTestQuestionRepository mockTestQuestionRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public TestAttempt startAttempt(UUID studentId, UUID mockTestId) {
        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found: " + studentId));
        MockTest mockTest = mockTestRepository.findById(mockTestId)
                .orElseThrow(() -> new ResourceNotFoundException("MockTest not found: " + mockTestId));

        validatePaidTestAccess(student, mockTest);

        testAttemptRepository.findByStudentIdAndMockTestIdAndStatus(
                studentId,
                mockTestId,
                TestAttemptStatus.IN_PROGRESS
        ).ifPresent(existing -> {
            throw new BusinessValidationException("An attempt is already in progress for this mock test");
        });

        List<TestAttempt> previousAttempts = testAttemptRepository
                .findByStudentIdAndMockTestIdOrderByAttemptNumberDesc(studentId, mockTestId);
        int nextAttemptNumber = previousAttempts.isEmpty() ? 1 : previousAttempts.getFirst().getAttemptNumber() + 1;

        Instant startedAt = Instant.now();
        Instant expiresAt = startedAt.plus(Duration.ofMinutes(mockTest.getDurationMinutes()));

        TestAttempt attempt = TestAttempt.builder()
                .student(student)
                .mockTest(mockTest)
                .attemptNumber(nextAttemptNumber)
                .startedAt(startedAt)
                .expiresAt(expiresAt)
                .status(TestAttemptStatus.IN_PROGRESS)
                .build();

        return testAttemptRepository.save(attempt);
    }

    @Override
    @Transactional
    public TestAttemptAnswer saveAnswer(UUID attemptId, UUID studentId, SaveAnswerRequest request) {
        TestAttempt attempt = getOwnedAttempt(attemptId, studentId);

        if (attempt.getStatus() != TestAttemptStatus.IN_PROGRESS) {
            throw new BusinessValidationException("Cannot save answer after attempt has been submitted");
        }
        if (attempt.getExpiresAt() != null && Instant.now().isAfter(attempt.getExpiresAt())) {
            throw new BusinessValidationException("Mock test time window has expired");
        }

        Question question = questionRepository.findById(request.questionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + request.questionId()));

        TestAttemptAnswer answer = testAttemptAnswerRepository
                .findByTestAttemptIdAndQuestionId(attemptId, question.getId())
                .orElseGet(() -> TestAttemptAnswer.builder()
                        .testAttempt(attempt)
                        .question(question)
                        .build());

        applySelectedOptions(answer, question, request);

        if (request.isMarkedForReview() != null) {
            answer.setIsMarkedForReview(request.isMarkedForReview());
        }
        if (request.timeSpentSeconds() != null) {
            answer.setTimeSpentSeconds(request.timeSpentSeconds());
        }
        answer.setAnsweredAt(Instant.now());

        return testAttemptAnswerRepository.save(answer);
    }

    @Override
    @Transactional
    public TestAttempt submitAttempt(UUID attemptId, UUID studentId, boolean autoSubmitted) {
        TestAttempt attempt = getOwnedAttempt(attemptId, studentId);

        if (attempt.getStatus() != TestAttemptStatus.IN_PROGRESS) {
            throw new BusinessValidationException("Test attempt is already submitted");
        }

        List<MockTestQuestion> testQuestions = mockTestQuestionRepository
                .findByMockTestIdOrderByQuestionNumberAsc(attempt.getMockTest().getId());
        Map<UUID, TestAttemptAnswer> answersByQuestionId = testAttemptAnswerRepository
                .findByTestAttemptId(attemptId)
                .stream()
                .collect(Collectors.toMap(a -> a.getQuestion().getId(), Function.identity()));

        BigDecimal totalScore = BigDecimal.ZERO;
        int correctCount = 0;
        int wrongCount = 0;
        int unansweredCount = 0;

        for (MockTestQuestion testQuestion : testQuestions) {
            Question question = testQuestion.getQuestion();
            TestAttemptAnswer answer = answersByQuestionId.get(question.getId());

            if (isUnanswered(question.getQuestionType(), answer)) {
                unansweredCount++;
                if (answer != null) {
                    answer.setIsCorrect(null);
                    answer.setMarksObtained(BigDecimal.ZERO);
                }
                continue;
            }

            boolean isCorrect = evaluateAnswer(question, answer);
            BigDecimal marksObtained = isCorrect
                    ? question.getMarks()
                    : question.getNegativeMarks().negate();

            answer.setIsCorrect(isCorrect);
            answer.setMarksObtained(marksObtained);
            totalScore = totalScore.add(marksObtained);

            if (isCorrect) {
                correctCount++;
            } else {
                wrongCount++;
            }
        }

        testAttemptAnswerRepository.saveAll(answersByQuestionId.values());

        attempt.setSubmittedAt(Instant.now());
        attempt.setStatus(autoSubmitted ? TestAttemptStatus.AUTO_SUBMITTED : TestAttemptStatus.EVALUATED);
        attempt.setScore(totalScore);
        attempt.setCorrectAnswers(correctCount);
        attempt.setWrongAnswers(wrongCount);
        attempt.setUnansweredQuestions(unansweredCount);

        TestAttempt savedAttempt = testAttemptRepository.save(attempt);

        notificationService.sendNotification(
                attempt.getStudent().getUser().getId(),
                "Mock Test Evaluated",
                "You scored " + totalScore + " in " + attempt.getMockTest().getTitle(),
                NotificationType.TEST,
                "TEST_ATTEMPT",
                savedAttempt.getId()
        );

        return savedAttempt;
    }

    @Override
    public TestAttempt getAttemptById(UUID attemptId) {
        return testAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Test attempt not found: " + attemptId));
    }

    @Override
    public List<TestAttempt> getAttemptsByStudent(UUID studentId) {
        return testAttemptRepository.findByStudentIdOrderByStartedAtDesc(studentId);
    }

    @Override
    public List<TestAttemptAnswer> getAttemptAnswers(UUID attemptId) {
        return testAttemptAnswerRepository.findByTestAttemptId(attemptId);
    }

    private void validatePaidTestAccess(StudentProfile student, MockTest mockTest) {
        if (!Boolean.TRUE.equals(mockTest.getIsPaid())) {
            return;
        }
        Product linkedProduct = productRepository.findByMockTestIdAndIsActiveTrue(mockTest.getId())
                .orElseThrow(() -> new UnauthorizedActionException(
                        "No active product configured for paid mock test: " + mockTest.getId()
                ));
        if (!productService.hasActiveAccess(student.getUser().getId(), linkedProduct.getId())) {
            throw new UnauthorizedActionException("Purchase required to attempt mock test: " + mockTest.getTitle());
        }
    }

    private TestAttempt getOwnedAttempt(UUID attemptId, UUID studentId) {
        TestAttempt attempt = getAttemptById(attemptId);
        if (!attempt.getStudent().getId().equals(studentId)) {
            throw new UnauthorizedActionException("Test attempt does not belong to student: " + studentId);
        }
        return attempt;
    }

    private void applySelectedOptions(
            TestAttemptAnswer answer,
            Question question,
            SaveAnswerRequest request
    ) {
        if (question.getQuestionType() == QuestionType.MULTIPLE_SELECT) {
            answer.setSelectedOption(null);
            Set<UUID> optionIds = request.selectedOptionIds() != null
                    ? request.selectedOptionIds()
                    : Set.of();
            if (optionIds.isEmpty()) {
                answer.setSelectedOptions(new HashSet<>());
                return;
            }
            List<QuestionOption> fetchedOptions = questionOptionRepository.findAllById(optionIds);
            if (fetchedOptions.size() != optionIds.size()) {
                throw new ResourceNotFoundException("One or more selected options do not exist");
            }
            boolean allBelongToQuestion = fetchedOptions.stream()
                    .allMatch(opt -> opt.getQuestion().getId().equals(question.getId()));
            if (!allBelongToQuestion) {
                throw new BusinessValidationException("Selected options must belong to question: " + question.getId());
            }
            answer.setSelectedOptions(new HashSet<>(fetchedOptions));
            return;
        }

        answer.setSelectedOptions(new HashSet<>());
        if (request.selectedOptionId() == null) {
            answer.setSelectedOption(null);
            return;
        }
        QuestionOption option = questionOptionRepository.findById(request.selectedOptionId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Question option not found: " + request.selectedOptionId()
                ));
        if (!option.getQuestion().getId().equals(question.getId())) {
            throw new BusinessValidationException("Selected option does not belong to question: " + question.getId());
        }
        answer.setSelectedOption(option);
    }

    private boolean isUnanswered(QuestionType questionType, TestAttemptAnswer answer) {
        if (answer == null) {
            return true;
        }
        if (questionType == QuestionType.MULTIPLE_SELECT) {
            return answer.getSelectedOptions() == null || answer.getSelectedOptions().isEmpty();
        }
        return answer.getSelectedOption() == null;
    }

    private boolean evaluateAnswer(Question question, TestAttemptAnswer answer) {
        if (question.getQuestionType() == QuestionType.MULTIPLE_SELECT) {
            Set<UUID> correctOptionIds = questionOptionRepository
                    .findByQuestionIdOrderByOptionOrderAsc(question.getId())
                    .stream()
                    .filter(opt -> Boolean.TRUE.equals(opt.getIsCorrect()))
                    .map(QuestionOption::getId)
                    .collect(Collectors.toSet());

            Set<UUID> selectedOptionIds = answer.getSelectedOptions().stream()
                    .map(QuestionOption::getId)
                    .collect(Collectors.toSet());

            return !correctOptionIds.isEmpty() && correctOptionIds.equals(selectedOptionIds);
        }
        return Boolean.TRUE.equals(answer.getSelectedOption().getIsCorrect());
    }
}
