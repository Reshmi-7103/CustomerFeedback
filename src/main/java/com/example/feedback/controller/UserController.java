package com.example.feedback.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.example.feedback.entity.AppUser;
import com.example.feedback.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

	@Autowired
	UserService userService;

	// REGISTRATION
	@PostMapping("/register")
	public ResponseEntity<String> register(@RequestBody AppUser user) {

		if (user.getUsername() == null || user.getEmail() == null || user.getPassword() == null) {

			return ResponseEntity.badRequest().body("All fields are required");
		}

		AppUser savedUser = userService.registerUser(user);

		if (savedUser == null) {
			return ResponseEntity.badRequest().body("Username or Email already exists");
		}

		return ResponseEntity.ok("Registration Successful");
	}

	// LOGIN
	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody AppUser user) {

		if (user.getUsername() == null || user.getPassword() == null) {

			return ResponseEntity.badRequest().body("Username and password are required");
		}

		AppUser loggedUser = userService.loginUser(user.getUsername(), user.getPassword());

		if (loggedUser == null) {
			return ResponseEntity.status(401).body("Invalid Username or Password");
		}

		return ResponseEntity.ok("Login Successful");
	}
}