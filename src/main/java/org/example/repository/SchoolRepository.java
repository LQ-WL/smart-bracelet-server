package org.example.repository;

import org.example.entity.School;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {
    Optional<School> findByName(String name);
    List<School> findByEnabledTrue();
    Page<School> findByEnabledTrue(Pageable pageable);
    boolean existsByName(String name);
}
