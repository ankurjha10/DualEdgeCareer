package com.dualedge.career.repository;

import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.enums.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    List<Product> findByIsActiveTrue();

    List<Product> findByProductTypeAndIsActiveTrue(ProductType productType);

    List<Product> findByExamIdAndIsActiveTrue(UUID examId);

    Optional<Product> findByMockTestIdAndIsActiveTrue(UUID mockTestId);
}
