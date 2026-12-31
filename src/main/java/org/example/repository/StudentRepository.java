package org.example.repository;

import org.example.entity.Student;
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
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentId(String studentId);
    List<Student> findByClassInfoId(Long classId);
    List<Student> findByClassInfoIdAndEnabledTrue(Long classId);
    List<Student> findByParentPhone(String parentPhone);

    long countByClassInfoId(Long classId);

    long countByClassInfoIdAndEnabledTrue(Long classId);

    long countByClassInfoSchoolId(Long schoolId);

    @EntityGraph(attributePaths = {"classInfo", "classInfo.school"})
    Page<Student> findByEnabledTrue(Pageable pageable);

    @Query("SELECT s FROM Student s WHERE s.classInfo.id = :classId AND s.enabled = true")
    List<Student> findAllEnabledByClassId(@Param("classId") Long classId);

    boolean existsByStudentId(String studentId);
    
    @Query("SELECT s FROM Student s JOIN FETCH s.classInfo c JOIN FETCH c.school WHERE s.enabled = true")
    List<Student> findAllWithClassInfo();
     
    @Query("SELECT s FROM Student s JOIN FETCH s.classInfo c JOIN FETCH c.school WHERE s.id = :id")
    Optional<Student> findByIdWithClassInfo(@Param("id") Long id);
    
    @Query("SELECT s FROM Student s JOIN FETCH s.classInfo c JOIN FETCH c.school WHERE s.studentId = :studentId")
    Optional<Student> findByStudentIdWithClassInfo(@Param("studentId") String studentId);
    
    @Query("SELECT s FROM Student s JOIN FETCH s.classInfo c JOIN FETCH c.school WHERE s.classInfo.id = :classId")
    List<Student> findByClassInfoIdWithClassInfo(@Param("classId") Long classId);
}
