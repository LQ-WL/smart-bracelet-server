package org.example.controller;

import org.example.dto.ApiResponse;
import org.example.dto.StatisticsDTO;
import org.example.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private static final Logger log = LoggerFactory.getLogger(StatisticsController.class);

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/overall")
    public ApiResponse<StatisticsDTO> getOverallStatistics() {
        log.info("获取整体统计数据");
        return ApiResponse.success(statisticsService.getOverallStatistics());
    }

    @GetMapping("/class/{classId}")
    public ApiResponse<StatisticsDTO> getClassStatistics(@PathVariable Long classId) {
        log.info("获取班级统计数据, classId: {}", classId);
        return ApiResponse.success(statisticsService.getClassStatistics(classId));
    }

    @GetMapping("/school/{schoolId}")
    public ApiResponse<StatisticsDTO> getSchoolStatistics(@PathVariable Long schoolId) {
        log.info("获取学校统计数据, schoolId: {}", schoolId);
        return ApiResponse.success(statisticsService.getSchoolStatistics(schoolId));
    }

    @GetMapping("/student/{studentId}")
    public ApiResponse<StatisticsDTO> getStudentStatistics(@PathVariable String studentId) {
        log.info("获取学生统计数据, 学号: {}", studentId);
        return ApiResponse.success(statisticsService.getStudentStatistics(studentId));
    }
}