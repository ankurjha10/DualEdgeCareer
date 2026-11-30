package com.dualedge.career.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "academic_records")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AcademicRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @NotNull
    private String academicLevel;

    private String schoolName;

    private String boardName;

    private Integer passingYear;

    private Integer totalMarks;

    private Integer obtainedMarks;

    @Column(precision = 5, scale = 2)
    private BigDecimal percentage;

    @CreationTimestamp
    private Instant createdAt;
}
