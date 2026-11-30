package com.dualedge.career.repository;

import com.dualedge.career.entity.Enquiry;
import com.dualedge.career.entity.enums.EnquiryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EnquiryRepository extends JpaRepository<Enquiry, UUID> {

    List<Enquiry> findByStatus(EnquiryStatus status);

    List<Enquiry> findByAssignedStaffId(UUID assignedStaffId);

    List<Enquiry> findByConstituencyId(UUID constituencyId);

    List<Enquiry> findBySchoolId(UUID schoolId);
}
