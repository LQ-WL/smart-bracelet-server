package org.example.service;

import org.example.dto.ClassInfoDTO;
import org.example.entity.ClassInfo;
import org.example.dto.PageDTO;
import java.util.List;
import java.util.Optional;

public interface ClassInfoService {
    ClassInfo createClassFromDTO(ClassInfoDTO dto);
    ClassInfo updateClassFromDTO(Long id, ClassInfoDTO dto);
    void deleteClass(Long id);
    Optional<ClassInfo> getClassById(Long id);
    List<ClassInfo> getAllClasses();
    List<ClassInfo> getClassesBySchool(Long schoolId);
    PageDTO<ClassInfo> getClassesByPage(Integer page, Integer size);
}