package com.hackerrank.sample.infra;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Profile("!dev")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthenticationConverter,
            TraceIdFilter traceIdFilter
    ) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.getWriter().write("""
                                    {"error":"unauthorized","message":"Authentication is required"}
                                    """);
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write("""
                                    {"error":"forbidden","message":"You do not have permission to access this resource"}
                                    """);
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().hasRole(Constants.getADMIN_ROLE())
                )
                .addFilterBefore(traceIdFilter, AnonymousAuthenticationFilter.class)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                );

        return http.build();
    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {
        return jwt -> {
            Set<String> authorities = new LinkedHashSet<>();

            authorities.addAll(extractRealmRoles(jwt));
            authorities.addAll(extractResourceRoles(jwt));
            authorities.addAll(extractScopeAuthorities(jwt));

            List<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();

            String principalName = resolvePrincipalName(jwt);

            return new JwtAuthenticationToken(jwt, grantedAuthorities, principalName);
        };
    }

    private Collection<String> extractRealmRoles(Jwt jwt) {
        Object claim = jwt.getClaim("realm_access");
        if (!(claim instanceof Map<?, ?> realmAccess)) {
            return List.of();
        }

        Object roles = realmAccess.get("roles");
        if (!(roles instanceof Collection<?> roleCollection)) {
            return List.of();
        }

        List<String> result = new ArrayList<>();
        for (Object role : roleCollection) {
            if (role instanceof String roleName && !roleName.isBlank()) {
                result.add(toRoleAuthority(roleName));
            }
        }
        return result;
    }

    private Collection<String> extractResourceRoles(Jwt jwt) {
        Object claim = jwt.getClaim("resource_access");
        if (!(claim instanceof Map<?, ?> resourceAccess)) {
            return List.of();
        }

        List<String> result = new ArrayList<>();

        for (Object clientValue : resourceAccess.values()) {
            if (!(clientValue instanceof Map<?, ?> clientMap)) {
                continue;
            }

            Object roles = clientMap.get("roles");
            if (!(roles instanceof Collection<?> roleCollection)) {
                continue;
            }

            for (Object role : roleCollection) {
                if (role instanceof String roleName && !roleName.isBlank()) {
                    result.add(toRoleAuthority(roleName));
                }
            }
        }

        return result;
    }

    private Collection<String> extractScopeAuthorities(Jwt jwt) {
        Set<String> result = new LinkedHashSet<>();

        Object scope = jwt.getClaims().get("scope");
        if (scope instanceof String scopeString && !scopeString.isBlank()) {
            for (String item : scopeString.split("\\s+")) {
                if (!item.isBlank()) {
                    result.add("SCOPE_" + item);
                }
            }
        }

        Object scp = jwt.getClaims().get("scp");
        if (scp instanceof Collection<?> scopeCollection) {
            for (Object item : scopeCollection) {
                if (item instanceof String scopeValue && !scopeValue.isBlank()) {
                    result.add("SCOPE_" + scopeValue);
                }
            }
        }

        return result;
    }

    private String resolvePrincipalName(Jwt jwt) {
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        if (preferredUsername != null && !preferredUsername.isBlank()) {
            return preferredUsername;
        }

        String subject = jwt.getSubject();
        if (subject != null && !subject.isBlank()) {
            return subject;
        }

        return "unknown";
    }

    private String toRoleAuthority(String role) {
        String normalized = role.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        return normalized.startsWith("ROLE_") ? normalized : "ROLE_" + normalized;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        return request -> {
            CorsConfiguration configuration = new CorsConfiguration();
            configuration.setAllowedOrigins(List.of(
                    "https://example.com"
            ));
            configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
            configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Trace-Id"));
            configuration.setExposedHeaders(List.of("X-Trace-Id"));
            configuration.setAllowCredentials(false);
            configuration.setMaxAge(3600L);
            return configuration;
        };
    }
}
