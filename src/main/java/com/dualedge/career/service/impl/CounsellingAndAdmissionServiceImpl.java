package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateCollegeRequest;
import com.dualedge.career.dto.request.CreateCourseRequest;
import com.dualedge.career.dto.request.RecordAdmissionRequest;
import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.CollegePreference;
import com.dualedge.career.entity.CounsellingCase;
import com.dualedge.career.entity.CounsellingService;
import com.dualedge.career.entity.Course;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.AdmissionStatus;
import com.dualedge.career.entity.enums.CounsellingStatus;
import com.dualedge.career.entity.enums.NotificationType;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.AdmissionRepository;
import com.dualedge.career.repository.CollegePreferenceRepository;
import com.dualedge.career.repository.CollegeRepository;
import com.dualedge.career.repository.CounsellingCaseRepository;
import com.dualedge.career.repository.CounsellingServiceRepository;
import com.dualedge.career.repository.CourseRepository;
import com.dualedge.career.repository.StudentProfileRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.CounsellingAndAdmissionService;
import com.dualedge.career.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CounsellingAndAdmissionServiceImpl implements CounsellingAndAdmissionService {

    private final CounsellingCaseRepository counsellingCaseRepository;
    private final CounsellingServiceRepository counsellingServiceRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final UsersRepository usersRepository;
    private final CollegeRepository collegeRepository;
    private final CourseRepository courseRepository;
    private final CollegePreferenceRepository collegePreferenceRepository;
    private final AdmissionRepository admissionRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CounsellingCase createCase(
            UUID studentId,
            UUID counsellingServiceId,
            Integer studentRank,
            BigDecimal studentPercentile,
            String notes
    ) {
        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found: " + studentId));
        CounsellingService service = counsellingServiceRepository.findById(counsellingServiceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Counselling service not found: " + counsellingServiceId
                ));
        if (!Boolean.TRUE.equals(service.getIsActive())) {
            throw new BusinessValidationException("Counselling service is inactive: " + service.getName());
        }

        CounsellingCase counsellingCase = CounsellingCase.builder()
                .student(student)
                .counsellingService(service)
                .status(CounsellingStatus.PENDING_PAYMENT)
                .studentRank(studentRank)
                .studentPercentile(studentPercentile)
                .notes(notes)
                .build();

        return counsellingCaseRepository.save(counsellingCase);
    }

    @Override
    public CounsellingCase getCaseById(UUID caseId) {
        return counsellingCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Counselling case not found: " + caseId));
    }

    @Override
    public List<CounsellingCase> getCasesByStudent(UUID studentId) {
        return counsellingCaseRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Override
    @Transactional
    public CounsellingCase assignCounsellor(UUID caseId, UUID counsellorUserId) {
        CounsellingCase counsellingCase = getCaseById(caseId);
        Users counsellor = usersRepository.findById(counsellorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Counsellor user not found: " + counsellorUserId));

        if (counsellor.getRole() != UserRole.COUNSELLOR && counsellor.getRole() != UserRole.ADMIN) {
            throw new BusinessValidationException("Assigned user must have COUNSELLOR or ADMIN role");
        }

        counsellingCase.setAssignedCounsellor(counsellor);
        if (counsellingCase.getStatus() == CounsellingStatus.OPEN) {
            counsellingCase.setStatus(CounsellingStatus.ASSIGNED);
        }
        return counsellingCaseRepository.save(counsellingCase);
    }

    @Override
    @Transactional
    public CounsellingCase updateCaseStatus(UUID caseId, CounsellingStatus status, String notes) {
        CounsellingCase counsellingCase = getCaseById(caseId);
        counsellingCase.setStatus(status);
        if (notes != null) {
            counsellingCase.setNotes(notes);
        }
        return counsellingCaseRepository.save(counsellingCase);
    }

    @Override
    @Transactional
    public College createCollege(CreateCollegeRequest request) {
        if (request.collegeCode() != null && collegeRepository.existsByCollegeCode(request.collegeCode())) {
            throw new DuplicateResourceException("College code already exists: " + request.collegeCode());
        }
        College college = College.builder()
                .name(request.name())
                .shortName(request.shortName())
                .collegeCode(request.collegeCode())
                .collegeType(request.collegeType())
                .state(request.state())
                .city(request.city())
                .address(request.address())
                .websiteUrl(request.websiteUrl())
                .isActive(true)
                .build();
        return collegeRepository.save(college);
    }

    @Override
    public List<College> getActiveColleges() {
        return collegeRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional
    public Course createCourse(UUID collegeId, CreateCourseRequest request) {
        College college = findCollegeOrThrow(collegeId);
        Course course = Course.builder()
                .college(college)
                .courseName(request.courseName())
                .degreeName(request.degreeName())
                .durationYears(request.durationYears())
                .isActive(true)
                .build();
        return courseRepository.save(course);
    }

    @Override
    public List<Course> getActiveCoursesByCollege(UUID collegeId) {
        return courseRepository.findByCollegeIdAndIsActiveTrue(collegeId);
    }

    @Override
    @Transactional
    public CollegePreference addPreference(
            UUID caseId,
            UUID collegeId,
            UUID courseId,
            Integer preferenceOrder
    ) {
        CounsellingCase counsellingCase = getCaseById(caseId);
        College college = findCollegeOrThrow(collegeId);
        Course course = findCourseInCollegeOrThrow(courseId, college.getId());

        if (collegePreferenceRepository.existsByCounsellingCaseIdAndPreferenceOrder(caseId, preferenceOrder)) {
            throw new DuplicateResourceException(
                    "Preference order " + preferenceOrder + " already exists for counselling case"
            );
        }
        if (collegePreferenceRepository.existsByCounsellingCaseIdAndCollegeIdAndCourseId(
                caseId,
                collegeId,
                courseId
        )) {
            throw new DuplicateResourceException("College and course combination already added to preferences");
        }

        CollegePreference preference = CollegePreference.builder()
                .counsellingCase(counsellingCase)
                .college(college)
                .course(course)
                .preferenceOrder(preferenceOrder)
                .build();

        return collegePreferenceRepository.save(preference);
    }

    @Override
    public List<CollegePreference> getPreferencesByCase(UUID caseId) {
        return collegePreferenceRepository.findByCounsellingCaseIdOrderByPreferenceOrderAsc(caseId);
    }

    @Override
    @Transactional
    public Admission recordAdmission(RecordAdmissionRequest request) {
        CounsellingCase counsellingCase = getCaseById(request.counsellingCaseId());
        College college = findCollegeOrThrow(request.collegeId());
        Course course = findCourseInCollegeOrThrow(request.courseId(), college.getId());

        Admission admission = Admission.builder()
                .counsellingCase(counsellingCase)
                .college(college)
                .course(course)
                .admissionType(request.admissionType())
                .status(request.status())
                .allotmentRound(request.allotmentRound())
                .admissionFee(request.admissionFee())
                .admissionDate(request.admissionDate())
                .notes(request.notes())
                .build();

        Admission saved = admissionRepository.save(admission);

        notificationService.sendNotification(
                counsellingCase.getStudent().getUser().getId(),
                "Admission Update",
                "Seat update for " + college.getName() + " (" + course.getCourseName() + "): " + request.status(),
                NotificationType.ADMISSION,
                "ADMISSION",
                saved.getId()
        );

        return saved;
    }

    @Override
    @Transactional
    public Admission updateAdmissionStatus(UUID admissionId, AdmissionStatus status, String notes) {
        Admission admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Admission not found: " + admissionId));
        admission.setStatus(status);
        if (notes != null) {
            admission.setNotes(notes);
        }
        return admissionRepository.save(admission);
    }

    @Override
    public List<Admission> getAdmissionsByCase(UUID caseId) {
        return admissionRepository.findByCounsellingCaseIdOrderByCreatedAtDesc(caseId);
    }

    private College findCollegeOrThrow(UUID collegeId) {
        return collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found: " + collegeId));
    }

    private Course findCourseInCollegeOrThrow(UUID courseId, UUID collegeId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
        if (!course.getCollege().getId().equals(collegeId)) {
            throw new BusinessValidationException("Course does not belong to college: " + collegeId);
        }
        return course;
    }
}
