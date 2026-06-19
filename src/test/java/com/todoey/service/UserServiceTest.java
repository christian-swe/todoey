package com.todoey.service;

import com.todoey.model.User;
import com.todoey.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * UserServiceTest — unit tests for UserServiceImpl using Mockito.
 * Verifies user registration, lookup, and security (password encoding).
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@todoey.com");
        testUser.setPassword("$2a$10$encodedHash");
        testUser.setRole("ROLE_USER");
    }

    // -------------------------------------------------------------------------
    // registerUser
    // -------------------------------------------------------------------------

    @Test
    void registerUser_savesUserWithEncodedPassword() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@todoey.com")).thenReturn(false);
        when(passwordEncoder.encode("plainPassword")).thenReturn("$2a$10$encoded");

        userService.registerUser("newuser", "new@todoey.com", "plainPassword");

        verify(passwordEncoder, times(1)).encode("plainPassword");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerUser_throwsException_whenUsernameAlreadyExists() {
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("testuser", "other@email.com", "password"),
                "Should throw when username is taken");
    }

    @Test
    void registerUser_throwsException_whenEmailAlreadyExists() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@todoey.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("newuser", "test@todoey.com", "password"),
                "Should throw when email is already registered");
    }

    @Test
    void registerUser_neverStoresPlainPassword() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");

        userService.registerUser("user1", "user1@test.com", "myPlainPass");

        // Verify encode was called (plain password was not stored directly)
        verify(passwordEncoder, times(1)).encode("myPlainPass");
    }

    // -------------------------------------------------------------------------
    // findByUsername
    // -------------------------------------------------------------------------

    @Test
    void findByUsername_returnsUser_whenExists() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        User found = userService.findByUsername("testuser");

        assertNotNull(found);
        assertEquals("testuser", found.getUsername());
    }

    @Test
    void findByUsername_throwsException_whenNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userService.findByUsername("ghost"));
    }

    // -------------------------------------------------------------------------
    // usernameExists / emailExists
    // -------------------------------------------------------------------------

    @Test
    void usernameExists_returnsTrue_whenTaken() {
        when(userRepository.existsByUsername("testuser")).thenReturn(true);
        assertTrue(userService.usernameExists("testuser"));
    }

    @Test
    void usernameExists_returnsFalse_whenAvailable() {
        when(userRepository.existsByUsername("available")).thenReturn(false);
        assertFalse(userService.usernameExists("available"));
    }

    @Test
    void emailExists_returnsTrue_whenRegistered() {
        when(userRepository.existsByEmail("test@todoey.com")).thenReturn(true);
        assertTrue(userService.emailExists("test@todoey.com"));
    }

    // -------------------------------------------------------------------------
    // loadUserByUsername (Spring Security)
    // -------------------------------------------------------------------------

    @Test
    void loadUserByUsername_returnsUserDetails_whenExists() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        var userDetails = userService.loadUserByUsername("testuser");

        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
    }

    @Test
    void loadUserByUsername_throwsUsernameNotFoundException_whenNotFound() {
        when(userRepository.findByUsername("nobody")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userService.loadUserByUsername("nobody"));
    }
}
