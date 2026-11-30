package com.dualedge.career.repository;

import com.dualedge.career.entity.EnquiryFollowUp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EnquiryFollowUpRepository extends JpaRepository<EnquiryFollowUp, UUID> {

    List<EnquiryFollowUp> findByEnquiryIdOrderByFollowUpDateDesc(UUID enquiryId);
}
