package com.dualedge.career.repository;

import com.dualedge.career.entity.ProductAccess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductAccessRepository extends JpaRepository<ProductAccess, UUID> {

    List<ProductAccess> findByUserIdAndIsActiveTrue(UUID userId);

    Optional<ProductAccess> findByUserIdAndProductId(UUID userId, UUID productId);

    boolean existsByUserIdAndProductIdAndIsActiveTrue(UUID userId, UUID productId);
}
