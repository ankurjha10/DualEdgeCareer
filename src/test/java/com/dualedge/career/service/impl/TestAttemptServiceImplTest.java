package com.dualedge.career.service.impl;

import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.MockTestQuestion;
import com.dualedge.career.entity.Question;
import com.dualedge.career.entity.QuestionOption;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.TestAttempt;
import com.dualedge.career.entity.TestAttemptAnswer;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.NotificationType;
import com.dualedge.career.entity.enums.QuestionType;
import com.dualedge.career.entity.enums.TestAttemptStatus;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestAttemptServiceImplTest {

    @Mock
    private TestAttemptRepository testAttemptRepository;
    @Mock
    private TestAttemptAnswerRepository testAttemptAnswerRepository;
    @Mock
    private StudentProfileRepository studentProfileRepository;
    @Mock
    private MockTestRepository mockTestRepository;
    @Mock
    private MockTestQuestionRepository mockTestQuestionRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private QuestionOptionRepository questionOptionRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductService productService;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TestAttemptServiceImpl testAttemptService;

    @Test
    void submitAttemptCalculatesMcqMultipleSelectNegativeAndUnansweredScores() {
        UUID userId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID mockTestId = UUID.randomUUID();
        UUID attemptId = UUID.randomUUID();

        Users user = Users.builder().id(userId).build();
        StudentProfile student = StudentProfile.builder().id(studentId).user(user).build();
        MockTest mockTest = MockTest.builder().id(mockTestId).title("JEE Mock 1").durationMinutes(180).build();
        TestAttempt attempt = TestAttempt.builder()
                .id(attemptId)
                .student(student)
                .mockTest(mockTest)
                .status(TestAttemptStatus.IN_PROGRESS)
                .startedAt(Instant.now())
                .build();

        Question q1 = Question.builder()
                .id(UUID.randomUUID())
                .questionType(QuestionType.MCQ)
                .marks(BigDecimal.valueOf(4))
                .negativeMarks(BigDecimal.ONE)
                .build();
        Question q2 = Question.builder()
                .id(UUID.randomUUID())
                .questionType(QuestionType.MULTIPLE_SELECT)
                .marks(BigDecimal.valueOf(4))
                .negativeMarks(BigDecimal.ONE)
                .build();
        Question q3 = Question.builder()
                .id(UUID.randomUUID())
                .questionType(QuestionType.MCQ)
                .marks(BigDecimal.valueOf(4))
                .negativeMarks(BigDecimal.ONE)
                .build();

        QuestionOption q1Wrong = QuestionOption.builder().id(UUID.randomUUID()).question(q1).isCorrect(false).build();
        QuestionOption q2Correct1 = QuestionOption.builder().id(UUID.randomUUID()).question(q2).isCorrect(true).build();
        QuestionOption q2Correct2 = QuestionOption.builder().id(UUID.randomUUID()).question(q2).isCorrect(true).build();
        QuestionOption q2Wrong = QuestionOption.builder().id(UUID.randomUUID()).question(q2).isCorrect(false).build();

        TestAttemptAnswer ans1 = TestAttemptAnswer.builder()
                .id(UUID.randomUUID())
                .testAttempt(attempt)
                .question(q1)
                .selectedOption(q1Wrong)
                .build();
        TestAttemptAnswer ans2 = TestAttemptAnswer.builder()
                .id(UUID.randomUUID())
                .testAttempt(attempt)
                .question(q2)
                .selectedOptions(Set.of(q2Correct1, q2Correct2))
                .build();

        when(testAttemptRepository.findById(attemptId)).thenReturn(Optional.of(attempt));
        when(mockTestQuestionRepository.findByMockTestIdOrderByQuestionNumberAsc(mockTestId)).thenReturn(List.of(
                MockTestQuestion.builder().mockTest(mockTest).question(q1).questionNumber(1).build(),
                MockTestQuestion.builder().mockTest(mockTest).question(q2).questionNumber(2).build(),
                MockTestQuestion.builder().mockTest(mockTest).question(q3).questionNumber(3).build()
        ));
        when(testAttemptAnswerRepository.findByTestAttemptId(attemptId)).thenReturn(List.of(ans1, ans2));
        when(questionOptionRepository.findByQuestionIdOrderByOptionOrderAsc(q2.getId()))
                .thenReturn(List.of(q2Correct1, q2Correct2, q2Wrong));
        when(testAttemptRepository.save(any(TestAttempt.class))).thenAnswer(inv -> inv.getArgument(0));

        TestAttempt result = testAttemptService.submitAttempt(attemptId, studentId, false);

        assertEquals(TestAttemptStatus.EVALUATED, result.getStatus());
        assertEquals(BigDecimal.valueOf(3), result.getScore());
        assertEquals(1, result.getCorrectAnswers());
        assertEquals(1, result.getWrongAnswers());
        assertEquals(1, result.getUnansweredQuestions());
        assertNotNull(result.getSubmittedAt());
        verify(notificationService).sendNotification(
                eq(userId),
                eq("Mock Test Evaluated"),
                any(String.class),
                eq(NotificationType.TEST),
                eq("TEST_ATTEMPT"),
                eq(attemptId)
        );
    }
}
