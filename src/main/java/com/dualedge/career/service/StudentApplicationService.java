package com.dualedge.career.service;

import com.dualedge.career.dto.request.UploadDocumentRequest;
import com.dualedge.career.entity.ApplicationDocument;
import com.dualedge.career.entity.Document;
import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.entity.enums.ApplicationStatus;
import com.dualedge.career.entity.enums.VerificationStatus;

import java.util.List;
import java.util.UUID;

public interface StudentApplicationService {

    StudentApplication createApplication(UUID studentId, UUID applicationServiceId, String examSession);

    StudentApplication getApplicationById(UUID applicationId);

    List<StudentApplication> getApplicationsByStudent(UUID studentId);

    List<StudentApplication> getApplicationsByStaff(UUID staffId);

    StudentApplication assignStaff(UUID applicationId, UUID staffUserId);

    StudentApplication updateStatus(UUID applicationId, ApplicationStatus status, String applicationNumber, String remarks);

    Document uploadDocument(UploadDocumentRequest request);

    Document verifyDocument(UUID documentId, UUID verifierUserId, VerificationStatus status, String rejectionReason);

    ApplicationDocument attachDocument(UUID applicationId, UUID documentId, boolean isRequired);

    List<ApplicationDocument> getApplicationDocuments(UUID applicationId);
}
