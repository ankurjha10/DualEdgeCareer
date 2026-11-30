package com.dualedge.career.service;

import com.dualedge.career.dto.request.AddEnquiryFollowUpRequest;
import com.dualedge.career.dto.request.CreateEnquiryRequest;
import com.dualedge.career.dto.request.UpdateEnquiryStatusRequest;
import com.dualedge.career.entity.Enquiry;
import com.dualedge.career.entity.EnquiryFollowUp;
import com.dualedge.career.entity.enums.EnquiryStatus;

import java.util.List;
import java.util.UUID;

public interface EnquiryService {

    Enquiry createEnquiry(CreateEnquiryRequest request);

    Enquiry getEnquiryById(UUID enquiryId);

    List<Enquiry> getAllEnquiries();

    List<Enquiry> getEnquiriesByStatus(EnquiryStatus status);

    List<Enquiry> getEnquiriesByStaff(UUID staffId);

    List<Enquiry> getEnquiriesByConstituency(UUID constituencyId);

    List<Enquiry> getEnquiriesBySchool(UUID schoolId);

    Enquiry updateEnquiryStatus(UUID enquiryId, UpdateEnquiryStatusRequest request);

    EnquiryFollowUp addFollowUp(UUID enquiryId, AddEnquiryFollowUpRequest request);

    List<EnquiryFollowUp> getFollowUps(UUID enquiryId);
}
