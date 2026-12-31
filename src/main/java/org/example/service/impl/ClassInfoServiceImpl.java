package org.example.service.impl;

import org.example.dto.ClassInfoDTO;
import org.example.entity.ClassInfo;
import org.example.entity.School;
import org.example.repository.ClassInfoRepository;
import org.example.repository.SchoolRepository;
import org.example.repository.StudentRepository;
import org.example.service.ClassInfoService;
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
public class ClassInfoServiceImpl implements ClassInfoService {

    private static final Logger log = LoggerFactory.getLogger(ClassInfoServiceImpl.class);

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public ClassInfo createClassFromDTO(ClassInfoDTO dto) {
        log.debug("创建班级, 名称: {}, 学校ID: {}", dto.getClassName(), dto.getSchoolId());
        School school = schoolRepository.findById(dto.getSchoolId())
            .orElseThrow(() -> new RuntimeException("学校不存在"));
        if (classInfoRepository.existsByClassNameAndSchoolId(dto.getClassName(), dto.getSchoolId())) {
            throw new RuntimeException("该学校下已存在此班级");
        }
        ClassInfo classInfo = new ClassInfo();
        classInfo.setClassName(dto.getClassName());
        classInfo.setGrade(dto.getGrade());
        classInfo.setTeacherName(dto.getTeacherName());
        classInfo.setTeacherPhone(dto.getTeacherPhone());
        classInfo.setSchool(school);
        classInfo.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        return classInfoRepository.save(classInfo);
    }

    @Override
    public ClassInfo updateClassFromDTO(Long id, ClassInfoDTO dto) {
        log.debug("更新班级, ID: {}", id);
        ClassInfo classInfo = classInfoRepository.findByIdWithSchool(id)
            .orElseThrow(() -> new RuntimeException("班级不存在"));
        School school = classInfo.getSchool();
        if (dto.getSchoolId() != null && (school == null || !dto.getSchoolId().equals(school.getId()))) {
            school = schoolRepository.findById(dto.getSchoolId())
                .orElseThrow(() -> new RuntimeException("学校不存在"));
        }

        boolean nameChanged = !dto.getClassName().equals(classInfo.getClassName());
        boolean schoolChanged = school == null || classInfo.getSchool() == null
            || !school.getId().equals(classInfo.getSchool().getId());
        if ((nameChanged || schoolChanged)
            && classInfoRepository.existsByClassNameAndSchoolId(dto.getClassName(), school.getId())) {
            throw new RuntimeException("该学校下已存在此班级");
        }

        classInfo.setClassName(dto.getClassName());
        classInfo.setGrade(dto.getGrade());
        classInfo.setTeacherName(dto.getTeacherName());
        classInfo.setTeacherPhone(dto.getTeacherPhone());
        classInfo.setSchool(school);
        if (dto.getEnabled() != null) {
            classInfo.setEnabled(dto.getEnabled());
        }
        return classInfoRepository.save(classInfo);
    }

    @Override
    public void deleteClass(Long id) {
        log.debug("删除班级, ID: {}", id);
        ClassInfo classInfo = classInfoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("班级不存在"));
        if (studentRepository.countByClassInfoIdAndEnabledTrue(id) > 0) {
            throw new RuntimeException("该班级下仍有学生，请先转移或删除学生");
        }
        classInfo.setEnabled(false);
        classInfoRepository.save(classInfo);
    }

    @Override
    public Optional<ClassInfo> getClassById(Long id) {
        log.debug("获取班级, ID: {}", id);
        return classInfoRepository.findByIdWithSchool(id);
    }

    @Override
    public List<ClassInfo> getAllClasses() {
        log.debug("获取所有班级");
        return classInfoRepository.findAllWithSchool();
    }

    @Override
    public List<ClassInfo> getClassesBySchool(Long schoolId) {
        log.debug("获取学校班级, schoolId: {}", schoolId);
        return classInfoRepository.findBySchoolIdWithSchool(schoolId);
    }

    @Override
    public PageDTO<ClassInfo> getClassesByPage(Integer page, Integer size) {
        log.debug("分页获取班级, page: {}, size: {}", page, size);
        Page<ClassInfo> classPage = classInfoRepository.findByEnabledTrue(PageRequest.of(page, size));
        return new PageDTO<>(classPage.getContent(), classPage.getTotalElements());
    }
}