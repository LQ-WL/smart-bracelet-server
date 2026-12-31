package org.example.service.impl;

import org.example.dto.StudentDTO;
import org.example.entity.ClassInfo;
import org.example.entity.Device;
import org.example.entity.Student;
import org.example.repository.ClassInfoRepository;
import org.example.repository.DeviceRepository;
import org.example.repository.StudentRepository;
import org.example.service.StudentService;
import org.example.dto.PageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Override
    public Student createStudentFromDTO(StudentDTO dto) {
        log.debug("创建学生, 学号: {}, 姓名: {}", dto.getStudentId(), dto.getName());
        if (studentRepository.findByStudentId(dto.getStudentId()).isPresent()) {
            throw new RuntimeException("学号已存在");
        }
        ClassInfo classInfo = classInfoRepository.findById(dto.getClassId())
            .orElseThrow(() -> new RuntimeException("班级不存在"));
        Student student = new Student();
        student.setStudentId(dto.getStudentId());
        student.setName(dto.getName());
        student.setGender(dto.getGender());
        student.setBirthDate(dto.getBirthDate());
        student.setParentName(dto.getParentName());
        student.setParentPhone(dto.getParentPhone());
        student.setClassInfo(classInfo);
        student.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        return studentRepository.save(student);
    }

    @Override
    public Student updateStudentFromDTO(Long id, StudentDTO dto) {
        log.debug("更新学生, ID: {}", id);
        Student student = studentRepository.findByIdWithClassInfo(id)
            .orElseThrow(() -> new RuntimeException("学生不存在"));
        student.setName(dto.getName());
        student.setGender(dto.getGender());
        student.setBirthDate(dto.getBirthDate());
        student.setParentName(dto.getParentName());
        student.setParentPhone(dto.getParentPhone());
        if (dto.getClassId() != null
            && (student.getClassInfo() == null || !dto.getClassId().equals(student.getClassInfo().getId()))) {
            ClassInfo classInfo = classInfoRepository.findById(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("班级不存在"));
            student.setClassInfo(classInfo);
        }
        if (dto.getEnabled() != null) {
            student.setEnabled(dto.getEnabled());
        }
        return studentRepository.save(student);
    }

    @Override
    public void deleteStudent(Long id) {
        log.debug("删除学生, ID: {}", id);
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("学生不存在"));
        deviceRepository.findByStudentId(id).ifPresent(device -> {
            device.setStudent(null);
            device.setStatus("OFFLINE");
            deviceRepository.save(device);
        });
        student.setEnabled(false);
        studentRepository.save(student);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> getStudentById(Long id) {
        log.debug("获取学生, ID: {}", id);
        return studentRepository.findByIdWithClassInfo(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> getStudentByStudentId(String studentId) {
        log.debug("获取学生, 学号: {}", studentId);
        return studentRepository.findByStudentIdWithClassInfo(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        log.debug("获取所有学生");
        return studentRepository.findAllWithClassInfo();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getStudentsByClassId(Long classId) {
        log.debug("获取班级学生, classId: {}", classId);
        return studentRepository.findByClassInfoIdWithClassInfo(classId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageDTO<Student> getStudentsByPage(Integer page, Integer size) {
        log.debug("分页获取学生, page: {}, size: {}", page, size);
        Page<Student> studentPage = studentRepository.findByEnabledTrue(PageRequest.of(page, size));
        return new PageDTO<>(studentPage.getContent(), studentPage.getTotalElements());
    }
}