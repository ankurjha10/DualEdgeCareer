package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.RecordAdmissionRequest;
import com.dualedge.career.dto.request.UpdateAdmissionStatusRequest;
import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.Course;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.AdmissionStatus;
import com.dualedge.career.entity.enums.AdmissionType;
import com.dualedge.career.entity.enums.CollegeType;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.repository.AdmissionRepository;
import com.dualedge.career.repository.CollegeRepository;
import com.dualedge.career.repository.CourseRepository;
import com.dualedge.career.repository.StudentProfileRepository;
import com.dualedge.career.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdmissionServiceImplTest {

    @Mock
    private AdmissionRepository admissionRepository;
    @Mock
    private StudentProfileRepository studentProfileRepository;
    @Mock
    private CollegeRepository collegeRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private UsersRepository usersRepository;

    @InjectMocks
    private AdmissionServiceImpl admissionService;

    @Test
    void recordAdmissionSuccess() {
        UUID studentId = UUID.randomUUID();
        UUID collegeId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID staffId = UUID.randomUUID();

        StudentProfile student = StudentProfile.builder().id(studentId).build();
        College college = College.builder().id(collegeId).name("Sharda University").collegeType(CollegeType.PRIVATE).build();
        Course course = Course.builder().id(courseId).college(college).courseName("B.Tech CSE").degreeName("B.Tech").build();
        Users staff = Users.builder().id(staffId).fullName("Staff Vicky").build();

        when(studentProfileRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(collegeRepository.findById(collegeId)).thenReturn(Optional.of(college));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(usersRepository.findById(staffId)).thenReturn(Optional.of(staff));
        when(admissionRepository.save(any(Admission.class))).thenAnswer(inv -> inv.getArgument(0));

        RecordAdmissionRequest request = new RecordAdmissionRequest(
                studentId,
                collegeId,
                courseId,
                AdmissionType.MANAGEMENT_QUOTA,
                BigDecimal.valueOf(250000),
                LocalDate.now(),
                staffId,
                "Management quota seat reserved"
        );

        Admission recorded = admissionService.recordAdmission(request);

        assertNotNull(recorded);
        assertEquals(AdmissionType.MANAGEMENT_QUOTA, recorded.getAdmissionType());
        assertEquals(AdmissionStatus.ENQUIRY, recorded.getStatus());
        assertEquals(BigDecimal.valueOf(250000), recorded.getAdmissionFee());
        verify(admissionRepository).save(any(Admission.class));
    }

    @Test
    void recordAdmissionFailsWhenCourseMismatchCollege() {
        UUID studentId = UUID.randomUUID();
        UUID collegeId1 = UUID.randomUUID();
        UUID collegeId2 = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        StudentProfile student = StudentProfile.builder().id(studentId).build();
        College college1 = College.builder().id(collegeId1).name("College 1").build();
        College college2 = College.builder().id(collegeId2).name("College 2").build();
        Course course = Course.builder().id(courseId).college(college2).courseName("B.Tech CSE").build();

        when(studentProfileRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(collegeRepository.findById(collegeId1)).thenReturn(Optional.of(college1));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        RecordAdmissionRequest request = new RecordAdmissionRequest(
                studentId,
                collegeId1,
                courseId,
                AdmissionType.DIRECT_ADMISSION,
                BigDecimal.valueOf(150000),
                LocalDate.now(),
                null,
                "Direct admission enquiry"
        );

        assertThrows(BusinessValidationException.class, () -> admissionService.recordAdmission(request));
    }

    @Test
    void updateAdmissionStatusSuccess() {
        UUID admissionId = UUID.randomUUID();
        Admission admission = Admission.builder()
                .id(admissionId)
                .status(AdmissionStatus.ENQUIRY)
                .build();

        when(admissionRepository.findById(admissionId)).thenReturn(Optional.of(admission));
        when(admissionRepository.save(any(Admission.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateAdmissionStatusRequest request = new UpdateAdmissionStatusRequest(
                AdmissionStatus.SEAT_BLOCKED,
                "Token amount deposited"
        );

        Admission updated = admissionService.updateAdmissionStatus(admissionId, request);

        assertEquals(AdmissionStatus.SEAT_BLOCKED, updated.getStatus());
        assertEquals("Token amount deposited", updated.getNotes());
        verify(admissionRepository).save(admission);
    }
}
