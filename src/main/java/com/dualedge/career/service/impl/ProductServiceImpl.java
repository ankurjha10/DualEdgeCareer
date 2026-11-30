package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.AddProductFileRequest;
import com.dualedge.career.dto.request.CreateProductRequest;
import com.dualedge.career.entity.Exam;
import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.ProductAccess;
import com.dualedge.career.entity.ProductFile;
import com.dualedge.career.entity.Subject;
import com.dualedge.career.entity.enums.ProductType;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.ExamRepository;
import com.dualedge.career.repository.MockTestRepository;
import com.dualedge.career.repository.ProductAccessRepository;
import com.dualedge.career.repository.ProductFileRepository;
import com.dualedge.career.repository.ProductRepository;
import com.dualedge.career.repository.SubjectRepository;
import com.dualedge.career.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductFileRepository productFileRepository;
    private final ProductAccessRepository productAccessRepository;
    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;
    private final MockTestRepository mockTestRepository;

    @Override
    @Transactional
    public Product createProduct(CreateProductRequest request) {
        Exam exam = request.examId() != null
                ? examRepository.findById(request.examId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + request.examId()))
                : null;
        Subject subject = request.subjectId() != null
                ? subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + request.subjectId()))
                : null;
        MockTest mockTest = request.mockTestId() != null
                ? mockTestRepository.findById(request.mockTestId())
                .orElseThrow(() -> new ResourceNotFoundException("MockTest not found: " + request.mockTestId()))
                : null;

        Product product = Product.builder()
                .exam(exam)
                .subject(subject)
                .mockTest(mockTest)
                .name(request.name())
                .description(request.description())
                .productType(request.productType())
                .price(request.price())
                .discountedPrice(request.discountedPrice())
                .gstPercentage(request.gstPercentage() != null ? request.gstPercentage() : BigDecimal.ZERO)
                .isActive(true)
                .build();

        return productRepository.save(product);
    }

    @Override
    public Product getProductById(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
    }

    @Override
    public List<Product> getActiveProducts(ProductType productType) {
        if (productType == null) {
            return productRepository.findByIsActiveTrue();
        }
        return productRepository.findByProductTypeAndIsActiveTrue(productType);
    }

    @Override
    @Transactional
    public ProductFile addProductFile(UUID productId, AddProductFileRequest request) {
        Product product = getProductById(productId);
        ProductFile file = ProductFile.builder()
                .product(product)
                .fileName(request.fileName())
                .storageKey(request.storageKey())
                .fileSizeBytes(request.fileSizeBytes())
                .mimeType(request.mimeType())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .isPreview(Boolean.TRUE.equals(request.isPreview()))
                .build();
        return productFileRepository.save(file);
    }

    @Override
    public List<ProductFile> getProductFiles(UUID productId) {
        return productFileRepository.findByProductIdOrderByDisplayOrderAsc(productId);
    }

    @Override
    public boolean hasActiveAccess(UUID userId, UUID productId) {
        return productAccessRepository.findByUserIdAndProductId(userId, productId)
                .filter(access -> Boolean.TRUE.equals(access.getIsActive()))
                .filter(access -> access.getAccessExpiresAt() == null
                        || access.getAccessExpiresAt().isAfter(Instant.now()))
                .isPresent();
    }

    @Override
    public List<ProductAccess> getActiveAccessByUser(UUID userId) {
        Instant now = Instant.now();
        return productAccessRepository.findByUserIdAndIsActiveTrue(userId).stream()
                .filter(access -> access.getAccessExpiresAt() == null
                        || access.getAccessExpiresAt().isAfter(now))
                .toList();
    }
}
