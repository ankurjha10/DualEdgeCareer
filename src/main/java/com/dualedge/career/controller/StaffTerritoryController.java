package com.dualedge.career.controller;

import com.dualedge.career.dto.request.AssignStaffConstituencyRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.StaffConstituencyResponse;
import com.dualedge.career.entity.StaffConstituency;
import com.dualedge.career.service.StaffConstituencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff-territories")
@RequiredArgsConstructor
public class StaffTerritoryController {

    private final StaffConstituencyService staffConstituencyService;

    @PostMapping
    public ResponseEntity<ApiResponse<StaffConstituencyResponse>> assignStaffToConstituency(
            @Valid @RequestBody AssignStaffConstituencyRequest request
    ) {
        StaffConstituency assignment = staffConstituencyService.assignStaffToConstituency(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Staff assigned to constituency successfully", StaffConstituencyResponse.from(assignment)));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<ApiResponse<List<StaffConstituencyResponse>>> getConstituenciesByStaff(
            @PathVariable UUID staffId
    ) {
        List<StaffConstituencyResponse> responses = staffConstituencyService.getConstituenciesByStaff(staffId)
                .stream()
                .map(StaffConstituencyResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @GetMapping("/constituency/{constituencyId}")
    public ResponseEntity<ApiResponse<List<StaffConstituencyResponse>>> getStaffByConstituency(
            @PathVariable UUID constituencyId
    ) {
        List<StaffConstituencyResponse> responses = staffConstituencyService.getStaffByConstituency(constituencyId)
                .stream()
                .map(StaffConstituencyResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @DeleteMapping("/staff/{staffId}/constituency/{constituencyId}")
    public ResponseEntity<ApiResponse<Void>> removeAssignment(
            @PathVariable UUID staffId,
            @PathVariable UUID constituencyId
    ) {
        staffConstituencyService.removeAssignment(staffId, constituencyId);
        return ResponseEntity.ok(ApiResponse.ok("Assignment removed successfully", null));
    }
}
