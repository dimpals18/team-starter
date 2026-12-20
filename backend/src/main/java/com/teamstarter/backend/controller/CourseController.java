
package com.teamstarter.backend.controller;

import com.teamstarter.backend.entity.Course;
import com.teamstarter.backend.service.CourseService;

import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/{courseId}")
    public Course getCourse(
            @PathVariable Long courseId,
            Principal principal) {

        return courseService.getCourse(
                courseId,
                principal.getName()
        );
    }

    @GetMapping
    public List<Course> getCourses(Principal principal) {

        return courseService.getCoursesByStaff(
                principal.getName()
        );
    }
}
