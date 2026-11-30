package com.dualedge.career.service.impl;

import com.dualedge.career.entity.ApplicationService;
import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.ApplicationStatus;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.repository.ApplicationDocumentRepository;
import com.dualedge.career.repository.ApplicationServiceRepository;
import com.dualedge.career.repository.DocumentRepository;
import com.dualedge.career.repository.StudentApplicationRepository;
import com.dualedge.career.repository.StudentProfileRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentApplicationServiceImplTest {

    @Mock
    private StudentApplicationRepository studentApplicationRepository;
    @Mock
    private ApplicationServiceRepository applicationServiceRepository;
    @Mock
    private StudentProfileRepository studentProfileRepository;
    @Mock
    private DocumentRepository documentRepository;
    @Mock
    private ApplicationDocumentRepository applicationDocumentRepository;
    @Mock
    private UsersRepository usersRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private StudentApplicationServiceImpl studentApplicationService;

    @Test
    void createApplicationComputesGstAndTotalAmount() {
        UUID studentId = UUID.randomUUID();
        UUID serviceId = UUID.randomUUID();

        StudentProfile student = StudentProfile.builder().id(studentId).build();
        ApplicationService service = ApplicationService.builder()
                .id(serviceId)
                .name("JEE Main Form Filling")
                .baseFee(new BigDecimal("1000.00"))
                .gstPercentage(new BigDecimal("18.00"))
                .isActive(true)
                .build();

        when(studentProfileRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(applicationServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(studentApplicationRepository.save(any(StudentApplication.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        StudentApplication application = studentApplicationService.createApplication(
                studentId,
                serviceId,
                "2027-SESSION-1"
        );

        assertEquals(ApplicationStatus.PENDING_PAYMENT, application.getStatus());
        assertEquals(new BigDecimal("1000.00"), application.getServiceFee());
        assertEquals(new BigDecimal("180.00"), application.getGstAmount());
        assertEquals(new BigDecimal("1180.00"), application.getTotalAmount());
    }

    @Test
    void assignStaffRejectsStudentUser() {
        UUID applicationId = UUID.randomUUID();
        UUID studentUserId = UUID.randomUUID();

        StudentApplication application = StudentApplication.builder().id(applicationId).build();
        Users studentUser = Users.builder().id(studentUserId).role(UserRole.STUDENT).build();

        when(studentApplicationRepository.findById(applicationId)).thenReturn(Optional.of(application));
        when(usersRepository.findById(studentUserId)).thenReturn(Optional.of(studentUser));

        assertThrows(
                BusinessValidationException.class,
                () -> studentApplicationService.assignStaff(applicationId, studentUserId)
        );
    }
}
