package com.hackerrank.sample.infra;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * @implNote This together with AuditorAwareImpl enables annotations in Audit eg. @CreatedBy
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditConfig {
}
