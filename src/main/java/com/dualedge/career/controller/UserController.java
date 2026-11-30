package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateUserRequest;
import com.dualedge.career.dto.request.UpdateUserRoleRequest;
import com.dualedge.career.dto.request.UpdateUserStatusRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.UserResponse;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        Users created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User created successfully", UserResponse.from(created)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable UUID id) {
        Users user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.ok(UserResponse.from(user)));
    }

    @GetMapping("/by-email")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByEmail(@RequestParam String email) {
        Users user = userService.getUserByEmail(email);
        return ResponseEntity.ok(ApiResponse.ok(UserResponse.from(user)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        Users user = userService.updateUserStatus(id, request.status());
        return ResponseEntity.ok(ApiResponse.ok("User status updated", UserResponse.from(user)));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRoleRequest request
    ) {
        Users user = userService.updateUserRole(id, request.role());
        return ResponseEntity.ok(ApiResponse.ok("User role updated", UserResponse.from(user)));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getActiveUsersByRole(@PathVariable UserRole role) {
        List<UserResponse> responses = userService.getActiveUsersByRole(role)
                .stream()
                .map(UserResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }
}
