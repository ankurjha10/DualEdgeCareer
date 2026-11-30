package com.dualedge.career.repository;

import com.dualedge.career.entity.MockTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MockTestRepository extends JpaRepository<MockTest, UUID> {

    List<MockTest> findByExamId(UUID examId);

    List<MockTest> findByIsPaid(Boolean isPaid);
}
