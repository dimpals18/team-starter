
package com.teamstarter.backend.repository;

import com.teamstarter.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByIdAndInstitution_Id(Long courseId, Long institutionId);

    List<Course> findByInstitution_Id(Long institutionId);
}
