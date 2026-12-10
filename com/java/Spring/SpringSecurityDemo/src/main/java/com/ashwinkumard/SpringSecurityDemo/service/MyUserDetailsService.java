package com.ashwinkumard.SpringSecurityDemo.service;

import com.ashwinkumard.SpringSecurityDemo.model.UserPrincipal;
import com.ashwinkumard.SpringSecurityDemo.model.Users;
import com.ashwinkumard.SpringSecurityDemo.repo.UserRepo;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users user = userRepo.findByUsername(username);
        if (user == null) {
            System.out.println("User not found");
            throw new UsernameNotFoundException("User not found");
        }

        return new UserPrincipal(user);
    }

    @PostConstruct
    public void encodeExistingPasswords() {
        List<Users> users = userRepo.findAll();
        for (Users user : users) {
            // Check if the password is NOT already a BCrypt hash
            String currentPassword = user.getPassword();
            if(currentPassword != null && !currentPassword.startsWith("$2a$")) {
                user.setPassword(passwordEncoder.encode(currentPassword));
                userRepo.save(user);
                System.out.println("Encoded plain text password for User: " + user.getUsername());
            }
        }
    }
}
