package org.example.repository;

import org.example.entity.ClassInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassInfoRepository extends JpaRepository<ClassInfo, Long> {
    List<ClassInfo> findBySchoolId(Long schoolId);
    List<ClassInfo> findBySchoolIdAndEnabledTrue(Long schoolId);
    List<ClassInfo> findByGradeAndSchoolIdAndEnabledTrue(String grade, Long schoolId);
    Optional<ClassInfo> findByClassNameAndSchoolId(String className, Long schoolId);
    Optional<ClassInfo> findByClassName(String className);

    long countBySchoolIdAndEnabledTrue(Long schoolId);

    @EntityGraph(attributePaths = "school")
    Page<ClassInfo> findByEnabledTrue(Pageable pageable);

    @Query("SELECT c FROM ClassInfo c WHERE c.school.id = :schoolId AND c.enabled = true")
    List<ClassInfo> findAllEnabledBySchoolId(@Param("schoolId") Long schoolId);

    boolean existsByClassNameAndSchoolId(String className, Long schoolId);
    
    @Query("SELECT c FROM ClassInfo c LEFT JOIN FETCH c.school WHERE c.enabled = true")
    List<ClassInfo> findAllWithSchool();
    
    @Query("SELECT c FROM ClassInfo c LEFT JOIN FETCH c.school WHERE c.id = :id")
    Optional<ClassInfo> findByIdWithSchool(@Param("id") Long id);
    
    @Query("SELECT c FROM ClassInfo c LEFT JOIN FETCH c.school WHERE c.school.id = :schoolId AND c.enabled = true")
    List<ClassInfo> findBySchoolIdWithSchool(@Param("schoolId") Long schoolId);
}
