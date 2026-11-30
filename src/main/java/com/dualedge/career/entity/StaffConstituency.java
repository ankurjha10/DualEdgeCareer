package com.dualedge.career.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "staff_constituencies",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_staff_constituency",
                        columnNames = {"staff_id", "constituency_id"}
                )
        },
        indexes = {
                @Index(name = "idx_staff_constituencies_staff_id", columnList = "staff_id"),
                @Index(name = "idx_staff_constituencies_constituency_id", columnList = "constituency_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffConstituency {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Users staff;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constituency_id", nullable = false)
    private Constituency constituency;

    @NotNull
    @Builder.Default
    @Column(name = "can_view", nullable = false)
    private Boolean canView = true;

    @NotNull
    @Builder.Default
    @Column(name = "can_add", nullable = false)
    private Boolean canAdd = true;

    @NotNull
    @Builder.Default
    @Column(name = "can_edit", nullable = false)
    private Boolean canEdit = true;

    @NotNull
    @Builder.Default
    @Column(name = "can_delete", nullable = false)
    private Boolean canDelete = false;

    @NotNull
    @Builder.Default
    @Column(name = "can_export", nullable = false)
    private Boolean canExport = false;

    @CreationTimestamp
    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;
}
