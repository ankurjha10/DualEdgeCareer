package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateConstituencyRequest;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.enums.ConstituencyType;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ConstituencyRepository;
import com.dualedge.career.service.ConstituencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConstituencyServiceImpl implements ConstituencyService {

    private final ConstituencyRepository constituencyRepository;

    @Override
    @Transactional
    public Constituency createConstituency(CreateConstituencyRequest request) {
        if (constituencyRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Constituency code already exists: " + request.code());
        }
        Constituency constituency = Constituency.builder()
                .name(request.name())
                .code(request.code())
                .constituencyType(request.constituencyType())
                .state(request.state() != null && !request.state().isBlank() ? request.state() : "Delhi")
                .district(request.district())
                .isActive(true)
                .build();
        return constituencyRepository.save(constituency);
    }

    @Override
    public Constituency getConstituencyById(UUID id) {
        return constituencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Constituency not found: " + id));
    }

    @Override
    public List<Constituency> getActiveConstituencies() {
        return constituencyRepository.findByIsActiveTrue();
    }

    @Override
    public List<Constituency> getConstituenciesByType(ConstituencyType type) {
        return constituencyRepository.findByConstituencyTypeAndIsActiveTrue(type);
    }
}
