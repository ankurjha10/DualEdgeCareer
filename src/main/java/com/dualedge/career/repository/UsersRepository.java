package com.dualedge.career.repository;

import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.entity.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsersRepository extends JpaRepository<Users, UUID> {

    Optional<Users> findByEmail(String email);

    Optional<Users> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    List<Users> findByRoleAndStatus(UserRole role, UserStatus status);
}
