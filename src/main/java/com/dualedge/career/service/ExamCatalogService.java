package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateExamRequest;
import com.dualedge.career.dto.request.CreateSubjectRequest;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.entity.Subject;

import java.util.List;
import java.util.UUID;

public interface ExamCatalogService {

    Exam createExam(CreateExamRequest request);

    Exam getExamById(UUID examId);

    List<Exam> getActiveExams();

    Subject createSubject(UUID examId, CreateSubjectRequest request);

    List<Subject> getActiveSubjectsByExam(UUID examId);
}
