package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.ApiResponse;
import org.example.dto.ParentDTO;
import org.example.entity.Parent;
import org.example.service.ParentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parents")
public class ParentController {

    private static final Logger log = LoggerFactory.getLogger(ParentController.class);

    @Autowired
    private ParentService parentService;

    @PostMapping
    public ApiResponse<Parent> createParent(@Valid @RequestBody ParentDTO parentDTO) {
        log.info("创建家长: {}, 电话: {}", parentDTO.getName(), parentDTO.getPhone());
        Parent created = parentService.createParentFromDTO(parentDTO);
        log.info("家长创建成功, ID: {}", created.getId());
        return ApiResponse.success("家长创建成功", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Parent> updateParent(@PathVariable Long id, @Valid @RequestBody ParentDTO parentDTO) {
        log.info("更新家长, ID: {}", id);
        Parent updated = parentService.updateParentFromDTO(id, parentDTO);
        log.info("家长更新成功, ID: {}", id);
        return ApiResponse.success("家长更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteParent(@PathVariable Long id) {
        log.info("删除家长, ID: {}", id);
        parentService.deleteParent(id);
        log.info("家长删除成功, ID: {}", id);
        return ApiResponse.success("家长删除成功", null);
    }

    @GetMapping("/{id}")
    public ApiResponse<Parent> getParentById(@PathVariable Long id) {
        log.debug("获取家长, ID: {}", id);
        return parentService.getParentById(id)
            .map(parent -> ApiResponse.success(parent))
            .orElse(ApiResponse.error(404, "家长不存在"));
    }

    @GetMapping("/phone/{phone}")
    public ApiResponse<Parent> getParentByPhone(@PathVariable String phone) {
        log.debug("获取家长, 电话: {}", phone);
        return parentService.getParentByPhone(phone)
            .map(parent -> ApiResponse.success(parent))
            .orElse(ApiResponse.error(404, "家长不存在"));
    }

    @GetMapping
    public ApiResponse<List<Parent>> getAllParents() {
        log.debug("获取所有家长列表");
        return ApiResponse.success(parentService.getAllEnabledParents());
    }

    @GetMapping("/student/{studentId}")
    public ApiResponse<List<Parent>> getParentsByStudent(@PathVariable Long studentId) {
        log.debug("获取学生家长列表, studentId: {}", studentId);
        return ApiResponse.success(parentService.getParentsByStudentId(studentId));
    }

    @PostMapping("/{parentId}/students/{studentId}")
    public ApiResponse<Void> addStudentToParent(@PathVariable Long parentId, @PathVariable Long studentId) {
        log.info("添加学生到家长, parentId: {}, studentId: {}", parentId, studentId);
        parentService.addStudentToParent(parentId, studentId);
        log.info("添加学生到家长成功");
        return ApiResponse.success("关联成功", null);
    }

    @DeleteMapping("/{parentId}/students/{studentId}")
    public ApiResponse<Void> removeStudentFromParent(@PathVariable Long parentId, @PathVariable Long studentId) {
        log.info("从家长移除学生, parentId: {}, studentId: {}", parentId, studentId);
        parentService.removeStudentFromParent(parentId, studentId);
        log.info("从家长移除学生成功");
        return ApiResponse.success("取消关联成功", null);
    }
}