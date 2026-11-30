package com.dualedge.career.service;

import com.dualedge.career.entity.CounsellingService;

import java.util.List;
import java.util.UUID;

public interface CounsellingCatalogService {

    CounsellingService createService(CounsellingService counsellingService);

    CounsellingService getServiceById(UUID serviceId);

    List<CounsellingService> getActiveServices();

    CounsellingService updateActiveStatus(UUID serviceId, boolean isActive);
}
