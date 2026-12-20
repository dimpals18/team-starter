
package com.teamstarter.backend.service;

import com.teamstarter.backend.entity.Course;
import com.teamstarter.backend.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course getCourse(Long courseId, Long institutionId) {

        return courseRepository
                .findByIdAndInstitution_Id(courseId, institutionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));
    }

    public List<Course> getCoursesByInstitution(Long institutionId) {
        return courseRepository.findByInstitution_Id(institutionId);
    }
}
