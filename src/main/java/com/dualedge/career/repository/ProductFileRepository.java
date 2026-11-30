package com.dualedge.career.repository;

import com.dualedge.career.entity.ProductFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductFileRepository extends JpaRepository<ProductFile, UUID> {

    List<ProductFile> findByProductIdOrderByDisplayOrderAsc(UUID productId);
}
