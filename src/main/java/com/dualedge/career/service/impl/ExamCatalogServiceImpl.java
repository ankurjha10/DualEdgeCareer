package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateExamRequest;
import com.dualedge.career.dto.request.CreateSubjectRequest;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.entity.Subject;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ExamRepository;
import com.dualedge.career.repository.SubjectRepository;
import com.dualedge.career.service.ExamCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExamCatalogServiceImpl implements ExamCatalogService {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;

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
}
