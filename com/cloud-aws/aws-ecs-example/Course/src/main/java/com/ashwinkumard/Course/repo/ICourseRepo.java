package com.ashwinkumard.Course.repo;

import com.ashwinkumard.Course.model.Course;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ICourseRepo extends CrudRepository<Course, Integer> {
}
