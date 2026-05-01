package com.gateway.service;

import com.gateway.model.ApiUser;
import com.gateway.repository.ApiUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Authentication Service
 */
public class AuthServiceTest {

    @Mock
    private ApiUserRepository apiUserRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        passwordEncoder = new BCryptPasswordEncoder();
    }

    @Test
    public void testAuthenticate_ValidCredentials() {
        // Arrange
        String username = "testuser";
        String password = "password123";
        String hashedPassword = passwordEncoder.encode(password);

        ApiUser user = ApiUser.builder()
                .username(username)
                .password(hashedPassword)
                .active(true)
                .build();

        when(apiUserRepository.findByUsername(username))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken(username))
                .thenReturn("mock-jwt-token");

        // Act
        Optional<String> result = authService.authenticate(username, password);

        // Assert
        assertTrue(result.isPresent());
        verify(apiUserRepository, times(1)).save(any());
    }

    @Test
    public void testAuthenticate_InvalidPassword() {
        // Arrange
        String username = "testuser";
        String password = "wrongpassword";
        String hashedPassword = passwordEncoder.encode("correctpassword");

        ApiUser user = ApiUser.builder()
                .username(username)
                .password(hashedPassword)
                .active(true)
                .build();

        when(apiUserRepository.findByUsername(username))
                .thenReturn(Optional.of(user));

        // Act
        Optional<String> result = authService.authenticate(username, password);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testAuthenticate_UserNotFound() {
        // Arrange
        String username = "nonexistent";
        String password = "password";

        when(apiUserRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        // Act
        Optional<String> result = authService.authenticate(username, password);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testRegisterUser_Success() {
        // Arrange
        String username = "newuser";
        String password = "password123";
        String email = "newuser@example.com";

        when(apiUserRepository.findByUsername(username))
                .thenReturn(Optional.empty());
        when(apiUserRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApiUser result = authService.registerUser(username, password, email);

        // Assert
        assertNotNull(result);
        assertEquals(username, result.getUsername());
        assertEquals(email, result.getEmail());
        assertTrue(result.isActive());
    }

    @Test
    public void testRegisterUser_UserAlreadyExists() {
        // Arrange
        String username = "existinguser";

        ApiUser existingUser = ApiUser.builder()
                .username(username)
                .build();

        when(apiUserRepository.findByUsername(username))
                .thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            authService.registerUser(username, "password", "email@example.com");
        });
    }
}
