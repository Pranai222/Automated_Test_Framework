package com.yourcompany.automation.api.repository;

import com.yourcompany.automation.api.model.TestRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for TestRun entities.
 * Spring Data JPA automatically provides CRUD operations (save, findById, findAll, etc.).
 */
@Repository
public interface TestRunRepository extends JpaRepository<TestRun, Long> {

    // No implementation needed.
    // The framework generates the required methods at runtime.
}