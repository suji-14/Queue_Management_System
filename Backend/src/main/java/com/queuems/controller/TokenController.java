package com.queuems.controller;

import com.queuems.dto.*;
import com.queuems.service.TokenService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tokens")
public class TokenController {

    private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    /**
     * Customer: Create a new queue token.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TokenResponse>> createToken(@Valid @RequestBody CreateTokenRequest request) {
        TokenResponse response = tokenService.createToken(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Token generated successfully", response));
    }

    /**
     * Administrator: View all tokens.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TokenResponse>>> getAllTokens(HttpSession session) {
        List<TokenResponse> list = tokenService.getAllTokens(session);
        return ResponseEntity.ok(ApiResponse.ok("Tokens retrieved successfully", list));
    }

    /**
     * Public: View active queue (WAITING and IN_PROGRESS).
     */
    @GetMapping("/queue")
    public ResponseEntity<ApiResponse<List<QueueDisplayItem>>> getActiveQueue() {
        List<QueueDisplayItem> queue = tokenService.getActiveQueue();
        return ResponseEntity.ok(ApiResponse.ok("Active queue retrieved", queue));
    }

    /**
     * Customer / Admin: Retrieve specific token details.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TokenResponse>> getTokenById(
            @PathVariable("id") Long id,
            @RequestParam(value = "accessToken", required = false) String accessTokenParam,
            @RequestHeader(value = "X-Access-Token", required = false) String accessTokenHeader,
            HttpSession session) {
        String tokenKey = (accessTokenHeader != null && !accessTokenHeader.trim().isEmpty())
                ? accessTokenHeader
                : accessTokenParam;

        TokenResponse response = tokenService.getTokenById(id, tokenKey, session);
        return ResponseEntity.ok(ApiResponse.ok("Token retrieved successfully", response));
    }

    /**
     * Customer / Admin: Calculate estimated waiting time.
     */
    @GetMapping("/{id}/waiting-time")
    public ResponseEntity<ApiResponse<WaitingTimeResponse>> getWaitingTime(
            @PathVariable("id") Long id,
            @RequestParam(value = "accessToken", required = false) String accessTokenParam,
            @RequestHeader(value = "X-Access-Token", required = false) String accessTokenHeader,
            HttpSession session) {
        String tokenKey = (accessTokenHeader != null && !accessTokenHeader.trim().isEmpty())
                ? accessTokenHeader
                : accessTokenParam;

        WaitingTimeResponse response = tokenService.calculateWaitingTime(id, tokenKey, session);
        return ResponseEntity.ok(ApiResponse.ok("Waiting time calculated", response));
    }

    /**
     * Administrator: Update token status (WAITING -> IN_PROGRESS -> COMPLETED, or CANCELLED).
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TokenResponse>> updateTokenStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody TokenStatusUpdateRequest request,
            HttpSession session) {
        TokenResponse response = tokenService.updateTokenStatus(id, request, session);
        return ResponseEntity.ok(ApiResponse.ok("Token status updated successfully", response));
    }

    /**
     * Customer / Administrator: Cancel token.
     * Retains record in database with CANCELLED status.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<TokenResponse>> cancelToken(
            @PathVariable("id") Long id,
            @RequestParam(value = "accessToken", required = false) String accessTokenParam,
            @RequestHeader(value = "X-Access-Token", required = false) String accessTokenHeader,
            HttpSession session) {
        String tokenKey = (accessTokenHeader != null && !accessTokenHeader.trim().isEmpty())
                ? accessTokenHeader
                : accessTokenParam;

        TokenResponse response = tokenService.cancelToken(id, tokenKey, session);
        return ResponseEntity.ok(ApiResponse.ok("Token cancelled successfully", response));
    }
}
