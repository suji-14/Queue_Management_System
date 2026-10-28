package com.queuems.service;

import com.queuems.dto.AdminLoginRequest;
import com.queuems.dto.AdminResponse;
import com.queuems.exception.UnauthorizedException;
import com.queuems.model.Admin;
import com.queuems.repository.AdminRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    public static final String SESSION_ADMIN_ID = "SESSION_ADMIN_ID";
    public static final String SESSION_ADMIN_USERNAME = "SESSION_ADMIN_USERNAME";

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAuthService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authenticates administrator credentials and creates an authenticated HTTP session.
     */
    public AdminResponse login(AdminLoginRequest request, HttpSession session) {
        Admin admin = adminRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        // Store session authentication state
        session.setAttribute(SESSION_ADMIN_ID, admin.getId());
        session.setAttribute(SESSION_ADMIN_USERNAME, admin.getUsername());

        return new AdminResponse(admin.getId(), admin.getUsername(), admin.getCreatedAt());
    }

    /**
     * Invalidates the current administrator session.
     */
    public void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Verifies if the request possesses an active administrator session.
     */
    public boolean isAuthenticated(HttpSession session) {
        return session != null && session.getAttribute(SESSION_ADMIN_ID) != null;
    }

    /**
     * Enforces admin authentication; throws UnauthorizedException if unauthenticated.
     */
    public void requireAdminAuthentication(HttpSession session) {
        if (!isAuthenticated(session)) {
            throw new UnauthorizedException("Administrative authentication required. Please log in.");
        }
    }

    /**
     * Retrieves the currently logged in administrator details.
     */
    public AdminResponse getCurrentAdmin(HttpSession session) {
        requireAdminAuthentication(session);
        Long adminId = (Long) session.getAttribute(SESSION_ADMIN_ID);
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new UnauthorizedException("Session invalid or user not found"));
        return new AdminResponse(admin.getId(), admin.getUsername(), admin.getCreatedAt());
    }
}
