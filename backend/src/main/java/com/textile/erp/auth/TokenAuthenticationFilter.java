package com.textile.erp.auth;

import com.textile.erp.api.ApiException;
import com.textile.erp.api.ApiExceptionHandler;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private static final String ROLE_AUTHORITY_PREFIX = "ROLE_";
    private static final String PERMISSION_AUTHORITY_PREFIX = "PERM_";

    private final AuthService authService;
    private final ApiExceptionHandler apiExceptionHandler;

    public TokenAuthenticationFilter(AuthService authService, ApiExceptionHandler apiExceptionHandler) {
        this.authService = authService;
        this.apiExceptionHandler = apiExceptionHandler;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = authorization.substring("Bearer ".length()).trim();
        try {
            AuthenticatedUser authenticatedUser = authService.authenticateAccessToken(accessToken);
            Set<SimpleGrantedAuthority> authorities = new LinkedHashSet<>();
            authenticatedUser.roleCodes().stream()
                    .map(roleCode -> new SimpleGrantedAuthority(ROLE_AUTHORITY_PREFIX + roleCode))
                    .forEach(authorities::add);
            authenticatedUser.permissionCodes().stream()
                    .map(permissionCode -> new SimpleGrantedAuthority(PERMISSION_AUTHORITY_PREFIX + permissionCode))
                    .forEach(authorities::add);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    authenticatedUser,
                    null,
                    authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (ApiException exception) {
            SecurityContextHolder.clearContext();
            apiExceptionHandler.write(response, exception.status(), exception.code(), exception.getMessage());
        }
    }
}
