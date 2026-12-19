package com.ashwinkumard.Course.service;

import com.ashwinkumard.Course.model.Course;
import com.ashwinkumard.Course.repo.ICourseRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService implements ICourseService {
    private ICourseRepo courseRepo;

    @Autowired
    public void setRepository(ICourseRepo courseRepo) {
        this.courseRepo = courseRepo;
    }

    public List<Course> getAllCourses() {
        return (List<Course>) courseRepo.findAll();
    }

    public Course getCourseById(Integer id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
    }

    public void registerCourse(Course course) {
        courseRepo.save(course);
    }

    public void deleteCourse(Integer courseId) {
        courseRepo.deleteById(courseId);
    }

}
