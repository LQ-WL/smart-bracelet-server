package org.example.repository;

import org.example.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findByDeviceId(String deviceId);
    @Query("SELECT d FROM Device d LEFT JOIN FETCH d.student s LEFT JOIN FETCH s.classInfo c LEFT JOIN FETCH c.school WHERE s.id = :studentId")
    Optional<Device> findByStudentId(Long studentId);
    List<Device> findByStatus(String status);
    List<Device> findByStudentIsNotNull();

    long countByStatus(String status);
    long countByStudentClassInfoId(Long classId);
    long countByStatusAndStudentClassInfoId(String status, Long classId);
    long countByStudentClassInfoSchoolId(Long schoolId);
    long countByStatusAndStudentClassInfoSchoolId(String status, Long schoolId);

    @Query("SELECT d FROM Device d WHERE d.lastOnlineTime < :time AND d.status = 'ONLINE'")
    List<Device> findOfflineDevices(@Param("time") LocalDateTime time);

    @Query("SELECT d FROM Device d LEFT JOIN FETCH d.student s LEFT JOIN FETCH s.classInfo c LEFT JOIN FETCH c.school WHERE d.student IS NOT NULL ORDER BY d.lastOnlineTime DESC")
    List<Device> findAllBoundDevices();

    @Query("SELECT d FROM Device d LEFT JOIN FETCH d.student s LEFT JOIN FETCH s.classInfo c LEFT JOIN FETCH c.school WHERE d.student.classInfo.id = :classId")
    List<Device> findByClassId(@Param("classId") Long classId);

    boolean existsByDeviceId(String deviceId);
    
    @Query("SELECT d FROM Device d LEFT JOIN FETCH d.student s LEFT JOIN FETCH s.classInfo c LEFT JOIN FETCH c.school")
    List<Device> findAllWithStudent();
    
    @Query("SELECT d FROM Device d LEFT JOIN FETCH d.student s LEFT JOIN FETCH s.classInfo c LEFT JOIN FETCH c.school WHERE d.deviceId = :deviceId")
    Optional<Device> findByDeviceIdWithStudent(@Param("deviceId") String deviceId);
}
