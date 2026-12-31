package org.example.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.dto.ApiResponse;
import org.example.dto.ClassInfoDTO;
import org.example.entity.ClassInfo;
import org.example.service.ClassInfoService;
import org.example.dto.PageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@Validated
public class ClassInfoController {

    private static final Logger log = LoggerFactory.getLogger(ClassInfoController.class);

    @Autowired
    private ClassInfoService classInfoService;

    @PostMapping
    public ApiResponse<ClassInfo> createClass(@Valid @RequestBody ClassInfoDTO classInfoDTO) {
        log.info("创建班级: {}, 学校ID: {}", classInfoDTO.getClassName(), classInfoDTO.getSchoolId());
        ClassInfo created = classInfoService.createClassFromDTO(classInfoDTO);
        log.info("班级创建成功, ID: {}", created.getId());
        return ApiResponse.success("班级创建成功", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<ClassInfo> updateClass(@PathVariable Long id, @Valid @RequestBody ClassInfoDTO classInfoDTO) {
        log.info("更新班级, ID: {}", id);
        ClassInfo updated = classInfoService.updateClassFromDTO(id, classInfoDTO);
        log.info("班级更新成功, ID: {}", id);
        return ApiResponse.success("班级更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteClass(@PathVariable Long id) {
        log.info("删除班级, ID: {}", id);
        classInfoService.deleteClass(id);
        log.info("班级删除成功, ID: {}", id);
        return ApiResponse.success("班级删除成功", null);
    }

    @GetMapping("/{id}")
    public ApiResponse<ClassInfo> getClassById(@PathVariable Long id) {
        log.debug("获取班级, ID: {}", id);
        return classInfoService.getClassById(id)
            .map(classInfo -> ApiResponse.success(classInfo))
            .orElse(ApiResponse.error(404, "班级不存在"));
    }

    @GetMapping
    public ApiResponse<List<ClassInfo>> getAllClasses() {
        log.debug("获取所有班级列表");
        return ApiResponse.success(classInfoService.getAllClasses());
    }

    @GetMapping("/school/{schoolId}")
    public ApiResponse<List<ClassInfo>> getClassesBySchool(@PathVariable Long schoolId) {
        log.debug("获取学校班级列表, schoolId: {}", schoolId);
        return ApiResponse.success(classInfoService.getClassesBySchool(schoolId));
    }

    @GetMapping("/page")
    public ApiResponse<PageDTO<ClassInfo>> getClassesByPage(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "页码不能小于0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "每页数量不能小于1")
            @Max(value = 100, message = "每页数量不能超过100") Integer size) {
        log.debug("分页获取班级, page: {}, size: {}", page, size);
        return ApiResponse.success(classInfoService.getClassesByPage(page, size));
    }
}