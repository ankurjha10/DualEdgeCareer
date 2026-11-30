package com.dualedge.career.entity;

import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.entity.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    private String fullName;

    @Column(unique = true)
    @Email(message = "Please provide a valid  email address")
    @NotBlank
    private String email;

    @NotNull
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @NotNull
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @NotNull
    private UserStatus status;

    @Column(unique = true)
    @NotBlank
    private String phone;

    @OneToOne(mappedBy = "user")
    private StudentProfile studentProfile;

    @CreationTimestamp
    @NotNull
    private Instant createdAt;

    @UpdateTimestamp
    @NotNull
    private Instant updatedAt;
}
