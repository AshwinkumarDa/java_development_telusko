package com.ashwinkumard.sample_webapp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TeluskoController {

    @GetMapping("/")
    public String home() {
        return "Welcome to Telusko Learning";
    }

    @GetMapping("/info")
    public String info() {
        return "Visit Telusko.com for courses information";
    }
}
