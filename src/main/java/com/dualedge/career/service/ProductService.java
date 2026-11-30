package com.dualedge.career.service;

import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.ProductAccess;
import com.dualedge.career.entity.ProductFile;
import com.dualedge.career.entity.enums.ProductType;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    Product createProduct(UUID examId, UUID subjectId, UUID mockTestId, Product product);

    Product getProductById(UUID productId);

    List<Product> getActiveProducts(ProductType productType);

    ProductFile addProductFile(UUID productId, ProductFile file);

    List<ProductFile> getProductFiles(UUID productId);

    boolean hasActiveAccess(UUID userId, UUID productId);

    List<ProductAccess> getActiveAccessByUser(UUID userId);
}
