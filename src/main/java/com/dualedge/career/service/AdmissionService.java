package com.dualedge.career.service;

import com.dualedge.career.dto.request.RecordAdmissionRequest;
import com.dualedge.career.dto.request.UpdateAdmissionStatusRequest;
import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.enums.AdmissionStatus;

import java.util.List;
import java.util.UUID;

public interface AdmissionService {

    Admission recordAdmission(RecordAdmissionRequest request);

    Admission getAdmissionById(UUID admissionId);

    List<Admission> getAllAdmissions();

    List<Admission> getAdmissionsByStudent(UUID studentId);

    List<Admission> getAdmissionsByCollege(UUID collegeId);

    List<Admission> getAdmissionsByStaff(UUID staffId);

    List<Admission> getAdmissionsByStatus(AdmissionStatus status);

    Admission updateAdmissionStatus(UUID admissionId, UpdateAdmissionStatusRequest request);

    Admission assignStaff(UUID admissionId, UUID staffId);
}
