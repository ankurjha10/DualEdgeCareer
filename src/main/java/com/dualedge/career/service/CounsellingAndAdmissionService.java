package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateCollegeRequest;
import com.dualedge.career.dto.request.CreateCourseRequest;
import com.dualedge.career.dto.request.RecordAdmissionRequest;
import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.CollegePreference;
import com.dualedge.career.entity.CounsellingCase;
import com.dualedge.career.entity.Course;
import com.dualedge.career.entity.enums.AdmissionStatus;
import com.dualedge.career.entity.enums.CounsellingStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CounsellingAndAdmissionService {

    CounsellingCase createCase(UUID studentId, UUID counsellingServiceId, Integer studentRank, BigDecimal studentPercentile, String notes);

    CounsellingCase getCaseById(UUID caseId);

    List<CounsellingCase> getCasesByStudent(UUID studentId);

    CounsellingCase assignCounsellor(UUID caseId, UUID counsellorUserId);

    CounsellingCase updateCaseStatus(UUID caseId, CounsellingStatus status, String notes);

    College createCollege(CreateCollegeRequest request);

    List<College> getActiveColleges();

    Course createCourse(UUID collegeId, CreateCourseRequest request);

    List<Course> getActiveCoursesByCollege(UUID collegeId);

    CollegePreference addPreference(UUID caseId, UUID collegeId, UUID courseId, Integer preferenceOrder);

    List<CollegePreference> getPreferencesByCase(UUID caseId);

    Admission recordAdmission(RecordAdmissionRequest request);

    Admission updateAdmissionStatus(UUID admissionId, AdmissionStatus status, String notes);

    List<Admission> getAdmissionsByCase(UUID caseId);
}
