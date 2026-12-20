
package com.teamstarter.backend.service;

import com.teamstarter.backend.entity.Course;
import com.teamstarter.backend.entity.Staff;
import com.teamstarter.backend.repository.CourseRepository;
import com.teamstarter.backend.repository.StaffRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final StaffRepository staffRepository;

    public CourseService(
            CourseRepository courseRepository,
            StaffRepository staffRepository) {

        this.courseRepository = courseRepository;
        this.staffRepository = staffRepository;
    }

    private Long getStaffInstitutionId(String email) {

        Staff staff = staffRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Staff not found"
                    ));

        return staff.getInstitution().getId();
    }

    public Course getCourse(Long courseId, String email) {

        Long institutionId = getStaffInstitutionId(email);

        return courseRepository
                .findByIdAndInstitution_Id(courseId, institutionId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                    ));
    }

    public List<Course> getCoursesByStaff(String email) {

        Long institutionId = getStaffInstitutionId(email);

        return courseRepository.findByInstitution_Id(institutionId);
    }
}
