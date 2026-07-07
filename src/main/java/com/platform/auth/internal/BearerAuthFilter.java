package com.platform.auth.internal;

import com.platform.auth.api.AuthService;
import com.platform.auth.api.CurrentPrincipal;
import com.platform.auth.api.SessionStoreUnavailableException;
import com.platform.shared.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Resolves the {@code Authorization: Bearer <token>} header to a {@link CurrentPrincipal} and
 * binds it to both the Spring Security context (for method-security authorities) and the
 * {@link TenantContext} (for auditing and tenant filtering).
 *
 * <p>If the session store is unreachable the request is failed <b>closed</b> with 503 — a session
 * we cannot verify is never treated as valid (design 3.1, 15).
 */
class BearerAuthFilter extends OncePerRequestFilter {

    private static final String AUTHORITY_PREFIX = "PERM_";

    private final AuthService authService;

    BearerAuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        Optional<String> token = extractToken(request);
        if (token.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }

        CurrentPrincipal principal;
        try {
            Optional<CurrentPrincipal> resolved = authService.resolve(token.get());
            if (resolved.isEmpty()) {
                chain.doFilter(request, response); // invalid/expired → treated as unauthenticated
                return;
            }
            principal = resolved.get();
        } catch (SessionStoreUnavailableException e) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Session store unavailable");
            return;
        }

        try {
            bind(principal);
            chain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
            TenantContext.clear();
        }
    }

    private void bind(CurrentPrincipal principal) {
        List<GrantedAuthority> authorities = principal.permissions().stream()
                .map(p -> (GrantedAuthority) new SimpleGrantedAuthority(AUTHORITY_PREFIX + p.name()))
                .toList();
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        TenantContext.set(principal.organizationId(), principal.userId(), TenantContext.PrincipalType.USER);
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return Optional.of(header.substring("Bearer ".length()).trim());
        }
        return Optional.empty();
    }
}
