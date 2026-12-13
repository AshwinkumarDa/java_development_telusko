package com.ashwinkumard.SpringSecurityDemo.controller;

import com.ashwinkumard.SpringSecurityDemo.model.Users;
import com.ashwinkumard.SpringSecurityDemo.service.JWTService;
import com.ashwinkumard.SpringSecurityDemo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @Autowired
    private UserService services;

    @Autowired
    private JWTService jwtService;

    @PostMapping("/register")
    public Users register(@RequestBody Users user) {
        return services.register(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody Users user) {

        System.out.println("User: " + user);

        return services.verify(user);
    }
}
