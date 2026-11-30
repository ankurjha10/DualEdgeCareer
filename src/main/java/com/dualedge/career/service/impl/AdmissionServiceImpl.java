package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.RecordAdmissionRequest;
import com.dualedge.career.dto.request.UpdateAdmissionStatusRequest;
import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.College;
import com.dualedge.career.entity.Course;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.AdmissionStatus;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.AdmissionRepository;
import com.dualedge.career.repository.CollegeRepository;
import com.dualedge.career.repository.CourseRepository;
import com.dualedge.career.repository.StudentProfileRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.AdmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdmissionServiceImpl implements AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CollegeRepository collegeRepository;
    private final CourseRepository courseRepository;
    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public Admission recordAdmission(RecordAdmissionRequest request) {
        StudentProfile student = studentProfileRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found: " + request.studentId()));

        College college = collegeRepository.findById(request.collegeId())
                .orElseThrow(() -> new ResourceNotFoundException("College not found: " + request.collegeId()));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.courseId()));

        if (!course.getCollege().getId().equals(college.getId())) {
            throw new BusinessValidationException("Course does not belong to the selected college");
        }

        Users assignedStaff = request.assignedStaffId() != null
                ? usersRepository.findById(request.assignedStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + request.assignedStaffId()))
                : null;

        Admission admission = Admission.builder()
                .student(student)
                .college(college)
                .course(course)
                .assignedStaff(assignedStaff)
                .admissionType(request.admissionType())
                .status(AdmissionStatus.ENQUIRY)
                .admissionFee(request.admissionFee())
                .admissionDate(request.admissionDate())
                .notes(request.notes())
                .build();

        return admissionRepository.save(admission);
    }

    @Override
    public Admission getAdmissionById(UUID admissionId) {
        return admissionRepository.findById(admissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Admission not found: " + admissionId));
    }

    @Override
    public List<Admission> getAllAdmissions() {
        return admissionRepository.findAll();
    }

    @Override
    public List<Admission> getAdmissionsByStudent(UUID studentId) {
        return admissionRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Override
    public List<Admission> getAdmissionsByCollege(UUID collegeId) {
        return admissionRepository.findByCollegeIdOrderByCreatedAtDesc(collegeId);
    }

    @Override
    public List<Admission> getAdmissionsByStaff(UUID staffId) {
        return admissionRepository.findByAssignedStaffId(staffId);
    }

    @Override
    public List<Admission> getAdmissionsByStatus(AdmissionStatus status) {
        return admissionRepository.findByStatus(status);
    }

    @Override
    @Transactional
    public Admission updateAdmissionStatus(UUID admissionId, UpdateAdmissionStatusRequest request) {
        Admission admission = getAdmissionById(admissionId);
        admission.setStatus(request.status());
        if (request.notes() != null && !request.notes().isBlank()) {
            admission.setNotes(request.notes());
        }
        return admissionRepository.save(admission);
    }

    @Override
    @Transactional
    public Admission assignStaff(UUID admissionId, UUID staffId) {
        Admission admission = getAdmissionById(admissionId);
        Users staff = usersRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + staffId));
        admission.setAssignedStaff(staff);
        return admissionRepository.save(admission);
    }
}
