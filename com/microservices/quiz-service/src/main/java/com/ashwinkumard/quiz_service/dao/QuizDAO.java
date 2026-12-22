package com.ashwinkumard.quiz_service.dao;

import com.ashwinkumard.quiz_service.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizDAO extends JpaRepository<Quiz, Integer> {

}
