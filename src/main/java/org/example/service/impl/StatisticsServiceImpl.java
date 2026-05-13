package org.example.service.impl;

import org.example.entity.*;
import org.example.repository.*;
import org.example.service.*;
import org.example.dto.StatisticsDTO;
import org.example.dto.StudentHealthSummaryDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StatisticsServiceImpl implements StatisticsService {

    private static final Logger log = LoggerFactory.getLogger(StatisticsServiceImpl.class);

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private AnomalyAlertRepository anomalyAlertRepository;

    @Autowired
    private HealthDataRepository healthDataRepository;

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    @Override
    public StatisticsDTO getOverallStatistics() {
        log.debug("获取整体统计数据");
        StatisticsDTO stats = new StatisticsDTO();

        stats.setTotalStudents(studentRepository.count());

        List<Device> allDevices = deviceRepository.findAllWithStudent();
        stats.setTotalDevices((long) allDevices.size());

        long onlineCount = allDevices.stream()
            .filter(d -> "ONLINE".equals(d.getStatus()))
            .count();
        stats.setOnlineDevices(onlineCount);
        stats.setOfflineDevices(stats.getTotalDevices() - onlineCount);

        stats.setUnprocessedAnomalies(anomalyAlertRepository.countUnprocessedAlerts());
        stats.setHighRiskAlerts(anomalyAlertRepository.countUnprocessedAlertsByLevel("HIGH"));

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        List<AnomalyAlert> todayAlerts = anomalyAlertRepository.findByTimeRange(todayStart, todayEnd);
        stats.setTodayAnomalies((long) todayAlerts.size());

        return stats;
    }

    @Override
    public StatisticsDTO getClassStatistics(Long classId) {
        log.debug("获取班级统计数据, classId: {}", classId);
        StatisticsDTO stats = new StatisticsDTO();

        List<Student> students = studentRepository.findByClassInfoIdWithClassInfo(classId);
        stats.setTotalStudents((long) students.size());

        List<Device> classDevices = deviceRepository.findByClassId(classId);
        stats.setTotalDevices((long) classDevices.size());

        long onlineCount = classDevices.stream()
            .filter(d -> "ONLINE".equals(d.getStatus()))
            .count();
        stats.setOnlineDevices(onlineCount);
        stats.setOfflineDevices(stats.getTotalDevices() - onlineCount);

        return stats;
    }

    @Override
    public StatisticsDTO getSchoolStatistics(Long schoolId) {
        log.debug("获取学校统计数据, schoolId: {}", schoolId);
        StatisticsDTO stats = new StatisticsDTO();

        List<ClassInfo> classes = classInfoRepository.findBySchoolIdWithSchool(schoolId);
        long studentCount = 0;
        for (ClassInfo classInfo : classes) {
            studentCount += studentRepository.findByClassInfoIdWithClassInfo(classInfo.getId()).size();
        }
        stats.setTotalStudents(studentCount);

        List<Device> schoolDevices = new ArrayList<>();
        for (ClassInfo classInfo : classes) {
            schoolDevices.addAll(deviceRepository.findByClassId(classInfo.getId()));
        }
        stats.setTotalDevices((long) schoolDevices.size());

        long onlineCount = schoolDevices.stream()
            .filter(d -> "ONLINE".equals(d.getStatus()))
            .count();
        stats.setOnlineDevices(onlineCount);
        stats.setOfflineDevices(stats.getTotalDevices() - onlineCount);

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
                stats.setTotalDevices(1L);
                stats.setOnlineDevices("ONLINE".equals(deviceOpt.get().getStatus()) ? 1L : 0L);
                stats.setOfflineDevices("ONLINE".equals(deviceOpt.get().getStatus()) ? 0L : 1L);
            } else {
                stats.setTotalDevices(0L);
                stats.setOnlineDevices(0L);
                stats.setOfflineDevices(0L);
            }
        } else {
            stats.setTotalDevices(0L);
            stats.setOnlineDevices(0L);
            stats.setOfflineDevices(0L);
        }

        return stats;
    }
}