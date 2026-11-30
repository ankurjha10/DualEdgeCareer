package com.dualedge.career.service;

import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.entity.enums.UserStatus;

import java.util.List;
import java.util.UUID;

public interface UserService {

    Users createUser(Users user);

    Users getUserById(UUID userId);

    Users getUserByEmail(String email);

    Users updateUserStatus(UUID userId, UserStatus status);

    Users updateUserRole(UUID userId, UserRole role);

    List<Users> getActiveUsersByRole(UserRole role);
}
