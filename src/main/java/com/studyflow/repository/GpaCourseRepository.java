package com.studyflow.repository;

import com.studyflow.entity.GpaCourse;
import com.studyflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GpaCourseRepository extends JpaRepository<GpaCourse, Long> {
    List<GpaCourse> findByUserOrderByCourseNameAsc(User user);
    Optional<GpaCourse> findByIdAndUser(Long id, User user);
}
