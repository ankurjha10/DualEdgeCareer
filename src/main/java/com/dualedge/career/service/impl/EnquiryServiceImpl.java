package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.AddEnquiryFollowUpRequest;
import com.dualedge.career.dto.request.CreateEnquiryRequest;
import com.dualedge.career.dto.request.UpdateEnquiryStatusRequest;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.Enquiry;
import com.dualedge.career.entity.EnquiryFollowUp;
import com.dualedge.career.entity.School;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.EnquiryStatus;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ConstituencyRepository;
import com.dualedge.career.repository.EnquiryFollowUpRepository;
import com.dualedge.career.repository.EnquiryRepository;
import com.dualedge.career.repository.SchoolRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.EnquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnquiryServiceImpl implements EnquiryService {

    private final EnquiryRepository enquiryRepository;
    private final EnquiryFollowUpRepository enquiryFollowUpRepository;
    private final ConstituencyRepository constituencyRepository;
    private final SchoolRepository schoolRepository;
    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public Enquiry createEnquiry(CreateEnquiryRequest request) {
        Constituency constituency = request.constituencyId() != null
                ? constituencyRepository.findById(request.constituencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Constituency not found: " + request.constituencyId()))
                : null;

        School school = request.schoolId() != null
                ? schoolRepository.findById(request.schoolId())
                .orElseThrow(() -> new ResourceNotFoundException("School not found: " + request.schoolId()))
                : null;

        Enquiry enquiry = Enquiry.builder()
                .studentName(request.studentName())
                .phone(request.phone())
                .email(request.email())
                .enquiryType(request.enquiryType())
                .targetExam(request.targetExam())
                .targetCollege(request.targetCollege())
                .targetCourse(request.targetCourse())
                .constituency(constituency)
                .school(school)
                .source(request.source() != null ? request.source() : "DIRECT_WALK_IN")
                .notes(request.notes())
                .status(EnquiryStatus.NEW)
                .build();

        return enquiryRepository.save(enquiry);
    }

    @Override
    public Enquiry getEnquiryById(UUID enquiryId) {
        return enquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new ResourceNotFoundException("Enquiry not found: " + enquiryId));
    }

    @Override
    public List<Enquiry> getAllEnquiries() {
        return enquiryRepository.findAll();
    }

    @Override
    public List<Enquiry> getEnquiriesByStatus(EnquiryStatus status) {
        return enquiryRepository.findByStatus(status);
    }

    @Override
    public List<Enquiry> getEnquiriesByStaff(UUID staffId) {
        return enquiryRepository.findByAssignedStaffId(staffId);
    }

    @Override
    public List<Enquiry> getEnquiriesByConstituency(UUID constituencyId) {
        return enquiryRepository.findByConstituencyId(constituencyId);
    }

    @Override
    public List<Enquiry> getEnquiriesBySchool(UUID schoolId) {
        return enquiryRepository.findBySchoolId(schoolId);
    }

    @Override
    @Transactional
    public Enquiry updateEnquiryStatus(UUID enquiryId, UpdateEnquiryStatusRequest request) {
        Enquiry enquiry = getEnquiryById(enquiryId);
        enquiry.setStatus(request.status());

        if (request.assignedStaffId() != null) {
            Users staff = usersRepository.findById(request.assignedStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + request.assignedStaffId()));
            enquiry.setAssignedStaff(staff);
        }

        if (request.notes() != null && !request.notes().isBlank()) {
            enquiry.setNotes(request.notes());
        }

        return enquiryRepository.save(enquiry);
    }

    @Override
    @Transactional
    public EnquiryFollowUp addFollowUp(UUID enquiryId, AddEnquiryFollowUpRequest request) {
        Enquiry enquiry = getEnquiryById(enquiryId);
        Users staff = usersRepository.findById(request.conductedByStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + request.conductedByStaffId()));

        EnquiryFollowUp followUp = EnquiryFollowUp.builder()
                .enquiry(enquiry)
                .notes(request.notes())
                .followUpDate(request.followUpDate())
                .nextFollowUpDate(request.nextFollowUpDate())
                .status(request.status())
                .conductedBy(staff)
                .build();

        enquiry.setStatus(request.status());
        enquiryRepository.save(enquiry);

        return enquiryFollowUpRepository.save(followUp);
    }

    @Override
    public List<EnquiryFollowUp> getFollowUps(UUID enquiryId) {
        return enquiryFollowUpRepository.findByEnquiryIdOrderByFollowUpDateDesc(enquiryId);
    }
}
