package com.cursorapp.util;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Base class for integration tests.
 * Provides common configuration for all integration tests.
 * 
 * Usage:
 * <pre>
 * @SpringBootTest
 * @AutoConfigureMockMvc
 * class MyIntegrationTest extends IntegrationTestBase {
 *     // Your test methods
 * }
 * </pre>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class IntegrationTestBase {
    // Common setup and utilities can be added here
}

