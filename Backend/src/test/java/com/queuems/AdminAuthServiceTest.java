package com.queuems;

import com.queuems.dto.AdminLoginRequest;
import com.queuems.dto.AdminResponse;
import com.queuems.exception.UnauthorizedException;
import com.queuems.model.Admin;
import com.queuems.repository.AdminRepository;
import com.queuems.service.AdminAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminAuthServiceTest {

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AdminAuthService adminAuthService;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        adminAuthService = new AdminAuthService(adminRepository, passwordEncoder);
        session = new MockHttpSession();
    }

    @Test
    void testLogin_Success() {
        Admin admin = new Admin(1L, "admin", "$2a$10$hashedPassword", LocalDateTime.now());
        when(adminRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("admin123", "$2a$10$hashedPassword")).thenReturn(true);

        AdminLoginRequest request = new AdminLoginRequest("admin", "admin123");
        AdminResponse response = adminAuthService.login(request, session);

        assertNotNull(response);
        assertEquals("admin", response.getUsername());
        assertEquals(1L, session.getAttribute(AdminAuthService.SESSION_ADMIN_ID));
        assertEquals("admin", session.getAttribute(AdminAuthService.SESSION_ADMIN_USERNAME));
        assertTrue(adminAuthService.isAuthenticated(session));
    }

    @Test
    void testLogin_InvalidPassword_ThrowsUnauthorized() {
        Admin admin = new Admin(1L, "admin", "$2a$10$hashedPassword", LocalDateTime.now());
        when(adminRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("wrongpass", "$2a$10$hashedPassword")).thenReturn(false);

        AdminLoginRequest request = new AdminLoginRequest("admin", "wrongpass");
        assertThrows(UnauthorizedException.class, () -> adminAuthService.login(request, session));
        assertFalse(adminAuthService.isAuthenticated(session));
    }

    @Test
    void testLogin_UserNotFound_ThrowsUnauthorized() {
        when(adminRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        AdminLoginRequest request = new AdminLoginRequest("unknown", "admin123");
        assertThrows(UnauthorizedException.class, () -> adminAuthService.login(request, session));
    }

    @Test
    void testLogout_InvalidatesSession() {
        session.setAttribute(AdminAuthService.SESSION_ADMIN_ID, 1L);
        adminAuthService.logout(session);
        assertTrue(session.isInvalid());
    }

    @Test
    void testRequireAdminAuthentication_UnauthenticatedThrows() {
        assertThrows(UnauthorizedException.class, () -> adminAuthService.requireAdminAuthentication(session));
    }
}
