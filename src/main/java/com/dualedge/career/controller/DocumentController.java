package com.dualedge.career.controller;

import com.dualedge.career.dto.request.UploadDocumentRequest;
import com.dualedge.career.dto.request.VerifyDocumentRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.DocumentResponse;
import com.dualedge.career.entity.Document;
import com.dualedge.career.service.StudentApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final StudentApplicationService studentApplicationService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @Valid @RequestBody UploadDocumentRequest request
    ) {
        Document document = studentApplicationService.uploadDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Document uploaded successfully", DocumentResponse.from(document)));
    }

    @PatchMapping("/{documentId}/verify")
    public ResponseEntity<ApiResponse<DocumentResponse>> verifyDocument(
            @PathVariable UUID documentId,
            @Valid @RequestBody VerifyDocumentRequest request
    ) {
        Document document = studentApplicationService.verifyDocument(
                documentId,
                request.verifierUserId(),
                request.status(),
                request.rejectionReason()
        );
        return ResponseEntity.ok(ApiResponse.ok("Document verification status updated", DocumentResponse.from(document)));
    }
}
