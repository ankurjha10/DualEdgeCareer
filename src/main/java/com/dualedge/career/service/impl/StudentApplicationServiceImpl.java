package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.UploadDocumentRequest;
import com.dualedge.career.entity.ApplicationDocument;
import com.dualedge.career.entity.ApplicationService;
import com.dualedge.career.entity.Document;
import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.embeddable.ApplicationDocumentId;
import com.dualedge.career.entity.enums.ApplicationStatus;
import com.dualedge.career.entity.enums.NotificationType;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.entity.enums.VerificationStatus;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.exception.UnauthorizedActionException;
import com.dualedge.career.repository.ApplicationDocumentRepository;
import com.dualedge.career.repository.ApplicationServiceRepository;
import com.dualedge.career.repository.DocumentRepository;
import com.dualedge.career.repository.StudentApplicationRepository;
import com.dualedge.career.repository.StudentProfileRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.NotificationService;
import com.dualedge.career.service.StudentApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentApplicationServiceImpl implements StudentApplicationService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final StudentApplicationRepository studentApplicationRepository;
    private final ApplicationServiceRepository applicationServiceRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final DocumentRepository documentRepository;
    private final ApplicationDocumentRepository applicationDocumentRepository;
    private final UsersRepository usersRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public StudentApplication createApplication(UUID studentId, UUID applicationServiceId, String examSession) {
        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found: " + studentId));
        ApplicationService service = applicationServiceRepository.findById(applicationServiceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application service not found: " + applicationServiceId
                ));

        if (!Boolean.TRUE.equals(service.getIsActive())) {
            throw new BusinessValidationException("Application service is inactive: " + service.getName());
        }

        BigDecimal serviceFee = service.getBaseFee();
        BigDecimal gstAmount = serviceFee
                .multiply(service.getGstPercentage())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = serviceFee.add(gstAmount);

        StudentApplication application = StudentApplication.builder()
                .student(student)
                .applicationService(service)
                .examSession(examSession)
                .status(ApplicationStatus.PENDING_PAYMENT)
                .serviceFee(serviceFee)
                .gstAmount(gstAmount)
                .totalAmount(totalAmount)
                .build();

        return studentApplicationRepository.save(application);
    }

    @Override
    public StudentApplication getApplicationById(UUID applicationId) {
        return studentApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Student application not found: " + applicationId));
    }

    @Override
    public List<StudentApplication> getApplicationsByStudent(UUID studentId) {
        return studentApplicationRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Override
    public List<StudentApplication> getApplicationsByStaff(UUID staffId) {
        return studentApplicationRepository.findByAssignedStaffIdOrderByCreatedAtDesc(staffId);
    }

    @Override
    @Transactional
    public StudentApplication assignStaff(UUID applicationId, UUID staffUserId) {
        StudentApplication application = getApplicationById(applicationId);
        Users staff = usersRepository.findById(staffUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff user not found: " + staffUserId));

        if (staff.getRole() != UserRole.STAFF && staff.getRole() != UserRole.ADMIN) {
            throw new BusinessValidationException("Assigned user must have STAFF or ADMIN role");
        }

        application.setAssignedStaff(staff);
        return studentApplicationRepository.save(application);
    }

    @Override
    @Transactional
    public StudentApplication updateStatus(
            UUID applicationId,
            ApplicationStatus status,
            String applicationNumber,
            String remarks
    ) {
        StudentApplication application = getApplicationById(applicationId);
        application.setStatus(status);

        if (applicationNumber != null && !applicationNumber.isBlank()) {
            application.setApplicationNumber(applicationNumber);
        }
        if (remarks != null) {
            application.setRemarks(remarks);
        }
        if (status == ApplicationStatus.SUBMITTED && application.getSubmittedAt() == null) {
            application.setSubmittedAt(Instant.now());
        }

        StudentApplication saved = studentApplicationRepository.save(application);

        notificationService.sendNotification(
                saved.getStudent().getUser().getId(),
                "Application Status Updated",
                "Your application for " + saved.getApplicationService().getName() + " is now " + status,
                NotificationType.APPLICATION,
                "STUDENT_APPLICATION",
                saved.getId()
        );

        return saved;
    }

    @Override
    @Transactional
    public Document uploadDocument(UploadDocumentRequest request) {
        StudentProfile student = studentProfileRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student profile not found: " + request.studentId()
                ));

        Document document = Document.builder()
                .student(student)
                .documentType(request.documentType())
                .fileName(request.fileName())
                .storageKey(request.storageKey())
                .fileSizeBytes(request.fileSizeBytes())
                .mimeType(request.mimeType())
                .verificationStatus(VerificationStatus.PENDING)
                .build();

        return documentRepository.save(document);
    }

    @Override
    @Transactional
    public Document verifyDocument(
            UUID documentId,
            UUID verifierUserId,
            VerificationStatus status,
            String rejectionReason
    ) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
        Users verifier = usersRepository.findById(verifierUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Verifier user not found: " + verifierUserId));

        if (verifier.getRole() != UserRole.STAFF && verifier.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only STAFF or ADMIN users can verify documents");
        }
        if (status == VerificationStatus.REJECTED && (rejectionReason == null || rejectionReason.isBlank())) {
            throw new BusinessValidationException("Rejection reason is required when rejecting a document");
        }

        document.setVerificationStatus(status);
        document.setVerifiedBy(verifier);
        document.setRejectionReason(rejectionReason);
        document.setVerifiedAt(Instant.now());

        return documentRepository.save(document);
    }

    @Override
    @Transactional
    public ApplicationDocument attachDocument(UUID applicationId, UUID documentId, boolean isRequired) {
        StudentApplication application = getApplicationById(applicationId);
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        if (!application.getStudent().getId().equals(document.getStudent().getId())) {
            throw new UnauthorizedActionException("Document does not belong to the application's student");
        }

        ApplicationDocument link = ApplicationDocument.builder()
                .id(new ApplicationDocumentId(applicationId, documentId))
                .application(application)
                .document(document)
                .isRequired(isRequired)
                .build();

        return applicationDocumentRepository.save(link);
    }

    @Override
    public List<ApplicationDocument> getApplicationDocuments(UUID applicationId) {
        return applicationDocumentRepository.findByApplicationId(applicationId);
    }
}
