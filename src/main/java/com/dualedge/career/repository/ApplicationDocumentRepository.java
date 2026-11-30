package com.dualedge.career.repository;

import com.dualedge.career.entity.ApplicationDocument;
import com.dualedge.career.entity.embeddable.ApplicationDocumentId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApplicationDocumentRepository extends JpaRepository<ApplicationDocument, ApplicationDocumentId> {

    List<ApplicationDocument> findByApplicationId(UUID applicationId);
}
