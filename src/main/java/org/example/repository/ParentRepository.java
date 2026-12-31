package org.example.repository;

import org.example.entity.Parent;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {

    @EntityGraph(attributePaths = {"students", "students.classInfo", "students.classInfo.school"})
    Optional<Parent> findByPhone(String phone);

    @EntityGraph(attributePaths = {"students", "students.classInfo", "students.classInfo.school"})
    List<Parent> findByEnabledTrue();

    @EntityGraph(attributePaths = {"students", "students.classInfo", "students.classInfo.school"})
    List<Parent> findByStudentsId(Long studentId);

    @Query("SELECT DISTINCT p FROM Parent p JOIN FETCH p.students s JOIN FETCH s.classInfo c JOIN FETCH c.school WHERE s.studentId = :studentId AND p.enabled = true")
    List<Parent> findByStudentStudentId(@Param("studentId") String studentId);

    @Query("SELECT DISTINCT p FROM Parent p JOIN FETCH p.students s JOIN FETCH s.classInfo c JOIN FETCH c.school WHERE s.id = :studentId AND p.enabled = true")
    Set<Parent> findParentsByStudentId(@Param("studentId") Long studentId);

    boolean existsByPhone(String phone);
    
    @Query("SELECT DISTINCT p FROM Parent p LEFT JOIN FETCH p.students s LEFT JOIN FETCH s.classInfo c LEFT JOIN FETCH c.school WHERE p.enabled = true")
    List<Parent> findAllWithStudents();
    
    @Query("SELECT DISTINCT p FROM Parent p LEFT JOIN FETCH p.students s LEFT JOIN FETCH s.classInfo c LEFT JOIN FETCH c.school WHERE p.id = :id")
    Optional<Parent> findByIdWithStudents(@Param("id") Long id);
}
