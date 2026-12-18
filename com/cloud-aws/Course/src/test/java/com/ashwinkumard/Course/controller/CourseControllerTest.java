package com.ashwinkumard.Course.controller;

import com.ashwinkumard.Course.model.Course;
import com.ashwinkumard.Course.service.ICourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class CourseControllerTest {
    private FakeCourseService service;
    private CourseController controller;

    @BeforeEach
    void setUp() {
        service = new FakeCourseService();
        controller = new CourseController();
        controller.setService(service);
    }

    @Test
    void listsCoursesInTheModel() {
        Course course = course(1, "Spring Boot");
        service.courses.add(course);
        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals("courseList", controller.getAllCourses(model));
        assertEquals(List.of(course), model.get("courses"));
    }

    @Test
    void editFormLoadsTheRequestedCourse() {
        Course course = course(7, "Java");
        service.courses.add(course);
        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals("courseForm", controller.updateForm(7, model));
        assertSame(course, model.get("course"));
    }

    @Test
    void saveAndDeleteRedirectToTheCourseList() {
        Course course = course(3, "SQL");

        assertEquals("redirect:/courseList", controller.registerCourse(course));
        assertEquals(List.of(course), service.courses);
        assertEquals("redirect:/courseList", controller.delete(3));
        assertEquals(List.of(), service.courses);
    }

    private Course course(Integer id, String name) {
        Course course = new Course();
        course.setId(id);
        course.setName(name);
        return course;
    }

    private static class FakeCourseService implements ICourseService {
        private final List<Course> courses = new ArrayList<>();

        @Override
        public List<Course> getAllCourses() {
            return new ArrayList<>(courses);
        }

        @Override
        public Course getCourseById(Integer id) {
            return courses.stream()
                    .filter(course -> id.equals(course.getId()))
                    .findFirst()
                    .orElseThrow();
        }

        @Override
        public void registerCourse(Course course) {
            courses.removeIf(existing -> course.getId().equals(existing.getId()));
            courses.add(course);
        }

        @Override
        public void deleteCourse(Integer id) {
            courses.removeIf(course -> id.equals(course.getId()));
        }
    }
}