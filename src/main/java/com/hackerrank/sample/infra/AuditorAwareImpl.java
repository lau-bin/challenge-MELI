package com.hackerrank.sample.infra;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AuditorAwareImpl implements AuditorAware<UUID> {

    @Override
    public Optional<UUID> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        String principalName = authentication.getName();
        if (principalName == null || principalName.isBlank() || "unknown".equals(principalName)) {
            return Optional.empty();
        }

        try {
            return Optional.of(UUID.fromString(principalName));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
