package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.AssignStaffConstituencyRequest;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.StaffConstituency;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ConstituencyRepository;
import com.dualedge.career.repository.StaffConstituencyRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.StaffConstituencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StaffConstituencyServiceImpl implements StaffConstituencyService {

    private final StaffConstituencyRepository staffConstituencyRepository;
    private final UsersRepository usersRepository;
    private final ConstituencyRepository constituencyRepository;

    @Override
    @Transactional
    public StaffConstituency assignStaffToConstituency(AssignStaffConstituencyRequest request) {
        Users staff = usersRepository.findById(request.staffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff user not found: " + request.staffId()));

        if (staff.getRole() != UserRole.STAFF && staff.getRole() != UserRole.ADMIN) {
            throw new BusinessValidationException("Assigned user must have STAFF or ADMIN role");
        }

        Constituency constituency = constituencyRepository.findById(request.constituencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Constituency not found: " + request.constituencyId()));

        if (staffConstituencyRepository.existsByStaffIdAndConstituencyId(request.staffId(), request.constituencyId())) {
            throw new DuplicateResourceException("Staff is already assigned to this constituency");
        }

        StaffConstituency mapping = StaffConstituency.builder()
                .staff(staff)
                .constituency(constituency)
                .canView(request.canView() != null ? request.canView() : true)
                .canAdd(request.canAdd() != null ? request.canAdd() : true)
                .canEdit(request.canEdit() != null ? request.canEdit() : true)
                .canDelete(request.canDelete() != null ? request.canDelete() : false)
                .canExport(request.canExport() != null ? request.canExport() : false)
                .build();

        return staffConstituencyRepository.save(mapping);
    }

    @Override
    public List<StaffConstituency> getConstituenciesByStaff(UUID staffId) {
        return staffConstituencyRepository.findByStaffId(staffId);
    }

    @Override
    public List<StaffConstituency> getStaffByConstituency(UUID constituencyId) {
        return staffConstituencyRepository.findByConstituencyId(constituencyId);
    }

    @Override
    public boolean hasAccess(UUID staffId, UUID constituencyId) {
        Users user = usersRepository.findById(staffId).orElse(null);
        if (user != null && user.getRole() == UserRole.ADMIN) {
            return true;
        }
        return staffConstituencyRepository.findByStaffIdAndConstituencyId(staffId, constituencyId)
                .map(StaffConstituency::getCanView)
                .orElse(false);
    }

    @Override
    @Transactional
    public void removeAssignment(UUID staffId, UUID constituencyId) {
        StaffConstituency mapping = staffConstituencyRepository.findByStaffIdAndConstituencyId(staffId, constituencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff assignment not found"));
        staffConstituencyRepository.delete(mapping);
    }
}
