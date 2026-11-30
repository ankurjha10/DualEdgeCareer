package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.AddAcademicRecordRequest;
import com.dualedge.career.dto.request.UpsertStudentProfileRequest;
import com.dualedge.career.entity.AcademicRecord;
import com.dualedge.career.entity.StudentProfile;
import com.dualedge.career.entity.Users;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.exception.UnauthorizedActionException;
import com.dualedge.career.repository.AcademicRecordRepository;
import com.dualedge.career.repository.StudentProfileRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.StudentProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentProfileServiceImpl implements StudentProfileService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final StudentProfileRepository studentProfileRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public StudentProfile createOrUpdateProfile(UUID userId, UpsertStudentProfileRequest request) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseGet(() -> StudentProfile.builder().user(user).build());

        profile.setDateOfBirth(request.dateOfBirth());
        profile.setGender(request.gender());
        profile.setCategory(request.category());
        profile.setFatherName(request.fatherName());
        profile.setMotherName(request.motherName());
        profile.setAddress(request.address());
        profile.setCity(request.city());
        profile.setState(request.state());
        profile.setPincode(request.pincode());

        return studentProfileRepository.save(profile);
    }

    @Override
    public StudentProfile getProfileById(UUID studentId) {
        return studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found: " + studentId));
    }

    @Override
    public StudentProfile getProfileByUserId(UUID userId) {
        return studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user: " + userId));
    }

    @Override
    @Transactional
    public AcademicRecord addAcademicRecord(UUID studentId, AddAcademicRecordRequest request) {
        StudentProfile student = getProfileById(studentId);
        BigDecimal percentage = request.percentage();

        if (percentage == null && request.obtainedMarks() != null && request.totalMarks() != null) {
            if (request.totalMarks() <= 0) {
                throw new BusinessValidationException("Total marks must be greater than zero");
            }
            percentage = BigDecimal.valueOf(request.obtainedMarks())
                    .multiply(HUNDRED)
                    .divide(BigDecimal.valueOf(request.totalMarks()), 2, RoundingMode.HALF_UP);
        }

        AcademicRecord record = AcademicRecord.builder()
                .student(student)
                .academicLevel(request.academicLevel())
                .schoolName(request.schoolName())
                .boardName(request.boardName())
                .passingYear(request.passingYear())
                .totalMarks(request.totalMarks())
                .obtainedMarks(request.obtainedMarks())
                .percentage(percentage)
                .build();

        return academicRecordRepository.save(record);
    }

    @Override
    public List<AcademicRecord> getAcademicRecords(UUID studentId) {
        return academicRecordRepository.findByStudentIdOrderByPassingYearDesc(studentId);
    }

    @Override
    @Transactional
    public void deleteAcademicRecord(UUID studentId, UUID recordId) {
        AcademicRecord record = academicRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic record not found: " + recordId));
        if (!record.getStudent().getId().equals(studentId)) {
            throw new UnauthorizedActionException("Academic record does not belong to student: " + studentId);
        }
        academicRecordRepository.delete(record);
    }
}
