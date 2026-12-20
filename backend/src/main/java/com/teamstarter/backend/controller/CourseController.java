
package com.teamstarter.backend.controller;

import com.teamstarter.backend.entity.Course;
import com.teamstarter.backend.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/institutions/{institutionId}/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/{courseId}")
    public Course getCourse(
            @PathVariable Long institutionId,
            @PathVariable Long courseId) {

        return courseService.getCourse(courseId, institutionId);
    }

    @GetMapping
    public List<Course> getCourses(
            @PathVariable Long institutionId) {

        return courseService.getCoursesByInstitution(institutionId);
    }
}
