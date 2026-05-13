package org.example.repository;

import org.example.entity.HealthData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthDataRepository extends JpaRepository<HealthData, Long> {

    List<HealthData> findByDeviceIdOrderByDataTimeDesc(String deviceId);

    List<HealthData> findByStudentIdOrderByDataTimeDesc(String studentId);

    @Query("SELECT h FROM HealthData h WHERE h.studentId = :studentId ORDER BY h.dataTime DESC LIMIT 1")
    Optional<HealthData> findLatestByStudentId(@Param("studentId") String studentId);

    @Query("SELECT h FROM HealthData h WHERE h.studentId = :studentId AND h.dataTime BETWEEN :startTime AND :endTime ORDER BY h.dataTime DESC")
    List<HealthData> findByStudentIdAndTimeRange(
        @Param("studentId") String studentId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT h FROM HealthData h WHERE h.studentId = :studentId ORDER BY h.dataTime DESC LIMIT :limit")
    List<HealthData> findRecentByStudentId(@Param("studentId") String studentId, @Param("limit") int limit);

    @Query("SELECT AVG(h.heartRate) FROM HealthData h WHERE h.studentId = :studentId AND h.dataTime BETWEEN :startTime AND :endTime")
    Double findAvgHeartRateByStudentIdAndTimeRange(
        @Param("studentId") String studentId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT SUM(h.steps) FROM HealthData h WHERE h.studentId = :studentId AND h.dataTime BETWEEN :startTime AND :endTime")
    Long findTotalStepsByStudentIdAndTimeRange(
        @Param("studentId") String studentId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT AVG(h.temperature) FROM HealthData h WHERE h.studentId = :studentId AND h.dataTime BETWEEN :startTime AND :endTime")
    Double findAvgTemperatureByStudentIdAndTimeRange(
        @Param("studentId") String studentId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT h FROM HealthData h ORDER BY h.dataTime DESC")
    List<HealthData> findLatestData(Pageable pageable);
}