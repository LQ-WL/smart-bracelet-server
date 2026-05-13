package org.example.service;

import org.example.dto.StatisticsDTO;
import java.util.List;

public interface StatisticsService {
    StatisticsDTO getOverallStatistics();
    StatisticsDTO getClassStatistics(Long classId);
    StatisticsDTO getSchoolStatistics(Long schoolId);
    StatisticsDTO getStudentStatistics(String studentId);
}