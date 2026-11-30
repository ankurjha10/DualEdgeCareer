package com.dualedge.career.service;

import com.dualedge.career.dto.request.AssignStaffConstituencyRequest;
import com.dualedge.career.entity.StaffConstituency;

import java.util.List;
import java.util.UUID;

public interface StaffConstituencyService {

    StaffConstituency assignStaffToConstituency(AssignStaffConstituencyRequest request);

    List<StaffConstituency> getConstituenciesByStaff(UUID staffId);

    List<StaffConstituency> getStaffByConstituency(UUID constituencyId);

    boolean hasAccess(UUID staffId, UUID constituencyId);

    void removeAssignment(UUID staffId, UUID constituencyId);
}
