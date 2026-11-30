package com.dualedge.career.service;

import com.dualedge.career.dto.request.AddAcademicRecordRequest;
import com.dualedge.career.dto.request.UpsertStudentProfileRequest;
import com.dualedge.career.entity.AcademicRecord;
import com.dualedge.career.entity.StudentProfile;

import java.util.List;
import java.util.UUID;

public interface StudentProfileService {

    StudentProfile createOrUpdateProfile(UUID userId, UpsertStudentProfileRequest request);

    StudentProfile getProfileById(UUID studentId);

    StudentProfile getProfileByUserId(UUID userId);

    AcademicRecord addAcademicRecord(UUID studentId, AddAcademicRecordRequest request);

    List<AcademicRecord> getAcademicRecords(UUID studentId);

    void deleteAcademicRecord(UUID studentId, UUID recordId);
}
