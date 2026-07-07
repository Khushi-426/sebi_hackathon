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

/** {@code /api/v1/auth/**} — login and logout. */
@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AuthService authService;

    AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    LoginResponse login(@RequestBody @jakarta.validation.Valid LoginRequest request) {
        AuthService.IssuedSession session =
                authService.authenticate(request.email(), request.password(), request.totpCode());
        CurrentPrincipal p = session.principal();
        return new LoginResponse(session.token(), p.userId(), p.organizationId(), p.email());
    }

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

    record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password,
            String totpCode) {
    }

    record LoginResponse(String token, UUID userId, UUID organizationId, String email) {
    }
}
