package com.dualedge.career.service.impl;

import com.dualedge.career.entity.ApplicationService;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ApplicationServiceRepository;
import com.dualedge.career.repository.ExamRepository;
import com.dualedge.career.service.ApplicationCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationCatalogServiceImpl implements ApplicationCatalogService {

    private final ApplicationServiceRepository applicationServiceRepository;
    private final ExamRepository examRepository;

    @Override
    @Transactional
    public ApplicationService createService(UUID examId, ApplicationService applicationService) {
        if (applicationServiceRepository.existsByServiceCode(applicationService.getServiceCode())) {
            throw new DuplicateResourceException(
                    "Application service code already exists: " + applicationService.getServiceCode()
            );
        }
        if (examId != null) {
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));
            applicationService.setExam(exam);
        }
        if (applicationService.getIsActive() == null) {
            applicationService.setIsActive(true);
        }
        return applicationServiceRepository.save(applicationService);
    }

    @Override
    public ApplicationService getServiceById(UUID serviceId) {
        return applicationServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Application service not found: " + serviceId));
    }

    @Override
    public List<ApplicationService> getActiveServices() {
        return applicationServiceRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional
    public ApplicationService updateActiveStatus(UUID serviceId, boolean isActive) {
        ApplicationService service = getServiceById(serviceId);
        service.setIsActive(isActive);
        return applicationServiceRepository.save(service);
    }
}
