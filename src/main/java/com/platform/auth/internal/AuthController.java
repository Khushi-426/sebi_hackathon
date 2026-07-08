package com.platform.auth.internal;

import com.platform.auth.api.AuthService;
import com.platform.auth.api.AuthenticationException;
import com.platform.auth.api.CurrentPrincipal;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code /api/v1/auth/**} — login and logout. */
@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AuthService authService;
    private final LoginRateLimiter loginRateLimiter;

    AuthController(AuthService authService, LoginRateLimiter loginRateLimiter) {
        this.authService = authService;
        this.loginRateLimiter = loginRateLimiter;
    }

    @Operation(summary = "Login", description = "Authenticates a user and returns a bearer token.")
    @PostMapping("/login")
    LoginResponse login(@RequestBody @jakarta.validation.Valid LoginRequest request, jakarta.servlet.http.HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        loginRateLimiter.checkLimit(clientIp, request.email());

        AuthService.IssuedSession session =
                authService.authenticate(request.email(), request.password(), request.totpCode());
        CurrentPrincipal p = session.principal();
        return new LoginResponse(session.token(), p.userId(), p.organizationId(), p.email());
    }

    @Operation(summary = "Logout", description = "Revokes the current bearer token.")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@RequestHeader("Authorization") String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            authService.revoke(authorization.substring("Bearer ".length()).trim());
        }
    }

    /** Generic 401 for every authentication failure — never leak which factor failed. */
    @org.springframework.web.bind.annotation.ExceptionHandler(AuthenticationException.class)
    ResponseEntity<Void> onAuthFailure() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(RateLimitExceededException.class)
    ResponseEntity<String> onRateLimit(RateLimitExceededException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ex.getMessage());
    }

    @Schema(description = "Request payload for login")
    record LoginRequest(
            @Schema(description = "User's email address", example = "user@example.com") @Email @NotBlank String email,
            @Schema(description = "User's password") @NotBlank String password,
            @Schema(description = "Time-based one-time password code") String totpCode) {
    }

    @Schema(description = "Response payload after successful login")
    record LoginResponse(
            @Schema(description = "Bearer token for subsequent API calls") String token,
            @Schema(description = "User ID") UUID userId,
            @Schema(description = "Organization ID") UUID organizationId,
            @Schema(description = "User's email address") String email) {
    }
}
