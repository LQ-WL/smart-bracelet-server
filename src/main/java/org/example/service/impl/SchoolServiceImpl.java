package org.example.service.impl;

import org.example.dto.SchoolDTO;
import org.example.entity.School;
import org.example.repository.SchoolRepository;
import org.example.repository.ClassInfoRepository;
import org.example.service.SchoolService;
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
public class SchoolServiceImpl implements SchoolService {

    private static final Logger log = LoggerFactory.getLogger(SchoolServiceImpl.class);

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Override
    public School createSchoolFromDTO(SchoolDTO dto) {
        log.debug("创建学校, 名称: {}", dto.getName());
        if (schoolRepository.existsByName(dto.getName())) {
            throw new RuntimeException("学校名称已存在");
        }
        School school = new School();
        school.setName(dto.getName());
        school.setAddress(dto.getAddress());
        school.setContactPerson(dto.getContactPerson());
        school.setContactPhone(dto.getContactPhone());
        school.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        return schoolRepository.save(school);
    }

    @Override
    public School updateSchoolFromDTO(Long id, SchoolDTO dto) {
        log.debug("更新学校, ID: {}", id);
        School school = schoolRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("学校不存在"));
        if (!dto.getName().equals(school.getName()) && schoolRepository.existsByName(dto.getName())) {
            throw new RuntimeException("学校名称已存在");
        }
        school.setName(dto.getName());
        school.setAddress(dto.getAddress());
        school.setContactPerson(dto.getContactPerson());
        school.setContactPhone(dto.getContactPhone());
        if (dto.getEnabled() != null) {
            school.setEnabled(dto.getEnabled());
        }
        return schoolRepository.save(school);
    }

    @Override
    public void deleteSchool(Long id) {
        log.debug("删除学校, ID: {}", id);
        School school = schoolRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("学校不存在"));
        if (classInfoRepository.countBySchoolIdAndEnabledTrue(id) > 0) {
            throw new RuntimeException("该学校下仍有班级，请先删除班级");
        }
        school.setEnabled(false);
        schoolRepository.save(school);
    }

    @Override
    public Optional<School> getSchoolById(Long id) {
        log.debug("获取学校, ID: {}", id);
        return schoolRepository.findById(id);
    }

    @Override
    public List<School> getAllSchools() {
        log.debug("获取所有学校");
        return schoolRepository.findAll();
    }

    @Override
    public List<School> getEnabledSchools() {
        log.debug("获取启用的学校");
        return schoolRepository.findByEnabledTrue();
    }

    @Override
    public PageDTO<School> getSchoolsByPage(Integer page, Integer size) {
        log.debug("分页获取学校, page: {}, size: {}", page, size);
        Page<School> schoolPage = schoolRepository.findByEnabledTrue(PageRequest.of(page, size));
        return new PageDTO<>(schoolPage.getContent(), schoolPage.getTotalElements());
    }
}