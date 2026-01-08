package com.technonext.map_service.model.entity;

import com.technonext.map_service.model.enums.MigrationType;
import com.technonext.map_service.model.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "migration_task")
public class MigrationTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private MigrationType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TaskStatus status;

    @Column(name = "start_at")
    private Instant startAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "last_processed_at")
    private Instant lastProcessedAt;

    @Column(name = "fail_reason", columnDefinition = "text")
    private String failReason;
}
