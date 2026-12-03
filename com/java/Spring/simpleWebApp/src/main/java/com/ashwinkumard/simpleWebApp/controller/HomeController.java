package com.ashwinkumard.simpleWebApp.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @RequestMapping("/")
    public String greet() {
        System.out.println("greeted...");
        return "Welcome to Telusco!!";

    }

    @RequestMapping("/about")
    public String about() {
        System.out.println("about");
        return "We don't teach, we Educate.";
    }
}
