package org.example.repository;

import org.example.entity.AnomalyAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnomalyAlertRepository extends JpaRepository<AnomalyAlert, Long> {
    List<AnomalyAlert> findByProcessedFalseOrderByAlertTimeDesc();
    List<AnomalyAlert> findByProcessedTrueOrderByAlertTimeDesc();
    List<AnomalyAlert> findByStudentIdOrderByAlertTimeDesc(String studentId);
    List<AnomalyAlert> findByAlertLevelAndProcessedFalse(String alertLevel);

    @Query("SELECT a FROM AnomalyAlert a WHERE a.alertTime BETWEEN :startTime AND :endTime ORDER BY a.alertTime DESC")
    List<AnomalyAlert> findByTimeRange(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT COUNT(a) FROM AnomalyAlert a WHERE a.processed = false")
    Long countUnprocessedAlerts();

    @Query("SELECT COUNT(a) FROM AnomalyAlert a WHERE a.alertLevel = :level AND a.processed = false")
    Long countUnprocessedAlertsByLevel(@Param("level") String level);

    List<AnomalyAlert> findByClassNameAndProcessedFalseOrderByAlertTimeDesc(String className);

    long countByAlertTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
}
