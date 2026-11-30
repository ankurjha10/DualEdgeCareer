package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateUserRequest;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.entity.enums.UserStatus;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public Users createUser(CreateUserRequest request) {
        if (usersRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }
        if (usersRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException("Phone already registered: " + request.phone());
        }
        Users user = Users.builder()
                .fullName(request.fullName())
                .email(request.email())
                .passwordHash(request.password())
                .role(request.role())
                .status(UserStatus.ACTIVE)
                .phone(request.phone())
                .build();
        return usersRepository.save(user);
    }

    @Override
    public Users getUserById(UUID userId) {
        return usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    @Override
    public Users getUserByEmail(String email) {
        return usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Override
    @Transactional
    public Users updateUserStatus(UUID userId, UserStatus status) {
        Users user = getUserById(userId);
        user.setStatus(status);
        return usersRepository.save(user);
    }

    @Override
    @Transactional
    public Users updateUserRole(UUID userId, UserRole role) {
        Users user = getUserById(userId);
        user.setRole(role);
        return usersRepository.save(user);
    }

    @Override
    public List<Users> getActiveUsersByRole(UserRole role) {
        return usersRepository.findByRoleAndStatus(role, UserStatus.ACTIVE);
    }
}
