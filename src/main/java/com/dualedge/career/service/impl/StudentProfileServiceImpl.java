package com.dualedge.career.service.impl;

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
    public StudentProfile createOrUpdateProfile(UUID userId, StudentProfile profileDetails) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseGet(() -> StudentProfile.builder().user(user).build());

        profile.setDateOfBirth(profileDetails.getDateOfBirth());
        profile.setGender(profileDetails.getGender());
        profile.setCategory(profileDetails.getCategory());
        profile.setFatherName(profileDetails.getFatherName());
        profile.setMotherName(profileDetails.getMotherName());
        profile.setAddress(profileDetails.getAddress());
        profile.setCity(profileDetails.getCity());
        profile.setState(profileDetails.getState());
        profile.setPincode(profileDetails.getPincode());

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
    public AcademicRecord addAcademicRecord(UUID studentId, AcademicRecord record) {
        StudentProfile student = getProfileById(studentId);
        record.setStudent(student);

        if (record.getPercentage() == null
                && record.getObtainedMarks() != null
                && record.getTotalMarks() != null) {
            if (record.getTotalMarks() <= 0) {
                throw new BusinessValidationException("Total marks must be greater than zero");
            }
            BigDecimal percentage = BigDecimal.valueOf(record.getObtainedMarks())
                    .multiply(HUNDRED)
                    .divide(BigDecimal.valueOf(record.getTotalMarks()), 2, RoundingMode.HALF_UP);
            record.setPercentage(percentage);
        }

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
