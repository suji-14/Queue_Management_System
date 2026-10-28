package com.queuems.controller;

import com.queuems.dto.AdminLoginRequest;
import com.queuems.dto.AdminResponse;
import com.queuems.dto.ApiResponse;
import com.queuems.service.AdminAuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    /**
     * Authenticate Administrator and establish session.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AdminResponse>> login(
            @Valid @RequestBody AdminLoginRequest request,
            HttpSession session) {
        AdminResponse response = adminAuthService.login(request, session);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    /**
     * Invalidate administrator session.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpSession session) {
        adminAuthService.logout(session);
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully", null));
    }

    /**
     * Verify administrator session status.
     */
    @GetMapping("/session")
    public ResponseEntity<ApiResponse<AdminResponse>> getSession(HttpSession session) {
        AdminResponse response = adminAuthService.getCurrentAdmin(session);
        return ResponseEntity.ok(ApiResponse.ok("Session is active", response));
    }
}
