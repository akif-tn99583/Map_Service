package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.MigrationTask;
import com.technonext.map_service.model.enums.MigrationType;
import com.technonext.map_service.model.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MigrationTaskRepository extends JpaRepository<MigrationTask, Long> {

    Optional<MigrationTask> findTopByTypeAndStatusOrderByIdDesc(MigrationType type, TaskStatus status);
    boolean existsByStatus(TaskStatus status);
}
