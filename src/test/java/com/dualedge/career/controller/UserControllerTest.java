package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateUserRequest;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.UserRole;
import com.dualedge.career.entity.enums.UserStatus;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.exception.GlobalExceptionHandler;
import com.dualedge.career.exception.ResourceNotFoundException;
import com.dualedge.career.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void createUserReturns201AndEnvelopedResponse() throws Exception {
        UUID userId = UUID.randomUUID();
        Users user = Users.builder()
                .id(userId)
                .fullName("Ankur Sharma")
                .email("ankur@example.com")
                .role(UserRole.STUDENT)
                .status(UserStatus.ACTIVE)
                .phone("9876543210")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(userService.createUser(any(CreateUserRequest.class))).thenReturn(user);

        String json = """
                {
                    "fullName": "Ankur Sharma",
                    "email": "ankur@example.com",
                    "password": "Password@123",
                    "role": "STUDENT",
                    "phone": "9876543210"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(userId.toString()))
                .andExpect(jsonPath("$.data.email").value("ankur@example.com"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    void createUserReturns400WhenValidationFails() throws Exception {
        String invalidJson = """
                {
                    "fullName": "",
                    "email": "invalid-email",
                    "password": "",
                    "role": null,
                    "phone": ""
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.fullName").exists());
    }

    @Test
    void getUserByIdReturns404WhenNotFound() throws Exception {
        UUID randomId = UUID.randomUUID();
        when(userService.getUserById(randomId))
                .thenThrow(new ResourceNotFoundException("User not found: " + randomId));

        mockMvc.perform(get("/api/v1/users/{id}", randomId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found: " + randomId));
    }

    @Test
    void createUserReturns409WhenDuplicateEmail() throws Exception {
        when(userService.createUser(any(CreateUserRequest.class)))
                .thenThrow(new DuplicateResourceException("Email already registered: test@example.com"));

        String json = """
                {
                    "fullName": "Duplicate User",
                    "email": "test@example.com",
                    "password": "Password@123",
                    "role": "STUDENT",
                    "phone": "9999999999"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email already registered: test@example.com"));
    }
}
