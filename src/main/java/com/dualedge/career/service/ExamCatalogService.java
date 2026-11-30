package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateExamRequest;
import com.dualedge.career.dto.request.CreateQuestionRequest;
import com.dualedge.career.dto.request.CreateSubjectRequest;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.entity.Question;
import com.dualedge.career.entity.QuestionOption;
import com.dualedge.career.entity.Subject;
import com.dualedge.career.entity.enums.DifficultyLevel;

import java.util.List;
import java.util.UUID;

public interface ExamCatalogService {

    Exam createExam(CreateExamRequest request);

    Exam getExamById(UUID examId);

    List<Exam> getActiveExams();

    Subject createSubject(UUID examId, CreateSubjectRequest request);

    List<Subject> getActiveSubjectsByExam(UUID examId);

    Question createQuestionWithOptions(CreateQuestionRequest request);

    Question getQuestionById(UUID questionId);

    List<QuestionOption> getQuestionOptions(UUID questionId);

    List<Question> getActiveQuestionsBySubject(UUID subjectId, DifficultyLevel difficultyLevel);
}
