package com.ashwinkumard.student_app.service;

import com.ashwinkumard.student_app.model.Student;
import com.ashwinkumard.student_app.repo.StudentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    @Autowired
    StudentRepo studentRepo;

    public List<Student> findAll() {
        return studentRepo.findAll();
    }

    public Student save(Student s) {
        return studentRepo.save(s);
    }
}
