package com.queuems;

import com.queuems.dto.*;
import com.queuems.exception.BadRequestException;
import com.queuems.exception.UnauthorizedException;
import com.queuems.model.Token;
import com.queuems.model.TokenStatus;
import com.queuems.repository.TokenRepository;
import com.queuems.service.AdminAuthService;
import com.queuems.service.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    @Mock
    private TokenRepository tokenRepository;

    @Mock
    private AdminAuthService adminAuthService;

    @InjectMocks
    private TokenService tokenService;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        ReflectionTestUtils.setField(tokenService, "estimatedServiceTimeMinutes", 5);
    }

    @Test
    void testCreateToken_Success() {
        CreateTokenRequest request = new CreateTokenRequest("Jane Doe", "9876543210");
        Token savedToken = new Token(101L, "Jane Doe", "9876543210", TokenStatus.WAITING,
                "access123", LocalDateTime.now(), LocalDateTime.now());

        when(tokenRepository.create(any(Token.class))).thenReturn(savedToken);

        TokenResponse response = tokenService.createToken(request);

        assertNotNull(response);
        assertEquals(101L, response.getTokenId());
        assertEquals("Jane Doe", response.getCustomerName());
        assertEquals(TokenStatus.WAITING, response.getStatus());
        assertNotNull(response.getAccessToken());
    }

    @Test
    void testUpdateTokenStatus_ValidWorkflow() {
        Token token = new Token(1L, "John", "1234567890", TokenStatus.WAITING, "key", LocalDateTime.now(), LocalDateTime.now());
        when(tokenRepository.findById(1L)).thenReturn(Optional.of(token));
        when(tokenRepository.updateStatus(1L, TokenStatus.IN_PROGRESS)).thenReturn(true);

        TokenStatusUpdateRequest updateReq = new TokenStatusUpdateRequest("IN_PROGRESS");
        TokenResponse response = tokenService.updateTokenStatus(1L, updateReq, session);

        assertEquals(TokenStatus.IN_PROGRESS, response.getStatus());
        verify(tokenRepository).updateStatus(1L, TokenStatus.IN_PROGRESS);
    }

    @Test
    void testUpdateTokenStatus_InvalidTransition_ThrowsBadRequest() {
        // WAITING cannot jump straight to COMPLETED
        Token token = new Token(1L, "John", "1234567890", TokenStatus.WAITING, "key", LocalDateTime.now(), LocalDateTime.now());
        when(tokenRepository.findById(1L)).thenReturn(Optional.of(token));

        TokenStatusUpdateRequest updateReq = new TokenStatusUpdateRequest("COMPLETED");
        assertThrows(BadRequestException.class, () -> tokenService.updateTokenStatus(1L, updateReq, session));
    }

    @Test
    void testCalculateWaitingTime_WaitingCustomer() {
        Token token = new Token(5L, "Alice", "1234567890", TokenStatus.WAITING, "secretKey", LocalDateTime.now(), LocalDateTime.now());
        when(tokenRepository.findById(5L)).thenReturn(Optional.of(token));
        when(tokenRepository.countWaitingTokensAhead(5L)).thenReturn(3);
        when(tokenRepository.hasTokenInProgress()).thenReturn(true); // 3 waiting + 1 in progress = 4 ahead

        WaitingTimeResponse response = tokenService.calculateWaitingTime(5L, "secretKey", session);

        assertEquals(4, response.getCustomersAhead());
        assertEquals(20, response.getEstimatedWaitTimeMinutes()); // 4 * 5 = 20 minutes
    }

    @Test
    void testCalculateWaitingTime_InProgress() {
        Token token = new Token(2L, "Bob", "1234567890", TokenStatus.IN_PROGRESS, "key2", LocalDateTime.now(), LocalDateTime.now());
        when(tokenRepository.findById(2L)).thenReturn(Optional.of(token));

        WaitingTimeResponse response = tokenService.calculateWaitingTime(2L, "key2", session);

        assertEquals(0, response.getEstimatedWaitTimeMinutes());
        assertTrue(response.getStatusMessage().contains("currently being served"));
    }

    @Test
    void testCancelToken_OwnershipVerificationFailed_ThrowsUnauthorized() {
        Token token = new Token(1L, "Charlie", "1234567890", TokenStatus.WAITING, "correctKey", LocalDateTime.now(), LocalDateTime.now());
        when(tokenRepository.findById(1L)).thenReturn(Optional.of(token));
        when(adminAuthService.isAuthenticated(session)).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> tokenService.cancelToken(1L, "wrongKey", session));
    }

    @Test
    void testCancelToken_Success() {
        Token token = new Token(1L, "Charlie", "1234567890", TokenStatus.WAITING, "correctKey", LocalDateTime.now(), LocalDateTime.now());
        when(tokenRepository.findById(1L)).thenReturn(Optional.of(token));
        when(adminAuthService.isAuthenticated(session)).thenReturn(false);

        TokenResponse response = tokenService.cancelToken(1L, "correctKey", session);

        assertEquals(TokenStatus.CANCELLED, response.getStatus());
        verify(tokenRepository).updateStatus(1L, TokenStatus.CANCELLED);
    }
}
