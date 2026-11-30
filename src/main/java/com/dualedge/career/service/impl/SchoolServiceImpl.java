package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateSchoolRequest;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.School;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ConstituencyRepository;
import com.dualedge.career.repository.SchoolRepository;
import com.dualedge.career.service.SchoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SchoolServiceImpl implements SchoolService {

    private final SchoolRepository schoolRepository;
    private final ConstituencyRepository constituencyRepository;

    @Override
    @Transactional
    public School createSchool(CreateSchoolRequest request) {
        Constituency constituency = constituencyRepository.findById(request.constituencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Constituency not found: " + request.constituencyId()));

        if (request.code() != null && !request.code().isBlank() && schoolRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("School code already exists: " + request.code());
        }

        School school = School.builder()
                .name(request.name())
                .code(request.code())
                .constituency(constituency)
                .board(request.board())
                .address(request.address())
                .contactPerson(request.contactPerson())
                .contactPhone(request.contactPhone())
                .contactEmail(request.contactEmail())
                .isActive(true)
                .build();

        return schoolRepository.save(school);
    }

    @Override
    public School getSchoolById(UUID id) {
        return schoolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School not found: " + id));
    }

    @Override
    public List<School> getSchoolsByConstituency(UUID constituencyId) {
        return schoolRepository.findByConstituencyIdAndIsActiveTrue(constituencyId);
    }

    @Override
    public List<School> getActiveSchools() {
        return schoolRepository.findByIsActiveTrue();
    }
}
