package org.example.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.dto.ApiResponse;
import org.example.dto.StudentDTO;
import org.example.entity.Student;
import org.example.service.StudentService;
import org.example.dto.PageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@Validated
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    @Autowired
    private StudentService studentService;

    @PostMapping
    public ApiResponse<Student> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        log.info("创建学生: {}, 学号: {}", studentDTO.getName(), studentDTO.getStudentId());
        Student created = studentService.createStudentFromDTO(studentDTO);
        log.info("学生创建成功, ID: {}", created.getId());
        return ApiResponse.success("学生创建成功", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentDTO studentDTO) {
        log.info("更新学生, ID: {}", id);
        Student updated = studentService.updateStudentFromDTO(id, studentDTO);
        log.info("学生更新成功, ID: {}", id);
        return ApiResponse.success("学生更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteStudent(@PathVariable Long id) {
        log.info("删除学生, ID: {}", id);
        studentService.deleteStudent(id);
        log.info("学生删除成功, ID: {}", id);
        return ApiResponse.success("学生删除成功", null);
    }

    @GetMapping("/{id}")
    public ApiResponse<Student> getStudentById(@PathVariable Long id) {
        log.debug("获取学生, ID: {}", id);
        return studentService.getStudentById(id)
            .map(student -> ApiResponse.success(student))
            .orElse(ApiResponse.error(404, "学生不存在"));
    }

    @GetMapping("/studentId/{studentId}")
    public ApiResponse<Student> getStudentByStudentId(@PathVariable String studentId) {
        log.debug("获取学生, 学号: {}", studentId);
        return studentService.getStudentByStudentId(studentId)
            .map(student -> ApiResponse.success(student))
            .orElse(ApiResponse.error(404, "学生不存在"));
    }

    @GetMapping
    public ApiResponse<List<Student>> getAllStudents() {
        log.debug("获取所有学生列表");
        return ApiResponse.success(studentService.getAllStudents());
    }

    @GetMapping("/class/{classId}")
    public ApiResponse<List<Student>> getStudentsByClass(@PathVariable Long classId) {
        log.debug("获取班级学生列表, classId: {}", classId);
        return ApiResponse.success(studentService.getStudentsByClassId(classId));
    }

    @GetMapping("/page")
    public ApiResponse<PageDTO<Student>> getStudentsByPage(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "页码不能小于0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "每页数量不能小于1")
            @Max(value = 100, message = "每页数量不能超过100") Integer size) {
        log.debug("分页获取学生, page: {}, size: {}", page, size);
        return ApiResponse.success(studentService.getStudentsByPage(page, size));
    }
}