package com.cursorapp.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import jakarta.persistence.EntityManagerFactory;

/**
 * Separate configuration class for JPA Auditing.
 * This allows us to exclude it in tests that don't need JPA.
 * Only enables when EntityManagerFactory is available (i.e., JPA is configured).
 */
@Configuration
@ConditionalOnBean(EntityManagerFactory.class)
@EnableJpaAuditing
public class JpaAuditingConfig {
}

