package org.example.service.impl;

import org.example.dto.ParentDTO;
import org.example.entity.Parent;
import org.example.entity.Student;
import org.example.repository.ParentRepository;
import org.example.repository.StudentRepository;
import org.example.service.ParentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class ParentServiceImpl implements ParentService {

    private static final Logger log = LoggerFactory.getLogger(ParentServiceImpl.class);

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public Parent createParentFromDTO(ParentDTO dto) {
        log.debug("创建家长, 姓名: {}, 电话: {}", dto.getName(), dto.getPhone());
        if (parentRepository.existsByPhone(dto.getPhone())) {
            throw new RuntimeException("该手机号已被注册");
        }
        Parent parent = new Parent();
        parent.setName(dto.getName());
        parent.setPhone(dto.getPhone());
        parent.setRelation(dto.getRelation());
        parent.setAddress(dto.getAddress());
        parent.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        return parentRepository.save(parent);
    }

    @Override
    public Parent updateParentFromDTO(Long id, ParentDTO dto) {
        log.debug("更新家长, ID: {}", id);
        Parent parent = parentRepository.findByIdWithStudents(id)
            .orElseThrow(() -> new RuntimeException("家长不存在"));
        parent.setName(dto.getName());
        parent.setPhone(dto.getPhone());
        parent.setRelation(dto.getRelation());
        parent.setAddress(dto.getAddress());
        if (dto.getEnabled() != null) {
            parent.setEnabled(dto.getEnabled());
        }
        return parentRepository.save(parent);
    }

    @Override
    public void deleteParent(Long id) {
        log.debug("删除家长, ID: {}", id);
        Parent parent = parentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("家长不存在"));
        parent.setEnabled(false);
        parentRepository.save(parent);
    }

    @Override
    public Optional<Parent> getParentById(Long id) {
        log.debug("获取家长, ID: {}", id);
        return parentRepository.findByIdWithStudents(id);
    }

    @Override
    public Optional<Parent> getParentByPhone(String phone) {
        log.debug("获取家长, 电话: {}", phone);
        return parentRepository.findByPhone(phone);
    }

    @Override
    public List<Parent> getParentsByStudentId(Long studentId) {
        log.debug("获取学生家长, studentId: {}", studentId);
        return parentRepository.findByStudentsId(studentId);
    }

    @Override
    public Set<Parent> getParentsByStudentStudentId(String studentId) {
        log.debug("获取学生家长, 学号: {}", studentId);
        Optional<Student> student = studentRepository.findByStudentId(studentId);
        if (student.isPresent()) {
            return parentRepository.findParentsByStudentId(student.get().getId());
        }
        return java.util.Collections.emptySet();
    }

    @Override
    public List<Parent> getAllEnabledParents() {
        log.debug("获取所有启用的家长");
        return parentRepository.findAllWithStudents();
    }

    @Override
    public Parent addStudentToParent(Long parentId, Long studentId) {
        log.debug("添加学生到家长, parentId: {}, studentId: {}", parentId, studentId);
        Parent parent = parentRepository.findByIdWithStudents(parentId)
            .orElseThrow(() -> new RuntimeException("家长不存在"));
        Student student = studentRepository.findByIdWithClassInfo(studentId)
            .orElseThrow(() -> new RuntimeException("学生不存在"));
        parent.getStudents().add(student);
        return parentRepository.save(parent);
    }

    @Override
    public Parent removeStudentFromParent(Long parentId, Long studentId) {
        log.debug("从家长移除学生, parentId: {}, studentId: {}", parentId, studentId);
        Parent parent = parentRepository.findByIdWithStudents(parentId)
            .orElseThrow(() -> new RuntimeException("家长不存在"));
        parent.getStudents().removeIf(s -> s.getId().equals(studentId));
        return parentRepository.save(parent);
    }
}