package org.example.service;

import org.example.dto.SchoolDTO;
import org.example.entity.School;
import org.example.dto.PageDTO;
import java.util.List;
import java.util.Optional;

public interface SchoolService {
    School createSchoolFromDTO(SchoolDTO dto);
    School updateSchoolFromDTO(Long id, SchoolDTO dto);
    void deleteSchool(Long id);
    Optional<School> getSchoolById(Long id);
    List<School> getAllSchools();
    List<School> getEnabledSchools();
    PageDTO<School> getSchoolsByPage(Integer page, Integer size);
}