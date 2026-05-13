package org.example.service;

import org.example.dto.StudentDTO;
import org.example.entity.Student;
import org.example.dto.PageDTO;
import java.util.List;
import java.util.Optional;

public interface StudentService {
    Student createStudentFromDTO(StudentDTO dto);
    Student updateStudentFromDTO(Long id, StudentDTO dto);
    void deleteStudent(Long id);
    Optional<Student> getStudentById(Long id);
    Optional<Student> getStudentByStudentId(String studentId);
    List<Student> getAllStudents();
    List<Student> getStudentsByClassId(Long classId);
    PageDTO<Student> getStudentsByPage(Integer page, Integer size);
}