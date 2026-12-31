package org.example.service.impl;

import org.example.entity.Device;
import org.example.entity.Student;
import org.example.repository.AnomalyAlertRepository;
import org.example.repository.DeviceRepository;
import org.example.repository.StudentRepository;
import org.example.service.StatisticsService;
import org.example.dto.StatisticsDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private static final Logger log = LoggerFactory.getLogger(StatisticsServiceImpl.class);

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private AnomalyAlertRepository anomalyAlertRepository;

    @Override
    public StatisticsDTO getOverallStatistics() {
        log.debug("获取整体统计数据");
        StatisticsDTO stats = new StatisticsDTO();

        stats.setTotalStudents(studentRepository.count());

        long totalDevices = deviceRepository.count();
        long onlineCount = deviceRepository.countByStatus("ONLINE");
        stats.setTotalDevices(totalDevices);
        stats.setOnlineDevices(onlineCount);
        stats.setOfflineDevices(totalDevices - onlineCount);

        stats.setUnprocessedAnomalies(anomalyAlertRepository.countUnprocessedAlerts());
        stats.setHighRiskAlerts(anomalyAlertRepository.countUnprocessedAlertsByLevel("HIGH"));

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        stats.setTodayAnomalies(anomalyAlertRepository.countByAlertTimeBetween(todayStart, todayEnd));

        return stats;
    }

    @Override
    public StatisticsDTO getClassStatistics(Long classId) {
        log.debug("获取班级统计数据, classId: {}", classId);
        StatisticsDTO stats = new StatisticsDTO();

        stats.setTotalStudents(studentRepository.countByClassInfoId(classId));

        long totalDevices = deviceRepository.countByStudentClassInfoId(classId);
        long onlineCount = deviceRepository.countByStatusAndStudentClassInfoId("ONLINE", classId);
        stats.setTotalDevices(totalDevices);
        stats.setOnlineDevices(onlineCount);
        stats.setOfflineDevices(totalDevices - onlineCount);

        return stats;
    }

    @Override
    public StatisticsDTO getSchoolStatistics(Long schoolId) {
        log.debug("获取学校统计数据, schoolId: {}", schoolId);
        StatisticsDTO stats = new StatisticsDTO();

        stats.setTotalStudents(studentRepository.countByClassInfoSchoolId(schoolId));

        long totalDevices = deviceRepository.countByStudentClassInfoSchoolId(schoolId);
        long onlineCount = deviceRepository.countByStatusAndStudentClassInfoSchoolId("ONLINE", schoolId);
        stats.setTotalDevices(totalDevices);
        stats.setOnlineDevices(onlineCount);
        stats.setOfflineDevices(totalDevices - onlineCount);

        return stats;
    }

    @Override
    public StatisticsDTO getStudentStatistics(String studentId) {
        log.debug("获取学生统计数据, 学号: {}", studentId);
        StatisticsDTO stats = new StatisticsDTO();
        stats.setTotalStudents(1L);

        Optional<Student> studentOpt = studentRepository.findByStudentId(studentId);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            Optional<Device> deviceOpt = deviceRepository.findByStudentId(student.getId());
            if (deviceOpt.isPresent()) {
                stats.setTotalStudents(1L);
                stats.setTotalDevices(1L);
                stats.setOnlineDevices("ONLINE".equals(deviceOpt.get().getStatus()) ? 1L : 0L);
                stats.setOfflineDevices("ONLINE".equals(deviceOpt.get().getStatus()) ? 0L : 1L);
            } else {
                stats.setTotalStudents(1L);
                stats.setTotalDevices(0L);
                stats.setOnlineDevices(0L);
                stats.setOfflineDevices(0L);
            }
        } else {
            stats.setTotalStudents(0L);
            stats.setTotalDevices(0L);
            stats.setOnlineDevices(0L);
            stats.setOfflineDevices(0L);
        }

        return stats;
    }
}