package com.dualedge.career.service.impl;

import com.dualedge.career.entity.CounsellingService;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.CounsellingServiceRepository;
import com.dualedge.career.service.CounsellingCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CounsellingCatalogServiceImpl implements CounsellingCatalogService {

    private final CounsellingServiceRepository counsellingServiceRepository;

    @Override
    @Transactional
    public CounsellingService createService(CounsellingService counsellingService) {
        if (counsellingServiceRepository.existsByServiceCode(counsellingService.getServiceCode())) {
            throw new DuplicateResourceException(
                    "Counselling service code already exists: " + counsellingService.getServiceCode()
            );
        }
        if (counsellingService.getGstPercentage() == null) {
            counsellingService.setGstPercentage(BigDecimal.ZERO);
        }
        if (counsellingService.getIsActive() == null) {
            counsellingService.setIsActive(true);
        }
        return counsellingServiceRepository.save(counsellingService);
    }

    @Override
    public CounsellingService getServiceById(UUID serviceId) {
        return counsellingServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Counselling service not found: " + serviceId));
    }

    @Override
    public List<CounsellingService> getActiveServices() {
        return counsellingServiceRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional
    public CounsellingService updateActiveStatus(UUID serviceId, boolean isActive) {
        CounsellingService service = getServiceById(serviceId);
        service.setIsActive(isActive);
        return counsellingServiceRepository.save(service);
    }
}
