package com.queuems.service;

import com.queuems.dto.*;
import com.queuems.exception.BadRequestException;
import com.queuems.exception.ResourceNotFoundException;
import com.queuems.exception.UnauthorizedException;
import com.queuems.model.Token;
import com.queuems.model.TokenStatus;
import com.queuems.repository.TokenRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TokenService {

    private final TokenRepository tokenRepository;
    private final AdminAuthService adminAuthService;

    @Value("${queue.estimated-service-time-minutes:5}")
    private int estimatedServiceTimeMinutes;

    public TokenService(TokenRepository tokenRepository, AdminAuthService adminAuthService) {
        this.tokenRepository = tokenRepository;
        this.adminAuthService = adminAuthService;
    }

    /**
     * Customer Token Generation.
     * Generates a unique access token for ownership verification.
     */
    public TokenResponse createToken(CreateTokenRequest request) {
        Token token = new Token();
        token.setCustomerName(request.getCustomerName().trim());
        token.setPhoneNumber(request.getPhoneNumber().trim());
        token.setStatus(TokenStatus.WAITING);
        // Generate secure 32-character random access token
        token.setAccessToken(UUID.randomUUID().toString().replace("-", ""));

        Token createdToken = tokenRepository.create(token);
        // Return full response including accessToken so customer dashboard can store it securely
        return TokenResponse.fromEntity(createdToken, true);
    }

    /**
     * Admin view of all tokens. Protected by admin session check.
     */
    public List<TokenResponse> getAllTokens(HttpSession session) {
        adminAuthService.requireAdminAuthentication(session);
        return tokenRepository.findAll().stream()
                .map(token -> TokenResponse.fromEntity(token, false))
                .collect(Collectors.toList());
    }

    /**
     * Public Active Queue Display.
     * Displays only WAITING and IN_PROGRESS tokens in ascending order.
     * Masks customer name and omits phone numbers for security and privacy.
     */
    public List<QueueDisplayItem> getActiveQueue() {
        List<Token> activeTokens = tokenRepository.findActiveQueue();
        List<QueueDisplayItem> displayList = new ArrayList<>();

        int position = 1;
        for (Token token : activeTokens) {
            String maskedName = maskName(token.getCustomerName());
            displayList.add(new QueueDisplayItem(
                    token.getTokenId(),
                    token.getStatus(),
                    position++,
                    maskedName
            ));
        }
        return displayList;
    }

    /**
     * Retrieve token details.
     * Authorized if caller is an Admin OR provides the matching customer accessToken.
     */
    public TokenResponse getTokenById(Long tokenId, String accessToken, HttpSession session) {
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found with ID: " + tokenId));

        verifyTokenAccess(token, accessToken, session);
        boolean isAdmin = adminAuthService.isAuthenticated(session);
        return TokenResponse.fromEntity(token, !isAdmin);
    }

    /**
     * Update Token Status (Admin Only).
     * Validates transition workflow:
     * WAITING -> IN_PROGRESS -> COMPLETED (or CANCELLED).
     */
    public TokenResponse updateTokenStatus(Long tokenId, TokenStatusUpdateRequest request, HttpSession session) {
        adminAuthService.requireAdminAuthentication(session);

        if (!TokenStatus.isValid(request.getStatus())) {
            throw new BadRequestException("Invalid status value: " + request.getStatus());
        }

        TokenStatus newStatus = TokenStatus.fromString(request.getStatus());

        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found with ID: " + tokenId));

        TokenStatus currentStatus = token.getStatus();

        // Enforce valid state transitions
        if (currentStatus == TokenStatus.COMPLETED) {
            throw new BadRequestException("Cannot update status of an already COMPLETED token");
        }
        if (currentStatus == TokenStatus.CANCELLED) {
            throw new BadRequestException("Cannot update status of a CANCELLED token");
        }

        if (currentStatus == TokenStatus.WAITING) {
            if (newStatus != TokenStatus.IN_PROGRESS && newStatus != TokenStatus.CANCELLED) {
                throw new BadRequestException("Waiting token can only transition to IN_PROGRESS or CANCELLED");
            }
        } else if (currentStatus == TokenStatus.IN_PROGRESS) {
            if (newStatus != TokenStatus.COMPLETED && newStatus != TokenStatus.CANCELLED) {
                throw new BadRequestException("In-progress token can only transition to COMPLETED or CANCELLED");
            }
        }

        tokenRepository.updateStatus(tokenId, newStatus);
        token.setStatus(newStatus);
        return TokenResponse.fromEntity(token, false);
    }

    /**
     * Cancel Token.
     * Retains the record in the database, setting its status to CANCELLED.
     * Authorized for Admin or verified customer token owner.
     */
    public TokenResponse cancelToken(Long tokenId, String accessToken, HttpSession session) {
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found with ID: " + tokenId));

        verifyTokenAccess(token, accessToken, session);

        if (token.getStatus() == TokenStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel an already COMPLETED token");
        }

        if (token.getStatus() != TokenStatus.CANCELLED) {
            tokenRepository.updateStatus(tokenId, TokenStatus.CANCELLED);
            token.setStatus(TokenStatus.CANCELLED);
        }

        boolean isAdmin = adminAuthService.isAuthenticated(session);
        return TokenResponse.fromEntity(token, !isAdmin);
    }

    /**
     * Calculates Waiting Time for a customer token.
     * Formula:
     * Number of Active Customers Ahead * Estimated Service Time Per Customer.
     */
    public WaitingTimeResponse calculateWaitingTime(Long tokenId, String accessToken, HttpSession session) {
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found with ID: " + tokenId));

        verifyTokenAccess(token, accessToken, session);

        TokenStatus status = token.getStatus();
        String disclaimer = "Estimated waiting time is calculated based on "
                + estimatedServiceTimeMinutes + " minutes per customer and may vary.";

        if (status == TokenStatus.IN_PROGRESS) {
            return new WaitingTimeResponse(tokenId, status, 0, estimatedServiceTimeMinutes, 0,
                    "It is your turn! You are currently being served at the counter.", disclaimer);
        }

        if (status == TokenStatus.COMPLETED) {
            return new WaitingTimeResponse(tokenId, status, 0, estimatedServiceTimeMinutes, 0,
                    "Your token has been completed. Thank you for your visit!", disclaimer);
        }

        if (status == TokenStatus.CANCELLED) {
            return new WaitingTimeResponse(tokenId, status, 0, estimatedServiceTimeMinutes, 0,
                    "This token was cancelled and is no longer in the active queue.", disclaimer);
        }

        // WAITING status:
        int waitingAhead = tokenRepository.countWaitingTokensAhead(tokenId);
        boolean inProgress = tokenRepository.hasTokenInProgress();
        int totalAhead = waitingAhead + (inProgress ? 1 : 0);

        int estimatedMinutes = Math.max(0, totalAhead * estimatedServiceTimeMinutes);

        String message;
        if (totalAhead == 0) {
            message = "You are next in line! Please be ready.";
        } else {
            message = "There " + (totalAhead == 1 ? "is 1 customer" : "are " + totalAhead + " customers")
                    + " ahead of you.";
        }

        return new WaitingTimeResponse(
                tokenId,
                status,
                totalAhead,
                estimatedServiceTimeMinutes,
                estimatedMinutes,
                message,
                disclaimer
        );
    }

    /**
     * Security Check: Ensures the caller is either an authenticated admin
     * OR owns this token matching its unique accessToken.
     */
    private void verifyTokenAccess(Token token, String accessToken, HttpSession session) {
        if (adminAuthService.isAuthenticated(session)) {
            return; // Authenticated admin has access
        }

        if (accessToken == null || accessToken.trim().isEmpty() ||
                !token.getAccessToken().equalsIgnoreCase(accessToken.trim())) {
            throw new UnauthorizedException("You are not authorized to view or modify this token.");
        }
    }

    /**
     * Masks customer name for privacy in public displays (e.g. "Jane Doe" -> "J*** D**").
     */
    private String maskName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "Customer";
        String[] parts = fullName.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p.length() <= 1) {
                sb.append(p);
            } else {
                sb.append(p.charAt(0)).append("***");
            }
            if (i < parts.length - 1) sb.append(" ");
        }
        return sb.toString();
    }
}
