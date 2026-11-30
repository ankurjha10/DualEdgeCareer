package com.dualedge.career.controller;

import com.dualedge.career.dto.request.AddEnquiryFollowUpRequest;
import com.dualedge.career.dto.request.CreateEnquiryRequest;
import com.dualedge.career.dto.request.UpdateEnquiryStatusRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.EnquiryFollowUpResponse;
import com.dualedge.career.dto.response.EnquiryResponse;
import com.dualedge.career.entity.Enquiry;
import com.dualedge.career.entity.EnquiryFollowUp;
import com.dualedge.career.entity.enums.EnquiryStatus;
import com.dualedge.career.service.EnquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/enquiries")
@RequiredArgsConstructor
public class EnquiryController {

    private final EnquiryService enquiryService;

    @PostMapping
    public ResponseEntity<ApiResponse<EnquiryResponse>> createEnquiry(
            @Valid @RequestBody CreateEnquiryRequest request
    ) {
        Enquiry enquiry = enquiryService.createEnquiry(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Enquiry registered successfully", EnquiryResponse.from(enquiry)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnquiryResponse>> getEnquiryById(@PathVariable UUID id) {
        Enquiry enquiry = enquiryService.getEnquiryById(id);
        return ResponseEntity.ok(ApiResponse.ok(EnquiryResponse.from(enquiry)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EnquiryResponse>>> getEnquiries(
            @RequestParam(required = false) EnquiryStatus status,
            @RequestParam(required = false) UUID staffId,
            @RequestParam(required = false) UUID constituencyId,
            @RequestParam(required = false) UUID schoolId
    ) {
        List<Enquiry> enquiries;
        if (status != null) {
            enquiries = enquiryService.getEnquiriesByStatus(status);
        } else if (staffId != null) {
            enquiries = enquiryService.getEnquiriesByStaff(staffId);
        } else if (constituencyId != null) {
            enquiries = enquiryService.getEnquiriesByConstituency(constituencyId);
        } else if (schoolId != null) {
            enquiries = enquiryService.getEnquiriesBySchool(schoolId);
        } else {
            enquiries = enquiryService.getAllEnquiries();
        }

        List<EnquiryResponse> responses = enquiries.stream()
                .map(EnquiryResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EnquiryResponse>> updateEnquiryStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEnquiryStatusRequest request
    ) {
        Enquiry enquiry = enquiryService.updateEnquiryStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Enquiry status updated", EnquiryResponse.from(enquiry)));
    }

    @PostMapping("/{id}/follow-ups")
    public ResponseEntity<ApiResponse<EnquiryFollowUpResponse>> addFollowUp(
            @PathVariable UUID id,
            @Valid @RequestBody AddEnquiryFollowUpRequest request
    ) {
        EnquiryFollowUp followUp = enquiryService.addFollowUp(id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Follow-up logged successfully", EnquiryFollowUpResponse.from(followUp)));
    }

    @GetMapping("/{id}/follow-ups")
    public ResponseEntity<ApiResponse<List<EnquiryFollowUpResponse>>> getFollowUps(@PathVariable UUID id) {
        List<EnquiryFollowUpResponse> responses = enquiryService.getFollowUps(id)
                .stream()
                .map(EnquiryFollowUpResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
