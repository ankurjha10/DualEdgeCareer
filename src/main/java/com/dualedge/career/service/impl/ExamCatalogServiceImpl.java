package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateExamRequest;
import com.dualedge.career.dto.request.CreateQuestionRequest;
import com.dualedge.career.dto.request.CreateSubjectRequest;
import com.dualedge.career.dto.request.QuestionOptionInput;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.entity.Question;
import com.dualedge.career.entity.QuestionOption;
import com.dualedge.career.entity.Subject;
import com.dualedge.career.entity.enums.DifficultyLevel;
import com.dualedge.career.entity.enums.QuestionType;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ExamRepository;
import com.dualedge.career.repository.QuestionOptionRepository;
import com.dualedge.career.repository.QuestionRepository;
import com.dualedge.career.repository.SubjectRepository;
import com.dualedge.career.service.ExamCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExamCatalogServiceImpl implements ExamCatalogService {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;

    @Override
    @Transactional
    public Exam createExam(CreateExamRequest request) {
        if (request.code() != null && examRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Exam code already exists: " + request.code());
        }
        Exam exam = Exam.builder()
                .name(request.name())
                .code(request.code())
                .description(request.description())
                .isActive(true)
                .build();
        return examRepository.save(exam);
    }

    @Override
    public Exam getExamById(UUID examId) {
        return examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));
    }

    @Override
    public List<Exam> getActiveExams() {
        return examRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional
    public Subject createSubject(UUID examId, CreateSubjectRequest request) {
        Exam exam = getExamById(examId);
        Subject subject = Subject.builder()
                .exam(exam)
                .name(request.name())
                .description(request.description())
                .isActive(true)
                .build();
        return subjectRepository.save(subject);
    }

    @Override
    public List<Subject> getActiveSubjectsByExam(UUID examId) {
        return subjectRepository.findByExamIdAndIsActiveTrue(examId);
    }

    @Override
    @Transactional
    public Question createQuestionWithOptions(CreateQuestionRequest request) {
        Subject subject = subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + request.subjectId()));

        validateOptions(request.questionType(), request.options());

        Question question = Question.builder()
                .subject(subject)
                .text(request.text())
                .questionType(request.questionType())
                .difficultyLevel(request.difficultyLevel())
                .marks(request.marks())
                .negativeMarks(request.negativeMarks() != null ? request.negativeMarks() : BigDecimal.ZERO)
                .explanation(request.explanation())
                .isActive(true)
                .build();

        Question savedQuestion = questionRepository.save(question);

        List<QuestionOption> optionEntities = request.options().stream()
                .map(option -> QuestionOption.builder()
                        .question(savedQuestion)
                        .optionText(option.optionText())
                        .optionOrder(option.optionOrder())
                        .isCorrect(Boolean.TRUE.equals(option.isCorrect()))
                        .build())
                .toList();

        questionOptionRepository.saveAll(optionEntities);
        return savedQuestion;
    }

    @Override
    public Question getQuestionById(UUID questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));
    }

    @Override
    public List<QuestionOption> getQuestionOptions(UUID questionId) {
        return questionOptionRepository.findByQuestionIdOrderByOptionOrderAsc(questionId);
    }

    @Override
    public List<Question> getActiveQuestionsBySubject(UUID subjectId, DifficultyLevel difficultyLevel) {
        if (difficultyLevel == null) {
            return questionRepository.findBySubjectIdAndIsActiveTrue(subjectId);
        }
        return questionRepository.findBySubjectIdAndDifficultyLevelAndIsActiveTrue(subjectId, difficultyLevel);
    }

    private void validateOptions(QuestionType questionType, List<QuestionOptionInput> options) {
        long correctCount = options.stream()
                .filter(opt -> Boolean.TRUE.equals(opt.isCorrect()))
                .count();

        if (questionType == QuestionType.MULTIPLE_SELECT) {
            if (correctCount < 1) {
                throw new BusinessValidationException("Multiple select question must have at least one correct option");
            }
            return;
        }

        if (correctCount != 1) {
            throw new BusinessValidationException(
                    questionType + " question must have exactly one correct option"
            );
        }
    }
}
