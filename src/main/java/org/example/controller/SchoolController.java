package org.example.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.dto.ApiResponse;
import org.example.dto.SchoolDTO;
import org.example.entity.School;
import org.example.service.SchoolService;
import org.example.dto.PageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@RequestMapping("/api/schools")
@Validated
public class SchoolController {

    private static final Logger log = LoggerFactory.getLogger(SchoolController.class);

    @Autowired
    private SchoolService schoolService;

    @PostMapping
    public ApiResponse<School> createSchool(@Valid @RequestBody SchoolDTO schoolDTO) {
        log.info("创建学校: {}", schoolDTO.getName());
        School created = schoolService.createSchoolFromDTO(schoolDTO);
        log.info("学校创建成功, ID: {}", created.getId());
        return ApiResponse.success("学校创建成功", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<School> updateSchool(@PathVariable Long id, @Valid @RequestBody SchoolDTO schoolDTO) {
        log.info("更新学校, ID: {}", id);
        School updated = schoolService.updateSchoolFromDTO(id, schoolDTO);
        log.info("学校更新成功, ID: {}", id);
        return ApiResponse.success("学校更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteSchool(@PathVariable Long id) {
        log.info("删除学校, ID: {}", id);
        schoolService.deleteSchool(id);
        log.info("学校删除成功, ID: {}", id);
        return ApiResponse.success("学校删除成功", null);
    }

    @GetMapping("/{id}")
    public ApiResponse<School> getSchoolById(@PathVariable Long id) {
        log.debug("获取学校, ID: {}", id);
        return schoolService.getSchoolById(id)
            .map(school -> ApiResponse.success(school))
            .orElse(ApiResponse.error(404, "学校不存在"));
    }

    @GetMapping
    public ApiResponse<List<School>> getAllSchools() {
        log.debug("获取所有学校列表");
        return ApiResponse.success(schoolService.getAllSchools());
    }

    @GetMapping("/enabled")
    public ApiResponse<List<School>> getEnabledSchools() {
        log.debug("获取所有启用的学校列表");
        return ApiResponse.success(schoolService.getEnabledSchools());
    }

    @GetMapping("/page")
    public ApiResponse<PageDTO<School>> getSchoolsByPage(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "页码不能小于0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "每页数量不能小于1")
            @Max(value = 100, message = "每页数量不能超过100") Integer size) {
        log.debug("分页获取学校, page: {}, size: {}", page, size);
        return ApiResponse.success(schoolService.getSchoolsByPage(page, size));
    }
}