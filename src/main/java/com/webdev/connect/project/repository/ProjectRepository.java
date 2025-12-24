package com.webdev.connect.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.webdev.connect.project.entity.Project;
import java.time.LocalDate;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Derived query methods
    List<Project> findByOwnerId(Long userId);

    List<Project> findByNameContainingIgnoreCase(String keyword);

    // Custom JPQL query
    @Query("SELECT p FROM Project p WHERE p.startDate >= :start AND p.endDate <= :end")
    List<Project> findProjectsWithinDateRange(LocalDate start, LocalDate end);
}
