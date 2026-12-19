package com.ashwinkumard.Course.controller;

import com.ashwinkumard.Course.model.Course;
import com.ashwinkumard.Course.service.ICourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import org.springframework.ui.Model;

@Controller
public class CourseController {
    private ICourseService service;

    @Autowired
    public void setService(ICourseService service) {
        this.service = service;
    }

    // List Courses
    @GetMapping("/courseList")
        public String getAllCourses(Model model){
            List<Course> courses = service.getAllCourses();
            model.addAttribute("courses", courses);
            courses.forEach(System.out::println);
        return "courseList";
    }

    @GetMapping("/showCourseForm")
    public String showForm(@ModelAttribute("course") Course course) {
        return "courseForm";
    }

    @GetMapping("/updateCourseForm")
    public String updateForm(@RequestParam Integer id, Model model) {
        model.addAttribute("course", service.getCourseById(id));
        return "courseForm";
    }

    @PostMapping("/registerCourse")
    public String registerCourse(@ModelAttribute("course") Course course) {
        service.registerCourse(course);
        return "redirect:/courseList";
    }

    @PostMapping("/deleteCourse")
    public String delete(@RequestParam Integer id) {
        service.deleteCourse(id);
        return "redirect:/courseList";
    }
}
