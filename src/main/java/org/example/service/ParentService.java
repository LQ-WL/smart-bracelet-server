package org.example.service;

import org.example.dto.ParentDTO;
import org.example.entity.Parent;
import org.example.entity.Student;
import org.example.dto.PageDTO;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ParentService {
    Parent createParentFromDTO(ParentDTO dto);
    Parent updateParentFromDTO(Long id, ParentDTO dto);
    void deleteParent(Long id);
    Optional<Parent> getParentById(Long id);
    Optional<Parent> getParentByPhone(String phone);
    List<Parent> getParentsByStudentId(Long studentId);
    Set<Parent> getParentsByStudentStudentId(String studentId);
    List<Parent> getAllEnabledParents();
    Parent addStudentToParent(Long parentId, Long studentId);
    Parent removeStudentFromParent(Long parentId, Long studentId);
}