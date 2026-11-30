package com.dualedge.career.controller;

import com.dualedge.career.dto.request.AddProductFileRequest;
import com.dualedge.career.dto.request.CreateProductRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.ProductAccessResponse;
import com.dualedge.career.dto.response.ProductFileResponse;
import com.dualedge.career.dto.response.ProductResponse;
import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.ProductFile;
import com.dualedge.career.entity.enums.ProductType;
import com.dualedge.career.service.ProductService;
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
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request
    ) {
        Product product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created successfully", ProductResponse.from(product)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable UUID id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.ok(ProductResponse.from(product)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getActiveProducts(
            @RequestParam(required = false) ProductType productType
    ) {
        List<ProductResponse> responses = productService.getActiveProducts(productType)
                .stream()
                .map(ProductResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{id}/files")
    public ResponseEntity<ApiResponse<ProductFileResponse>> addProductFile(
            @PathVariable UUID id,
            @Valid @RequestBody AddProductFileRequest request
    ) {
        ProductFile file = productService.addProductFile(id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product file added", ProductFileResponse.from(file)));
    }

    @GetMapping("/{id}/files")
    public ResponseEntity<ApiResponse<List<ProductFileResponse>>> getProductFiles(@PathVariable UUID id) {
        List<ProductFileResponse> responses = productService.getProductFiles(id)
                .stream()
                .map(ProductFileResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @GetMapping("/{id}/has-access")
    public ResponseEntity<ApiResponse<Boolean>> hasAccess(
            @PathVariable UUID id,
            @RequestParam UUID userId
    ) {
        boolean hasAccess = productService.hasActiveAccess(userId, id);
        return ResponseEntity.ok(ApiResponse.ok(hasAccess));
    }

    @GetMapping("/access/user/{userId}")
    public ResponseEntity<ApiResponse<List<ProductAccessResponse>>> getActiveAccessByUser(@PathVariable UUID userId) {
        List<ProductAccessResponse> responses = productService.getActiveAccessByUser(userId)
                .stream()
                .map(ProductAccessResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
