package com.yourcompany.automation.api.repository;

import com.yourcompany.automation.api.model.TestRun;
import org.springframework.data.jpa.repository.JpaRepository;

// Extends JpaRepository, specifying the Entity type (TestRun) and the ID type (Long)
public interface TestRunRepository extends JpaRepository<TestRun, Long> {
    // Spring Data JPA provides all necessary CRUD methods automatically
}