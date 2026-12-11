package com.civicconnect.controller;

import com.civicconnect.dto.Dtos.RegisterRequest;
import com.civicconnect.entity.Role;
import com.civicconnect.entity.User;
import com.civicconnect.exception.ApiException;
import com.civicconnect.repository.UserRepository;
import com.civicconnect.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final JwtService jwt = mock(JwtService.class);
    private final AuthController controller = new AuthController(users, encoder, jwt);

    @Test
    @SuppressWarnings("null")
    void registrationNormalizesEmailHashesPasswordAndAssignsCitizenRole() {
        when(users.existsByEmail("new.citizen@example.test")).thenReturn(false);
        when(encoder.encode("SecurePass123")).thenReturn("$2a$test-hash");
        when(jwt.generate("new.citizen@example.test", "CITIZEN")).thenReturn("test-token");
        when(users.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        var response = controller.register(new RegisterRequest(
            "  New Citizen  ", " New.Citizen@Example.Test ", "SecurePass123", " 555 "
        ));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        var body = Objects.requireNonNull(response.getBody());
        assertEquals("new.citizen@example.test", body.email());
        assertEquals(Role.CITIZEN, body.role());
        var saved = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals("New Citizen", saved.getValue().getName());
        assertEquals("555", saved.getValue().getPhone());
        assertEquals("$2a$test-hash", saved.getValue().getPassword());
        verify(encoder).encode("SecurePass123");
    }

    @Test
    @SuppressWarnings("null")
    void registrationRejectsDuplicateEmailWithConflict() {
        when(users.existsByEmail("existing@example.test")).thenReturn(true);

        ApiException error = assertThrows(ApiException.class, () ->
            controller.register(new RegisterRequest(
                "Existing Citizen", "existing@example.test", "SecurePass123", null
            ))
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals("Email already registered", error.getMessage());
        verify(users, never()).save(any(User.class));
    }
}
