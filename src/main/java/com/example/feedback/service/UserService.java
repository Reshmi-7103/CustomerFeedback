package com.example.feedback.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


import com.example.feedback.entity.AppUser;
import com.example.feedback.repository.UserRepository;



@Service
public class UserService {

    @Autowired
    UserRepository userRepo;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // REGISTRATION
    public AppUser registerUser(AppUser user) {

        if (userRepo.existsByUsername(user.getUsername())) {
            return null;
        }

        if (userRepo.existsByEmail(user.getEmail())) {
            return null;
        }

        user.setId(null);
        user.setRole("USER");
        user.setPassword(encoder.encode(user.getPassword()));

        return userRepo.save(user);
    }

    // LOGIN - verify credentials
    public AppUser loginUser(String username, String password) {

        AppUser user = userRepo.findByUsername(username).orElse(null);

        if (user != null) {

            if (encoder.matches(password, user.getPassword())) {
                return user;
            }
        }

        return null;
    }
}