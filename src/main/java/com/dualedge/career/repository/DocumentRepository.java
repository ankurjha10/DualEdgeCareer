package com.dualedge.career.repository;

import com.dualedge.career.entity.Document;
import com.dualedge.career.entity.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByStudentIdOrderByUploadedAtDesc(UUID studentId);

    List<Document> findByStudentIdAndDocumentType(UUID studentId, DocumentType documentType);
}
