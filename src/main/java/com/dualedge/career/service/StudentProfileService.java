package com.dualedge.career.service;

import com.dualedge.career.entity.AcademicRecord;
import com.dualedge.career.entity.StudentProfile;

import java.util.List;
import java.util.UUID;

public interface StudentProfileService {

    StudentProfile createOrUpdateProfile(UUID userId, StudentProfile profileDetails);

    StudentProfile getProfileById(UUID studentId);

    StudentProfile getProfileByUserId(UUID userId);

    AcademicRecord addAcademicRecord(UUID studentId, AcademicRecord record);

    List<AcademicRecord> getAcademicRecords(UUID studentId);

    void deleteAcademicRecord(UUID studentId, UUID recordId);
}
