package com.dualedge.career.service;

import com.dualedge.career.entity.ApplicationService;

import java.util.List;
import java.util.UUID;

public interface ApplicationCatalogService {

    ApplicationService createService(UUID examId, ApplicationService applicationService);

    ApplicationService getServiceById(UUID serviceId);

    List<ApplicationService> getActiveServices();

    ApplicationService updateActiveStatus(UUID serviceId, boolean isActive);
}
