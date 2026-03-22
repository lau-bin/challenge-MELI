package com.hackerrank.sample.infra;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Profile("dev")
public class DevAdminAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() == null
                && !isPublicPath(request)) {

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            "dev-admin",
                            null,
                            AuthorityUtils.createAuthorityList("ROLE_ADMIN")
                    );

            authentication.setDetails(new DevUserPrincipal(
                    "dev-admin-id",
                    "dev-admin",
                    "dev@example.local"
            ));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            MDC.put("userId", "dev-admin-id");
            MDC.put("username", "dev-admin");
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("userId");
            MDC.remove("username");
        }
    }

    private boolean isPublicPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/public/")
                || path.equals("/actuator/health")
                || path.equals("/actuator/info")
                || path.startsWith("/h2-console/");
    }

    public record DevUserPrincipal(
            String userId,
            String username,
            String email
    ) {}
}