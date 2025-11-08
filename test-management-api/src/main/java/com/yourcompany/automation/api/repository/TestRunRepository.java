package com.yourcompany.automation.api.repository;

import com.yourcompany.automation.api.entity.TestRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository for the TestRun entity (PB5).
 * Provides automatic CRUD methods (Create, Read, Update, Delete).
 */
@Repository
public interface TestRunRepository extends JpaRepository<TestRun, Long> {
    // Custom query methods can be added here if needed (e.g., findByStatus)
}
