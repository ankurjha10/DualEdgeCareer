package com.dualedge.career.entity;

import com.dualedge.career.entity.enums.EnquiryStatus;
import com.dualedge.career.entity.enums.EnquiryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "enquiries",
        indexes = {
                @Index(name = "idx_enquiries_status", columnList = "status"),
                @Index(name = "idx_enquiries_staff_id", columnList = "assigned_staff_id"),
                @Index(name = "idx_enquiries_constituency_id", columnList = "constituency_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(name = "student_name", nullable = false, length = 150)
    private String studentName;

    @NotBlank
    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    @Column(name = "email", length = 150)
    private String email;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "enquiry_type", nullable = false, length = 40)
    private EnquiryType enquiryType;

    @Column(name = "target_exam", length = 100)
    private String targetExam;

    @Column(name = "target_college", length = 200)
    private String targetCollege;

    @Column(name = "target_course", length = 150)
    private String targetCourse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constituency_id")
    private Constituency constituency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id")
    private School school;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_staff_id")
    private Users assignedStaff;

    @NotNull
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private EnquiryStatus status = EnquiryStatus.NEW;

    @Column(name = "source", length = 100)
    private String source;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
