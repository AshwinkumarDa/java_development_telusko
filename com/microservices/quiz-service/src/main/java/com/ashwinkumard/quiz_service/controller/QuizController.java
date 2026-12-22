package com.ashwinkumard.quiz_service.controller;

import com.ashwinkumard.quiz_service.model.QuestionWrapper;
import com.ashwinkumard.quiz_service.model.QuizDTO;
import com.ashwinkumard.quiz_service.model.Response;
import com.ashwinkumard.quiz_service.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("quiz")
public class QuizController {

    @Autowired
    QuizService quizService;

    @PostMapping("create")
    public ResponseEntity<String> createQuiz(@RequestBody QuizDTO quizDTO) {
        return quizService.createQuiz(quizDTO.getCategoryName(), quizDTO.getNumQuestions(), quizDTO.getTitle());
    }

    @GetMapping("get/{id}")
    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(@PathVariable Integer id) {
        ResponseEntity<List<QuestionWrapper>> questions = quizService.getQuizQuestions(id);
        System.out.println(questions.getBody());
        return questions;
    }

    @PostMapping("submit/{id}")
    public ResponseEntity<Integer> submitQuiz(@PathVariable String id, @RequestBody List<Response> responses) {
        return quizService.calculateResult(id, responses);
    }
}
