package com.ashwinkumard.Course.service;

import com.ashwinkumard.Course.model.Course;

import java.util.List;

public interface ICourseService {
    List<Course> getAllCourses();

    Course getCourseById(Integer id);

    void registerCourse(Course course);

    void deleteCourse(Integer id);
}
