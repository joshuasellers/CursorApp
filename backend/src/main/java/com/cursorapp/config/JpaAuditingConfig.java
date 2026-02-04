package com.cursorapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Separate configuration class for JPA Auditing.
 * This allows us to exclude it in tests that don't need JPA.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}

