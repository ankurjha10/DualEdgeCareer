package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateApplicationServiceRequest;
import com.dualedge.career.dto.request.UpdateActiveStatusRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.ApplicationServiceResponse;
import com.dualedge.career.entity.ApplicationService;
import com.dualedge.career.service.ApplicationCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/application-services")
@RequiredArgsConstructor
public class ApplicationCatalogController {

    private final ApplicationCatalogService applicationCatalogService;

    @PostMapping
    public ResponseEntity<ApiResponse<ApplicationServiceResponse>> createService(
            @Valid @RequestBody CreateApplicationServiceRequest request
    ) {
        ApplicationService service = applicationCatalogService.createService(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application service created successfully", ApplicationServiceResponse.from(service)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationServiceResponse>> getServiceById(@PathVariable UUID id) {
        ApplicationService service = applicationCatalogService.getServiceById(id);
        return ResponseEntity.ok(ApiResponse.ok(ApplicationServiceResponse.from(service)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ApplicationServiceResponse>>> getActiveServices() {
        List<ApplicationServiceResponse> responses = applicationCatalogService.getActiveServices()
                .stream()
                .map(ApplicationServiceResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ApplicationServiceResponse>> updateActiveStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateActiveStatusRequest request
    ) {
        ApplicationService service = applicationCatalogService.updateActiveStatus(id, request.isActive());
        return ResponseEntity.ok(ApiResponse.ok("Status updated", ApplicationServiceResponse.from(service)));
    }
}
