package com.ashwinkumard.SpringSecurityDemo.controller;

import com.ashwinkumard.SpringSecurityDemo.model.Student;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


// CSRF - Cross Site Request Forgery, spring security framework will prevent this bydefault.
// HTTP is stateless so we need session id to identify user.

// open website, login and then logout
// after logout, on logout confirmation screen, view page source we see below csrf token -
//         <input name="_csrf" type="hidden" value="p28nTdRvkkgKyxelFbpx8a8nNiU3Gs0YTaxM0Xo5YlvQi5p7kl4RLu0L8S0n_nHBIZdFlM0TGx1WLP81dMgq6B8BVznkuKsf" />


@RestController
public class StudentController {

    private List<Student> studentList = new ArrayList<>(List.of(
            new Student(1, "Navin", 60),
            new Student(2, "Kiran", 65)
    ));

    @GetMapping("/students")
    public List<Student> getStudents() {
        return studentList;
    }

    @GetMapping("/csrf-token")
    public CsrfToken getCsrfToken(HttpServletRequest request) {
        return  (CsrfToken) request.getAttribute("_csrf");
    }

    @PostMapping("/students")
    public Student addStudent(@RequestBody Student student) {
        studentList.add(student);
        return student;
    }
}
