package com.dualedge.career.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "mock_tests")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MockTest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @NotNull
    private String title;

    private String description;

    @NotNull
    private Integer durationMinutes;

    @NotNull
    private Integer totalQuestions;

    @NotNull
    private Integer totalMarks;

    @NotNull
    private Boolean isPaid;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
