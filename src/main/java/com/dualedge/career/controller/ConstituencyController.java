package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateConstituencyRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.ConstituencyResponse;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.enums.ConstituencyType;
import com.dualedge.career.service.ConstituencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/constituencies")
@RequiredArgsConstructor
public class ConstituencyController {

    private final ConstituencyService constituencyService;

    @PostMapping
    public ResponseEntity<ApiResponse<ConstituencyResponse>> createConstituency(
            @Valid @RequestBody CreateConstituencyRequest request
    ) {
        Constituency constituency = constituencyService.createConstituency(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Constituency created successfully", ConstituencyResponse.from(constituency)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConstituencyResponse>> getConstituencyById(@PathVariable UUID id) {
        Constituency constituency = constituencyService.getConstituencyById(id);
        return ResponseEntity.ok(ApiResponse.ok(ConstituencyResponse.from(constituency)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConstituencyResponse>>> getActiveConstituencies(
            @RequestParam(required = false) ConstituencyType type
    ) {
        List<Constituency> constituencies = (type != null)
                ? constituencyService.getConstituenciesByType(type)
                : constituencyService.getActiveConstituencies();

        List<ConstituencyResponse> responses = constituencies.stream()
                .map(ConstituencyResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
